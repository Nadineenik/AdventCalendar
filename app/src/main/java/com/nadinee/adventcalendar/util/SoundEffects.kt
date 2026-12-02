package com.nadinee.adventcalendar.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object SoundEffects {
    fun playCrystalChime(enabled: Boolean) {
        if (!enabled) return
        thread(isDaemon = true, name = "CrystalChime") {
            runCatching {
                val sampleRate = 22050
                val durationSec = 0.45
                val numSamples = (sampleRate * durationSec).toInt()
                val buffer = ShortArray(numSamples)

                // Two overlapping crystal bell harmonics: E6 (1318.5 Hz) and B6 (1975.5 Hz)
                val f1 = 1318.51
                val f2 = 1975.53
                val secondNoteOffset = (sampleRate * 0.11).toInt()

                for (i in 0 until numSamples) {
                    val t1 = i.toDouble() / sampleRate
                    val env1 = exp(-8.0 * t1)
                    var sample = sin(2.0 * PI * f1 * t1) * env1 * 0.45
                    sample += sin(2.0 * PI * f1 * 2.0 * t1) * env1 * 0.12

                    if (i >= secondNoteOffset) {
                        val t2 = (i - secondNoteOffset).toDouble() / sampleRate
                        val env2 = exp(-7.5 * t2)
                        sample += sin(2.0 * PI * f2 * t2) * env2 * 0.45
                        sample += sin(2.0 * PI * f2 * 2.0 * t2) * env2 * 0.10
                    }
                    val clamped = (sample * Short.MAX_VALUE * 0.35).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    buffer[i] = clamped.toShort()
                }

                val track =
                    AudioTrack.Builder()
                        .setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build()
                        )
                        .setAudioFormat(
                            AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(sampleRate)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build()
                        )
                        .setBufferSizeInBytes(buffer.size * 2)
                        .setTransferMode(AudioTrack.MODE_STATIC)
                        .build()

                track.write(buffer, 0, buffer.size)
                track.play()
                Thread.sleep(500)
                track.release()
            }
        }
    }
}
