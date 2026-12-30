package com.example.ui

import android.app.Application
import android.content.ComponentName
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.R
import com.example.audio.PlaybackStatus
import com.example.audio.RadioAudioEngine
import com.example.audio.RadioPlaybackService
import com.example.data.PreferencesRepository
import com.example.data.RadioRepository
import com.example.data.StationsFetchResult
import com.example.model.RadioCatalog
import com.example.model.RadioStation
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface StatusText {
    data object Empty : StatusText
    data class Resource(@param:StringRes val resId: Int) : StatusText
    data class StationCount(val count: Int) : StatusText
}

data class RadioUiState(
    val selectedLanguage: String = "malayalam",
    val stations: List<RadioStation> = emptyList(),
    val currentIndex: Int = 0,
    val isPoweredOn: Boolean = false,
    val playbackStatus: PlaybackStatus = PlaybackStatus.IDLE,
    val vuLevel: Float = 0f,
    val volume: Float = 1f,
    val maxVolumeSteps: Int = 15,
    val noiseEnabled: Boolean = true,
    val searchQuery: String = "",
    val isFavoritesMode: Boolean = false,
    val favorites: List<RadioStation> = emptyList(),
    val statusText: StatusText = StatusText.Resource(R.string.status_searching),
    val sleepTimerRemainingMs: Long = 0L,
    val showPrivacyDialog: Boolean = false,
    val showSearchDialog: Boolean = false,
    val showFavoritesDialog: Boolean = false,
    val showSleepTimerDialog: Boolean = false
) {
    val currentStation: RadioStation?
        get() = stations.getOrNull(currentIndex)

    val isCurrentFavorite: Boolean
        get() {
            val url = currentStation?.urlResolved ?: return false
            return favorites.any { it.urlResolved == url }
        }

    val dialProgress: Float
        get() = if (stations.size > 1) {
            currentIndex.toFloat() / (stations.size - 1).toFloat()
        } else {
            0f
        }

    val isOnAirLampLit: Boolean
        get() = isPoweredOn && playbackStatus == PlaybackStatus.PLAYING

    val isSleepTimerActive: Boolean
        get() = sleepTimerRemainingMs > 0L
}

