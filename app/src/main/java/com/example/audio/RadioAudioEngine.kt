package com.example.audio

import android.content.Context
import android.media.MediaPlayer
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.exoplayer.audio.TeeAudioProcessor
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.example.R
import com.example.model.RadioStation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sqrt
import kotlin.random.Random

enum class PlaybackStatus {
    IDLE,
    CONNECTING,
    PLAYING,
    BUFFERING,
    ERROR
}

@OptIn(UnstableApi::class)
class RadioAudioEngine private constructor(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _playbackStatus = MutableStateFlow(PlaybackStatus.IDLE)
    val playbackStatus: StateFlow<PlaybackStatus> = _playbackStatus.asStateFlow()

    private val _vuLevel = MutableStateFlow(0f)
    val vuLevel: StateFlow<Float> = _vuLevel.asStateFlow()

    private val isUiVisible = AtomicBoolean(true)

    @Volatile
    private var latestPcmLevel: Float = 0f

    @Volatile
    private var latestPcmTimestamp: Long = 0L

    @Volatile
    private var currentEncoding: Int = C.ENCODING_PCM_16BIT

    private var masterVolume: Float = 0.8f
    private var noiseEnabled: Boolean = true
    private var currentStation: RadioStation? = null
    private var isActiveSession: Boolean = false
    private var stallRetryCount: Int = 0
    private var triedProgressiveFallback: Boolean = false
    private var tuneStartedAtMs: Long = 0L
    private var tuningBurstUntilMs: Long = 0L

    private var vuJob: Job? = null
    private var stallJob: Job? = null
    private var staticFadeJob: Job? = null
    private var tuneFadeJob: Job? = null

    private var staticPlayer: MediaPlayer? = null
    private var tunePlayer: MediaPlayer? = null
    private var exoPlayer: ExoPlayer? = null

    private val audioBufferSink = object : TeeAudioProcessor.AudioBufferSink {
        override fun flush(sampleRateHz: Int, channelCount: Int, encoding: Int) {
            currentEncoding = encoding
            latestPcmLevel = 0f
        }

        override fun handleBuffer(buffer: ByteBuffer) {
            // Skip RMS calculations completely when UI is in background or idle to save battery
            if (!isUiVisible.get() || !isActiveSession) return
            val dup = buffer.duplicate().order(ByteOrder.LITTLE_ENDIAN)
            val remaining = dup.remaining()
            if (remaining < 2) return

            var sumSquares = 0.0
            var sampleCount = 0

            if (currentEncoding == C.ENCODING_PCM_FLOAT && remaining >= 4) {
                val floatCount = remaining / 4
                val step = maxOf(1, floatCount / 64)
                var idx = 0
                while (idx < floatCount) {
                    val sample = dup.getFloat(idx * 4).toDouble().coerceIn(-1.0, 1.0)
                    sumSquares += sample * sample
                    sampleCount++
                    idx += step
                }
            } else {
                val shortCount = remaining / 2
                val step = maxOf(1, shortCount / 64)
                var idx = 0
                while (idx < shortCount) {
                    val sample = dup.getShort(idx * 2).toDouble() / 32768.0
                    sumSquares += sample * sample
                    sampleCount++
                    idx += step
                }
            }

            if (sampleCount > 0) {
                val rms = sqrt(sumSquares / sampleCount).toFloat()
                latestPcmLevel = min(1f, rms * 2.6f)
                latestPcmTimestamp = System.currentTimeMillis()
            }
        }
    }

    private val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            if (!isActiveSession) return
            when (playbackState) {
                Player.STATE_BUFFERING -> {
                    _playbackStatus.value = if (_playbackStatus.value == PlaybackStatus.PLAYING) {
                        PlaybackStatus.BUFFERING
                    } else {
                        PlaybackStatus.CONNECTING
                    }
                    stopVuPolling()
                    scheduleStallRetry()
                }

                Player.STATE_READY -> {
                    if (exoPlayer?.playWhenReady == true) {
                        onStreamPlaying()
                    }
                }

                Player.STATE_ENDED -> {
                    if (stallRetryCount < 2) {
                        stallRetryCount++
                        currentStation?.let { startStream(it, forceProgressive = triedProgressiveFallback) }
                    } else {
                        handleFailure()
                    }
                }

                Player.STATE_IDLE -> Unit
            }
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            if (isPlaying && isActiveSession) {
                onStreamPlaying()
            } else if (!isPlaying && !isActiveSession) {
                stopVuPolling()
            } else if (!isPlaying && isActiveSession && exoPlayer?.playWhenReady == false) {
                // Paused from notification / media controls
                isActiveSession = false
                stopStaticNoise()
                stopTuneNoiseImmediate()
                stopVuPolling()
                _playbackStatus.value = PlaybackStatus.IDLE
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            if (!isActiveSession) return
            val station = currentStation
            if (station != null && station.isHls && !triedProgressiveFallback) {
                triedProgressiveFallback = true
                startStream(station, forceProgressive = true)
            } else {
                handleFailure()
            }
        }
    }

    fun getOrCreatePlayer(): ExoPlayer {
        exoPlayer?.let { return it }

        val teeProcessor = TeeAudioProcessor(audioBufferSink)
        val renderersFactory = object : DefaultRenderersFactory(appContext) {
            override fun buildAudioSink(
                context: Context,
                enableFloatOutput: Boolean,
                enableAudioTrackPlaybackParams: Boolean
            ): AudioSink {
                return DefaultAudioSink.Builder(context)
                    .setEnableFloatOutput(enableFloatOutput)
                    .setEnableAudioTrackPlaybackParams(enableAudioTrackPlaybackParams)
                    .setAudioProcessors(arrayOf(teeProcessor))
                    .build()
            }
        }

        val httpFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("RetroRadioAndroid/1.0")
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(12_000)
            .setReadTimeoutMs(15_000)

        val mediaSourceFactory = DefaultMediaSourceFactory(
            DefaultDataSource.Factory(appContext, httpFactory)
        )

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        return ExoPlayer.Builder(appContext, renderersFactory)
            .setMediaSourceFactory(mediaSourceFactory)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .build()
            .also {
                it.volume = masterVolume
                it.addListener(playerListener)
                exoPlayer = it
            }
    }

    fun getCurrentStation(): RadioStation? = currentStation

    fun setUiVisible(visible: Boolean) {
        isUiVisible.set(visible)
        if (visible && isActiveSession && _playbackStatus.value == PlaybackStatus.PLAYING) {
            startVuPolling()
        } else if (!visible) {
            stopVuPolling()
        }
    }

    private fun onStreamPlaying() {
        stallRetryCount = 0
        stallJob?.cancel()
        _playbackStatus.value = PlaybackStatus.PLAYING
        fadeOutTuneNoise()
        if (noiseEnabled) {
            startStaticNoise()
        }
        if (isUiVisible.get()) {
            startVuPolling()
        }
    }

    private fun startVuPolling() {
        if (vuJob?.isActive == true) return
        vuJob = scope.launch {
            var smoothed = _vuLevel.value
            var lastEmitted = smoothed
            while (isActive && isUiVisible.get() && isActiveSession && _playbackStatus.value == PlaybackStatus.PLAYING) {
                val now = System.currentTimeMillis()
                val freshPcm = (now - latestPcmTimestamp) < 400L
                var target = if (freshPcm) {
                    latestPcmLevel * masterVolume
                } else {
                    (0.22f + Random.nextFloat() * 0.45f) * masterVolume
                }
                if (now < tuningBurstUntilMs && noiseEnabled) {
                    target = maxOf(target, (0.45f + Random.nextFloat() * 0.40f) * masterVolume)
                }
                val factor = if (target > smoothed) 0.58f else 0.25f
                smoothed = (smoothed + (target - smoothed) * factor).coerceIn(0f, 1f)
                if (abs(smoothed - lastEmitted) >= 0.015f) {
                    _vuLevel.value = smoothed
                    lastEmitted = smoothed
                }
                delay(100L)
            }
        }
    }

    private fun stopVuPolling() {
        vuJob?.cancel()
        vuJob = null
        if (_vuLevel.value != 0f) {
            _vuLevel.value = 0f
        }
    }

    fun playStation(station: RadioStation) {
        currentStation = station
        isActiveSession = true
        stallRetryCount = 0
        triedProgressiveFallback = false
        _playbackStatus.value = PlaybackStatus.CONNECTING
        playTuneNoise()
        stopStaticNoise()
        startStream(station, forceProgressive = false)
    }

    private fun startStream(station: RadioStation, forceProgressive: Boolean) {
        val player = getOrCreatePlayer()
        val metadata = MediaMetadata.Builder()
            .setTitle(station.name)
            .setArtist("Retro Radio • ${station.subtitle}")
            .build()
        val builder = MediaItem.Builder()
            .setUri(station.urlResolved)
            .setMediaMetadata(metadata)
        if (station.isHls && !forceProgressive) {
            builder.setMimeType(MimeTypes.APPLICATION_M3U8)
        }
        player.setMediaItem(builder.build())
        player.volume = masterVolume
        player.prepare()
        player.play()
    }

    fun stop() {
        isActiveSession = false
        stallJob?.cancel()
        stallRetryCount = 0
        latestPcmLevel = 0f
        exoPlayer?.let {
            it.stop()
            it.clearMediaItems()
        }
        stopStaticNoise()
        stopTuneNoiseImmediate()
        stopVuPolling()
        _playbackStatus.value = PlaybackStatus.IDLE
    }

    fun setVolume(volume: Float) {
        masterVolume = volume.coerceIn(0f, 1f)
        exoPlayer?.volume = masterVolume
        if (isActiveSession && _playbackStatus.value == PlaybackStatus.PLAYING && noiseEnabled) {
            val staticVol = (masterVolume * 0.7f * 0.4f).coerceIn(0f, 1f)
            runCatching { staticPlayer?.setVolume(staticVol, staticVol) }
        }
        if (tuneFadeJob?.isActive != true) {
            runCatching {
                if (tunePlayer?.isPlaying == true) {
                    tunePlayer?.setVolume(masterVolume, masterVolume)
                }
            }
        }
    }

    fun setNoiseEnabled(enabled: Boolean) {
        noiseEnabled = enabled
        if (!enabled) {
            stopStaticNoise()
            stopTuneNoiseImmediate()
        } else if (isActiveSession && _playbackStatus.value == PlaybackStatus.PLAYING) {
            startStaticNoise()
        }
    }

    private fun scheduleStallRetry() {
        stallJob?.cancel()
        stallJob = scope.launch {
            delay(12_000L)
            val player = exoPlayer ?: return@launch
            if (isActiveSession && player.playbackState == Player.STATE_BUFFERING && stallRetryCount < 2) {
                stallRetryCount++
                currentStation?.let { startStream(it, forceProgressive = triedProgressiveFallback) }
            }
        }
    }

    private fun handleFailure() {
        isActiveSession = false
        stallJob?.cancel()
        exoPlayer?.stop()
        stopStaticNoise()
        fadeOutTuneNoise()
        stopVuPolling()
        _playbackStatus.value = PlaybackStatus.ERROR
    }

    private fun startStaticNoise() {
        if (!noiseEnabled || !isActiveSession) return
        staticFadeJob?.cancel()
        staticFadeJob = scope.launch {
            val sp = staticPlayer ?: runCatching {
                MediaPlayer.create(appContext, R.raw.snd_static)?.apply {
                    isLooping = true
                    setVolume(0f, 0f)
                }
            }.getOrNull()?.also { staticPlayer = it } ?: return@launch

            val targetVol = (masterVolume * 0.7f * 0.4f).coerceIn(0f, 1f)
            runCatching {
                if (!sp.isPlaying) {
                    sp.setVolume(0f, 0f)
                    sp.start()
                }
            }
            val steps = 8
            for (s in 1..steps) {
                val v = targetVol * (s / steps.toFloat())
                runCatching { sp.setVolume(v, v) }
                delay(70L)
            }
        }
    }

    private fun stopStaticNoise() {
        staticFadeJob?.cancel()
        staticPlayer?.let { sp ->
            runCatching {
                if (sp.isPlaying) sp.stop()
                sp.release()
            }
        }
        staticPlayer = null
    }

    private fun playTuneNoise() {
        if (!noiseEnabled) return
        tuneFadeJob?.cancel()
        stopTuneNoiseImmediate()
        val tp = runCatching {
            MediaPlayer.create(appContext, R.raw.snd_tune)?.apply {
                isLooping = false
            }
        }.getOrNull()?.also { tunePlayer = it } ?: return

        tuneStartedAtMs = System.currentTimeMillis()
        tuningBurstUntilMs = tuneStartedAtMs + 1_600L

        runCatching {
            val dur = tp.duration
            val maxStart = (dur - 7_000).coerceAtLeast(0)
            val offset = if (maxStart > 0) Random.nextInt(maxStart) else 0
            tp.seekTo(offset)
            tp.setVolume(masterVolume, masterVolume)
            tp.start()
        }

        tuneFadeJob = scope.launch {
            delay(6_000L)
            fadeOutTuneNoiseNow()
        }
    }

    private fun fadeOutTuneNoise() {
        val tp = tunePlayer ?: return
        tuneFadeJob?.cancel()
        tuneFadeJob = scope.launch {
            val elapsed = System.currentTimeMillis() - tuneStartedAtMs
            val waitMs = (1_500L - elapsed).coerceAtLeast(0L)
            if (waitMs > 0) delay(waitMs)
            fadeOutTuneNoiseNow()
        }
    }

    private suspend fun fadeOutTuneNoiseNow() {
        val tp = tunePlayer ?: return
        val steps = 6
        for (s in steps downTo 0) {
            val v = masterVolume * (s / steps.toFloat())
            runCatching { if (tp.isPlaying) tp.setVolume(v, v) }
            delay(65L)
        }
        stopTuneNoiseImmediate()
    }

    private fun stopTuneNoiseImmediate() {
        tuneFadeJob?.cancel()
        tuningBurstUntilMs = 0L
        tunePlayer?.let { tp ->
            runCatching {
                if (tp.isPlaying) tp.stop()
                tp.release()
            }
        }
        tunePlayer = null
    }

    fun releasePlayers() {
        stop()
        exoPlayer?.let {
            it.removeListener(playerListener)
            it.release()
        }
        exoPlayer = null
    }

    companion object {
        @Volatile
        private var INSTANCE: RadioAudioEngine? = null

        fun getInstance(context: Context): RadioAudioEngine {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: RadioAudioEngine(context).also { INSTANCE = it }
            }
        }
    }
}
