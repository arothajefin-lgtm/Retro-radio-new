package com.example.ui

import android.app.Application
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.audio.PlaybackStatus
import com.example.audio.RadioAudioEngine
import com.example.data.PreferencesRepository
import com.example.data.RadioRepository
import com.example.data.StationsFetchResult
import com.example.model.RadioCatalog
import com.example.model.RadioStation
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
    val volume: Float = 0.8f,
    val noiseEnabled: Boolean = true,
    val searchQuery: String = "",
    val isFavoritesMode: Boolean = false,
    val favoritesCount: Int = 0,
    val statusText: StatusText = StatusText.Resource(R.string.status_searching),
    val showPrivacyDialog: Boolean = false
) {
    val currentStation: RadioStation?
        get() = stations.getOrNull(currentIndex)

    val dialProgress: Float
        get() = if (stations.size > 1) {
            currentIndex.toFloat() / (stations.size - 1).toFloat()
        } else {
            0f
        }

    val isOnAirLampLit: Boolean
        get() = isPoweredOn && playbackStatus == PlaybackStatus.PLAYING
}

class RadioViewModel(application: Application) : AndroidViewModel(application) {
    private val radioRepository = RadioRepository()
    private val prefsRepository = PreferencesRepository(application)
    private val audioEngine = RadioAudioEngine(application)

    private val _uiState = MutableStateFlow(RadioUiState())
    val uiState: StateFlow<RadioUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var favoritesCache: List<RadioStation> = emptyList()

    init {
        viewModelScope.launch {
            val savedLang = prefsRepository.lastLanguageFlow.first()
            val savedVol = prefsRepository.volumeFlow.first()
            val savedNoise = prefsRepository.noiseEnabledFlow.first()
            audioEngine.setVolume(savedVol)
            audioEngine.setNoiseEnabled(savedNoise)
            _uiState.update {
                it.copy(
                    selectedLanguage = savedLang,
                    volume = savedVol,
                    noiseEnabled = savedNoise
                )
            }
            loadStations(savedLang)
        }

        viewModelScope.launch {
            prefsRepository.favoritesFlow.collect { favs ->
                favoritesCache = favs
                _uiState.update { it.copy(favoritesCount = favs.size) }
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
                        PlaybackStatus.IDLE -> state.statusText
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

    fun selectLanguage(languageCode: String) {
        viewModelScope.launch {
            prefsRepository.setLastLanguage(languageCode)
        }
        loadStations(languageCode)
    }

    private fun loadStations(languageCode: String) {
        loadJob?.cancel()
        audioEngine.stop()
        _uiState.update {
            it.copy(
                selectedLanguage = languageCode,
                stations = if (languageCode == "malayalam") RadioCatalog.airMalayalamStations else emptyList(),
                currentIndex = 0,
                isPoweredOn = false,
                isFavoritesMode = false,
                statusText = StatusText.Resource(R.string.status_searching)
            )
        }

        loadJob = viewModelScope.launch {
            when (val result = radioRepository.fetchStations(languageCode)) {
                is StationsFetchResult.Success -> {
                    val list = result.stations
                    _uiState.update {
                        it.copy(
                            stations = list,
                            currentIndex = 0,
                            statusText = if (list.isNotEmpty()) {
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
                            stations = emptyList(),
                            currentIndex = 0,
                            statusText = StatusText.Resource(R.string.status_list_failed)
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
            _uiState.update { it.copy(isPoweredOn = false, statusText = StatusText.Empty) }
        } else {
            val station = state.currentStation ?: return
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
        audioEngine.playStation(station)
    }

    private fun tuneAndPlay(index: Int) {
        val station = _uiState.value.stations.getOrNull(index) ?: return
        _uiState.update { it.copy(currentIndex = index) }
        audioEngine.playStation(station)
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        audioEngine.setVolume(clamped)
        _uiState.update { it.copy(volume = clamped) }
        viewModelScope.launch {
            prefsRepository.setVolume(clamped)
        }
    }

    fun setNoiseEnabled(enabled: Boolean) {
        audioEngine.setNoiseEnabled(enabled)
        _uiState.update { it.copy(noiseEnabled = enabled) }
        viewModelScope.launch {
            prefsRepository.setNoiseEnabled(enabled)
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun submitSearch() {
        val query = _uiState.value.searchQuery.trim()
        if (query.isEmpty()) return
        val idx = _uiState.value.stations.indexOfFirst {
            it.name.contains(query, ignoreCase = true)
        }
        if (idx >= 0) {
            tuneAndPlay(idx)
        } else {
            _uiState.update { it.copy(statusText = StatusText.Resource(R.string.status_not_found)) }
        }
    }

    fun addCurrentToFavorites() {
        val station = _uiState.value.currentStation ?: return
        viewModelScope.launch {
            prefsRepository.addFavorite(station)
            _uiState.update { it.copy(statusText = StatusText.Resource(R.string.status_added_favorite)) }
        }
    }

    fun showFavorites() {
        if (favoritesCache.isEmpty()) {
            _uiState.update { it.copy(statusText = StatusText.Resource(R.string.status_no_favorites)) }
            return
        }
        audioEngine.stop()
        _uiState.update {
            it.copy(
                stations = favoritesCache,
                currentIndex = 0,
                isPoweredOn = false,
                isFavoritesMode = true,
                statusText = StatusText.Resource(R.string.status_favorites_loaded)
            )
        }
    }

    fun setPrivacyDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showPrivacyDialog = visible) }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
    }
}
