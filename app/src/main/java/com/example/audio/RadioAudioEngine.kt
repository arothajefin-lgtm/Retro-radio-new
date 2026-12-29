package com.example.audio

import android.content.Context
import android.media.MediaPlayer
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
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
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.nio.ByteBuffer
import java.nio.ByteOrder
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
class RadioAudioEngine(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _playbackStatus = MutableStateFlow(PlaybackStatus.IDLE)
    val playbackStatus: StateFlow<PlaybackStatus> = _playbackStatus.asStateFlow()

    private val _vuLevel = MutableStateFlow(0f)
    val vuLevel: StateFlow<Float> = _vuLevel.asStateFlow()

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

    private var stallJob: Job? = null
    private var staticFadeJob: Job? = null
    private var tuneFadeJob: Job? = null

    private var staticPlayer: MediaPlayer? = null
    private var tunePlayer: MediaPlayer? = null

    private val audioBufferSink = object : TeeAudioProcessor.AudioBufferSink {
        override fun flush(sampleRateHz: Int, channelCount: Int, encoding: Int) {
            currentEncoding = encoding
            latestPcmLevel = 0f
        }

        override fun handleBuffer(buffer: ByteBuffer) {
            val dup = buffer.duplicate().order(ByteOrder.LITTLE_ENDIAN)
            val remaining = dup.remaining()
            if (remaining < 2) return

            var sumSquares = 0.0
            var sampleCount = 0

            if (currentEncoding == C.ENCODING_PCM_FLOAT && remaining >= 4) {
                val floatCount = remaining / 4
                val step = maxOf(1, floatCount / 128)
                var idx = 0
                while (idx < floatCount) {
                    val sample = dup.getFloat(idx * 4).toDouble().coerceIn(-1.0, 1.0)
                    sumSquares += sample * sample
                    sampleCount++
                    idx += step
                }
            } else {
                val shortCount = remaining / 2
                val step = maxOf(1, shortCount / 128)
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

    private val player: ExoPlayer

    init {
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

        player = ExoPlayer.Builder(appContext, renderersFactory)
            .setMediaSourceFactory(mediaSourceFactory)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .build()
            .apply {
                volume = masterVolume
                addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(playbackState: Int) {
                        if (!isActiveSession) return
                        when (playbackState) {
                            Player.STATE_BUFFERING -> {
                                if (_playbackStatus.value == PlaybackStatus.PLAYING) {
                                    _playbackStatus.value = PlaybackStatus.BUFFERING
                                } else {
                                    _playbackStatus.value = PlaybackStatus.CONNECTING
                                }
                                scheduleStallRetry()
                            }

                            Player.STATE_READY -> {
                                if (playWhenReady) {
                                    stallRetryCount = 0
                                    stallJob?.cancel()
                                    _playbackStatus.value = PlaybackStatus.PLAYING
                                    fadeOutTuneNoise()
                                    updateStaticNoise(active = true)
                                }
                            }

                            Player.STATE_ENDED -> {
                                // Live streams shouldn't end; attempt gentle restart once if active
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
                        if (!isActiveSession) return
                        if (isPlaying) {
                            stallRetryCount = 0
                            stallJob?.cancel()
                            _playbackStatus.value = PlaybackStatus.PLAYING
                            fadeOutTuneNoise()
                            updateStaticNoise(active = true)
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
                })
            }

        initEffectPlayers()
        startVuMeterLoop()
    }

    private fun initEffectPlayers() {
        runCatching {
            staticPlayer = MediaPlayer.create(appContext, R.raw.snd_static)?.apply {
                isLooping = true
                setVolume(0f, 0f)
            }
        }
        runCatching {
            tunePlayer = MediaPlayer.create(appContext, R.raw.snd_tune)?.apply {
                isLooping = false
                setVolume(0f, 0f)
            }
        }
    }

    private fun startVuMeterLoop() {
        scope.launch {
            var smoothed = 0f
            while (isActive) {
                val status = _playbackStatus.value
                val playing = isActiveSession && status == PlaybackStatus.PLAYING
                val now = System.currentTimeMillis()
                var target = 0f

                if (playing) {
                    val freshPcm = (now - latestPcmTimestamp) < 400L
                    target = if (freshPcm) {
                        latestPcmLevel * masterVolume
                    } else {
                        (0.22f + Random.nextFloat() * 0.48f) * masterVolume
                    }
                }
                if (now < tuningBurstUntilMs && noiseEnabled) {
                    target = maxOf(target, (0.45f + Random.nextFloat() * 0.40f) * masterVolume)
                }

                val factor = if (target > smoothed) 0.58f else 0.20f
                smoothed += (target - smoothed) * factor
                if (smoothed < 0.005f && target == 0f) smoothed = 0f
                _vuLevel.value = smoothed.coerceIn(0f, 1f)
                delay(60L)
            }
        }
    }

    fun playStation(station: RadioStation) {
        currentStation = station
        isActiveSession = true
        stallRetryCount = 0
        triedProgressiveFallback = false
        _playbackStatus.value = PlaybackStatus.CONNECTING
        playTuneNoise()
        updateStaticNoise(active = false)
        startStream(station, forceProgressive = false)
    }

    private fun startStream(station: RadioStation, forceProgressive: Boolean) {
        val builder = MediaItem.Builder().setUri(station.urlResolved)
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
        player.stop()
        player.clearMediaItems()
        updateStaticNoise(active = false)
        stopTuneNoiseImmediate()
        _playbackStatus.value = PlaybackStatus.IDLE
    }

    fun setVolume(volume: Float) {
        masterVolume = volume.coerceIn(0f, 1f)
        player.volume = masterVolume
        if (isActiveSession && _playbackStatus.value == PlaybackStatus.PLAYING && noiseEnabled) {
            val staticVol = (masterVolume * 0.7f * 0.4f).coerceIn(0f, 1f)
            staticPlayer?.setVolume(staticVol, staticVol)
        }
        if (tuneFadeJob?.isActive != true && tunePlayer?.isPlaying == true) {
            tunePlayer?.setVolume(masterVolume, masterVolume)
        }
    }

    fun setNoiseEnabled(enabled: Boolean) {
        noiseEnabled = enabled
        if (!enabled) {
            updateStaticNoise(active = false)
            stopTuneNoiseImmediate()
        } else if (isActiveSession && _playbackStatus.value == PlaybackStatus.PLAYING) {
            updateStaticNoise(active = true)
        }
    }

    private fun scheduleStallRetry() {
        stallJob?.cancel()
        stallJob = scope.launch {
            delay(12_000L)
            if (isActiveSession && player.playbackState == Player.STATE_BUFFERING && stallRetryCount < 2) {
                stallRetryCount++
                currentStation?.let { startStream(it, forceProgressive = triedProgressiveFallback) }
            }
        }
    }

    private fun handleFailure() {
        isActiveSession = false
        stallJob?.cancel()
        player.stop()
        updateStaticNoise(active = false)
        fadeOutTuneNoise()
        _playbackStatus.value = PlaybackStatus.ERROR
    }

    private fun updateStaticNoise(active: Boolean) {
        val sp = staticPlayer ?: return
        staticFadeJob?.cancel()
        staticFadeJob = scope.launch {
            if (active && noiseEnabled) {
                val targetVol = (masterVolume * 0.7f * 0.4f).coerceIn(0f, 1f)
                if (!sp.isPlaying) {
                    runCatching {
                        sp.setVolume(0f, 0f)
                        sp.start()
                    }
                }
                val steps = 10
                for (s in 1..steps) {
                    val v = targetVol * (s / steps.toFloat())
                    runCatching { sp.setVolume(v, v) }
                    delay(80L)
                }
            } else {
                if (sp.isPlaying) {
                    val startVol = (masterVolume * 0.7f * 0.4f).coerceIn(0f, 1f)
                    val steps = 6
                    for (s in steps downTo 0) {
                        val v = startVol * (s / steps.toFloat())
                        runCatching { sp.setVolume(v, v) }
                        delay(50L)
                    }
                    runCatching { sp.pause() }
                }
            }
        }
    }

    private fun playTuneNoise() {
        if (!noiseEnabled) return
        val tp = tunePlayer ?: return
        tuneFadeJob?.cancel()
        tuneStartedAtMs = System.currentTimeMillis()
        tuningBurstUntilMs = tuneStartedAtMs + 1_600L

        runCatching {
            val dur = tp.duration
            val maxStart = (dur - 7_000).coerceAtLeast(0)
            val offset = if (maxStart > 0) Random.nextInt(maxStart) else 0
            tp.seekTo(offset)
            tp.setVolume(masterVolume, masterVolume)
            if (!tp.isPlaying) tp.start()
        }

        tuneFadeJob = scope.launch {
            delay(6_000L)
            fadeOutTuneNoiseNow()
        }
    }

    private fun fadeOutTuneNoise() {
        val tp = tunePlayer ?: return
        if (!tp.isPlaying) return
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
        if (!tp.isPlaying) return
        val steps = 8
        for (s in steps downTo 0) {
            val v = masterVolume * (s / steps.toFloat())
            runCatching { tp.setVolume(v, v) }
            delay(70L)
        }
        runCatching { if (tp.isPlaying) tp.pause() }
    }

    private fun stopTuneNoiseImmediate() {
        tuneFadeJob?.cancel()
        tuningBurstUntilMs = 0L
        runCatching {
            tunePlayer?.let { tp ->
                tp.setVolume(0f, 0f)
                if (tp.isPlaying) tp.pause()
            }
        }
    }

    fun release() {
        stop()
        scope.cancel()
        runCatching { player.release() }
        runCatching { staticPlayer?.release() }
        runCatching { tunePlayer?.release() }
        staticPlayer = null
        tunePlayer = null
    }
}