fun formatSleepTimer(remainingMs: Long): String {
    val totalSeconds = ((remainingMs + 999L) / 1_000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3_600L
    val minutes = (totalSeconds % 3_600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}

class RadioViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val radioRepository = RadioRepository()
    private val prefsRepository = PreferencesRepository(appContext)
    private val audioEngine = RadioAudioEngine.getInstance(appContext)

    private val _uiState = MutableStateFlow(RadioUiState())
    val uiState: StateFlow<RadioUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var controllerFuture: ListenableFuture<MediaController>? = null

    init {
        val activeAtLaunch = audioEngine.playbackStatus.value.let {
            it == PlaybackStatus.PLAYING || it == PlaybackStatus.CONNECTING || it == PlaybackStatus.BUFFERING
        }
        if (activeAtLaunch) {
            ensureMediaControllerConnected()
        }

        audioEngine.syncVolumeFromSystem()
        _uiState.update {
            it.copy(
                volume = audioEngine.systemVolume.value,
                maxVolumeSteps = audioEngine.maxSystemVolume,
                sleepTimerRemainingMs = audioEngine.sleepTimerRemainingMs.value
            )
        }

        viewModelScope.launch {
            val savedLang = prefsRepository.lastLanguageFlow.first()
            val savedNoise = prefsRepository.noiseEnabledFlow.first()
            audioEngine.setNoiseEnabled(savedNoise)
            _uiState.update {
                it.copy(
                    selectedLanguage = savedLang,
                    noiseEnabled = savedNoise
                )
            }
            loadStations(savedLang, preserveActivePlayback = activeAtLaunch)
        }

        viewModelScope.launch {
            audioEngine.systemVolume.collect { sysVol ->
                _uiState.update {
                    it.copy(
                        volume = sysVol,
                        maxVolumeSteps = audioEngine.maxSystemVolume
                    )
                }
            }
        }

        viewModelScope.launch {
            audioEngine.sleepTimerRemainingMs.collect { remaining ->
                _uiState.update { it.copy(sleepTimerRemainingMs = remaining) }
            }
        }

        viewModelScope.launch {
            prefsRepository.favoritesFlow.collect { favs ->
                _uiState.update { it.copy(favorites = favs) }
            }
        }

        viewModelScope.launch {
            audioEngine.playbackStatus.collect { status ->
                _uiState.update { state ->
                    val nextPower = when (status) {
                        PlaybackStatus.IDLE, PlaybackStatus.ERROR -> false
                        PlaybackStatus.CONNECTING, PlaybackStatus.PLAYING, PlaybackStatus.BUFFERING -> true
                    }
                    val nextMsg = when (status) {
                        PlaybackStatus.CONNECTING -> StatusText.Resource(R.string.status_connecting)
                        PlaybackStatus.PLAYING -> StatusText.Resource(R.string.status_playing)
                        PlaybackStatus.BUFFERING -> StatusText.Resource(R.string.status_buffering)
                        PlaybackStatus.ERROR -> StatusText.Resource(R.string.status_stream_failed)
                        PlaybackStatus.IDLE -> if (state.statusText is StatusText.Resource &&
                            (state.statusText.resId == R.string.status_playing ||
                                state.statusText.resId == R.string.status_connecting ||
                                state.statusText.resId == R.string.status_buffering)
                        ) {
                            StatusText.Resource(R.string.status_standby)
                        } else {
                            state.statusText
                        }
                    }
                    state.copy(
                        isPoweredOn = nextPower,
                        playbackStatus = status,
                        statusText = nextMsg
                    )
                }
            }
        }

        viewModelScope.launch {
            audioEngine.vuLevel.collect { level ->
                _uiState.update { it.copy(vuLevel = level) }
            }
        }
    }

    private fun ensureMediaControllerConnected() {
        if (controllerFuture != null) return
        runCatching {
            val token = SessionToken(appContext, ComponentName(appContext, RadioPlaybackService::class.java))
            val future = MediaController.Builder(appContext, token).buildAsync()
            future.addListener(
                { runCatching { future.get() } },
                ContextCompat.getMainExecutor(appContext)
            )
            controllerFuture = future
        }
    }

    fun setUiVisible(visible: Boolean) {
        audioEngine.setUiVisible(visible)
    }

    fun selectLanguage(languageCode: String) {
        viewModelScope.launch {
            prefsRepository.setLastLanguage(languageCode)
        }
        loadStations(languageCode, preserveActivePlayback = false)
    }

    private fun loadStations(languageCode: String, preserveActivePlayback: Boolean) {
        loadJob?.cancel()
        if (!preserveActivePlayback) {
            audioEngine.stop()
        }
        val activeStation = if (preserveActivePlayback) audioEngine.getCurrentStation() else null
        val initialStations = if (languageCode == "malayalam") RadioCatalog.airMalayalamStations else emptyList()
        val initialMatchIdx = activeStation?.let { active ->
            initialStations.indexOfFirst { it.urlResolved == active.urlResolved }.takeIf { it >= 0 }
        } ?: 0

        _uiState.update {
            it.copy(
                selectedLanguage = languageCode,
                stations = initialStations,
                currentIndex = initialMatchIdx,
                isPoweredOn = preserveActivePlayback,
                isFavoritesMode = false,
                statusText = if (preserveActivePlayback) it.statusText else StatusText.Resource(R.string.status_searching)
            )
        }

        loadJob = viewModelScope.launch {
            when (val result = radioRepository.fetchStations(languageCode)) {
                is StationsFetchResult.Success -> {
                    val list = result.stations
                    val matchedIdx = activeStation?.let { active ->
                        list.indexOfFirst { it.urlResolved == active.urlResolved }.takeIf { it >= 0 }
                    } ?: 0
                    _uiState.update {
                        it.copy(
                            stations = list,
                            currentIndex = matchedIdx,
                            statusText = if (preserveActivePlayback && it.isPoweredOn) {
                                it.statusText
                            } else if (list.isNotEmpty()) {
                                StatusText.StationCount(list.size)
                            } else {
                                StatusText.Resource(R.string.status_no_stations)
                            }
                        )
                    }
                }

                StationsFetchResult.NetworkError -> {
                    _uiState.update {
                        it.copy(
                            stations = if (preserveActivePlayback && activeStation != null) listOf(activeStation) else emptyList(),
                            currentIndex = 0,
                            statusText = if (preserveActivePlayback && it.isPoweredOn) {
                                it.statusText
                            } else {
                                StatusText.Resource(R.string.status_list_failed)
                            }
                        )
                    }
                }
            }
        }
    }

    fun togglePower() {
        val state = _uiState.value
        if (state.isPoweredOn) {
            audioEngine.stop()
            _uiState.update { it.copy(isPoweredOn = false, statusText = StatusText.Resource(R.string.status_standby)) }
        } else {
            val station = state.currentStation ?: return
            ensureMediaControllerConnected()
            audioEngine.playStation(station)
        }
    }

    fun previousStation() {
        val list = _uiState.value.stations
        if (list.isEmpty()) return
        val nextIdx = (_uiState.value.currentIndex - 1 + list.size) % list.size
        tuneAndPlay(nextIdx)
    }

    fun nextStation() {
        val list = _uiState.value.stations
        if (list.isEmpty()) return
        val nextIdx = (_uiState.value.currentIndex + 1) % list.size
        tuneAndPlay(nextIdx)
    }

    fun scrubTuning(index: Int) {
        val list = _uiState.value.stations
        if (list.isEmpty()) return
        val clamped = index.coerceIn(0, list.lastIndex)
        if (clamped == _uiState.value.currentIndex) return
        if (_uiState.value.isPoweredOn) {
            audioEngine.stop()
        }
        _uiState.update {
            it.copy(
                currentIndex = clamped,
                isPoweredOn = false
            )
        }
    }

    fun commitTuning() {
        val station = _uiState.value.currentStation ?: return
        ensureMediaControllerConnected()
        audioEngine.playStation(station)
    }

    private fun tuneAndPlay(index: Int) {
        val station = _uiState.value.stations.getOrNull(index) ?: return
        _uiState.update { it.copy(currentIndex = index) }
        ensureMediaControllerConnected()
        audioEngine.playStation(station)
    }

    fun playFavoriteStation(station: RadioStation) {
        val list = _uiState.value.stations
        val existingIndex = list.indexOfFirst { it.urlResolved == station.urlResolved }
        if (existingIndex >= 0) {
            _uiState.update { it.copy(showFavoritesDialog = false) }
            tuneAndPlay(existingIndex)
        } else {
            val favs = _uiState.value.favorites
            val favIdx = favs.indexOfFirst { it.urlResolved == station.urlResolved }.coerceAtLeast(0)
            _uiState.update {
                it.copy(
                    stations = favs,
                    currentIndex = favIdx,
                    isFavoritesMode = true,
                    showFavoritesDialog = false,
                    statusText = StatusText.Resource(R.string.status_favorites_loaded)
                )
            }
            ensureMediaControllerConnected()
            audioEngine.playStation(station)
        }
    }

    fun setVolume(volume: Float) {
        audioEngine.setVolume(volume)
    }

    fun startSleepTimer(totalMinutes: Int) {
        if (totalMinutes <= 0) return
        val durationMs = totalMinutes.toLong() * 60_000L
        audioEngine.startSleepTimer(durationMs)
        _uiState.update { it.copy(showSleepTimerDialog = false) }
    }

    fun cancelSleepTimer() {
        audioEngine.cancelSleepTimer()
        _uiState.update { it.copy(showSleepTimerDialog = false) }
    }

    fun setSleepTimerDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showSleepTimerDialog = visible) }
    }

    fun toggleNoiseEnabled() {
        val next = !_uiState.value.noiseEnabled
        audioEngine.setNoiseEnabled(next)
        _uiState.update {
            it.copy(
                noiseEnabled = next,
                statusText = StatusText.Resource(
                    if (next) R.string.status_noise_on else R.string.status_noise_off
                )
            )
        }
        viewModelScope.launch {
            prefsRepository.setNoiseEnabled(next)
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectSearchedStation(station: RadioStation) {
        val idx = _uiState.value.stations.indexOfFirst { it.urlResolved == station.urlResolved }
        _uiState.update { it.copy(showSearchDialog = false) }
        if (idx >= 0) {
            tuneAndPlay(idx)
        }
    }

    fun submitSearch() {
        val query = _uiState.value.searchQuery.trim()
        if (query.isEmpty()) return
        val idx = _uiState.value.stations.indexOfFirst {
            it.name.contains(query, ignoreCase = true)
        }
        _uiState.update { it.copy(showSearchDialog = false) }
        if (idx >= 0) {
            tuneAndPlay(idx)
        } else {
            _uiState.update { it.copy(statusText = StatusText.Resource(R.string.status_not_found)) }
        }
    }

    fun toggleCurrentFavorite() {
        val station = _uiState.value.currentStation ?: return
        viewModelScope.launch {
            val added = prefsRepository.toggleFavorite(station)
            _uiState.update {
                it.copy(
                    statusText = StatusText.Resource(
                        if (added) R.string.status_added_favorite else R.string.status_removed_favorite
                    )
                )
            }
        }
    }

    fun removeFavorite(station: RadioStation) {
        viewModelScope.launch {
            prefsRepository.toggleFavorite(station)
        }
    }

    fun setPrivacyDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showPrivacyDialog = visible) }
    }

    fun setSearchDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showSearchDialog = visible) }
    }

    fun setFavoritesDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showFavoritesDialog = visible) }
    }

    override fun onCleared() {
        super.onCleared()
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        // Note: Do NOT stop RadioAudioEngine here so background playback continues when activity is closed
    }
}
