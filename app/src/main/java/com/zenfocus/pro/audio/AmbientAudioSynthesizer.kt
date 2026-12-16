package com.zenfocus.pro.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.zenfocus.pro.data.model.AmbientSound
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight PCM ambient audio synthesizer with ultra-low CPU overhead.
 * Generates clean meditative audio offline without bloated media files.
 */
class AmbientAudioSynthesizer {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var playJob: Job? = null

    @Volatile
    private var currentSound: AmbientSound = AmbientSound.OM_CHANTING

    @Volatile
    private var masterVolume: Float = 0.72f

    @Volatile
    private var isPlayingFlag: Boolean = false

    fun isPlaying(): Boolean = isPlayingFlag

    fun currentSound(): AmbientSound = currentSound

    fun setVolume(volume: Float) {
        masterVolume = volume.coerceIn(0f, 1f)
    }

    fun start(sound: AmbientSound, volume: Float) {
        masterVolume = volume.coerceIn(0f, 1f)
        if (isPlayingFlag && currentSound == sound) {
            return
        }
        currentSound = sound
        restartStream(sound)
    }

    fun stop() {
        isPlayingFlag = false
        val job = playJob
        playJob = null
        job?.cancel()
    }

    fun release() {
        stop()
    }

    private fun restartStream(sound: AmbientSound) {
        val oldJob = playJob
        isPlayingFlag = true
        playJob = scope.launch {
            oldJob?.cancelAndJoin()
            runAudioLoop(sound)
        }
    }

    private fun runAudioLoop(sound: AmbientSound) {
        val sampleRate = 22050
        val minBufferBytes = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        val chunkSamples = (minBufferBytes / 2).coerceAtLeast(1024)
        val pcmBuffer = ShortArray(chunkSamples)

        val audioTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBufferBytes * 2)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        try {
            audioTrack.play()
            var sampleIndex = 0L
            var rainFilterState = 0.0
            var windFilterState1 = 0.0
            var windFilterState2 = 0.0
            val random = Random(System.nanoTime())
            val twoPi = 2.0 * PI

            while (isPlayingFlag && scope.isActive) {
                val vol = masterVolume.toDouble()
                for (i in 0 until chunkSamples) {
                    val t = sampleIndex.toDouble() / sampleRate
                    val rawSample = when (sound) {
                        AmbientSound.OM_CHANTING -> {
                            // 136.1 Hz sacred Om fundamental + warm overtones & gentle breath swell
                            val breath = 0.65 + 0.35 * sin(twoPi * 0.14 * t)
                            val f1 = sin(twoPi * 136.1 * t)
                            val f2 = 0.42 * sin(twoPi * 272.2 * t)
                            val f3 = 0.18 * sin(twoPi * 408.3 * t)
                            val sub = 0.25 * sin(twoPi * 68.05 * t)
                            (f1 + f2 + f3 + sub) * 0.34 * breath
                        }

                        AmbientSound.GENTLE_RAIN -> {
                            val white = random.nextDouble(-1.0, 1.0)
                            rainFilterState = rainFilterState * 0.88 + white * 0.12
                            val droplet = if (random.nextFloat() < 0.002f) {
                                sin(twoPi * (700.0 + random.nextInt(400)) * t) * 0.18
                            } else {
                                0.0
                            }
                            (rainFilterState * 1.45 + droplet).coerceIn(-0.9, 0.9) * 0.45
                        }

                        AmbientSound.TIBETAN_BOWL -> {
                            val cycleSec = t % 4.5
                            val attack = (cycleSec / 0.06).coerceIn(0.0, 1.0)
                            val decay = kotlin.math.exp(-cycleSec * 0.72)
                            val env = attack * decay
                            val base = sin(twoPi * 432.0 * t)
                            val h2 = 0.45 * sin(twoPi * 864.0 * t)
                            val h3 = 0.22 * sin(twoPi * 1296.0 * t)
                            val shimmer = 0.92 + 0.08 * sin(twoPi * 3.2 * t)
                            (base + h2 + h3) * 0.35 * env * shimmer
                        }

                        AmbientSound.FOREST_BREEZE -> {
                            val white = random.nextDouble(-1.0, 1.0)
                            windFilterState1 = windFilterState1 * 0.96 + white * 0.04
                            windFilterState2 = windFilterState2 * 0.94 + windFilterState1 * 0.06
                            val gust = 0.45 + 0.55 * (0.5 + 0.5 * sin(twoPi * 0.11 * t))
                            (windFilterState2 * 3.2 * gust).coerceIn(-0.85, 0.85) * 0.5
                        }
                    }

                    // Gentle 1.5s fade-in from sample 0
                    val fadeIn = (sampleIndex / (sampleRate * 1.5)).coerceIn(0.0, 1.0)
                    val scaled = (rawSample * vol * fadeIn * Short.MAX_VALUE)
                        .toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    pcmBuffer[i] = scaled.toShort()
                    sampleIndex++
                }

                if (!isPlayingFlag) break
                audioTrack.write(pcmBuffer, 0, chunkSamples)
            }
        } catch (_: Throwable) {
            // Gracefully exit audio loop if interrupted or audio device unavailable
        } finally {
            runCatching {
                audioTrack.pause()
                audioTrack.flush()
                audioTrack.stop()
                audioTrack.release()
            }
        }
    }
}
