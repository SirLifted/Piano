package com.example.piano.audio

import java.io.DataOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.*

enum class Instrument(val displayName: String) {
    GRAND_PIANO("Grand Piano"),
    TRUMPET("Trumpet"),
    PIPE_ORGAN("Pipe Organ"),
    SAXOPHONE("Saxophone"),
    CHURCH_ORGAN("Church Organ"),
    VIOLIN("Violin"),
    FLUTE("Flute"),
    LEAD_GUITAR("Lead Guitar")
}

object SoundSynthesizer {

    private const val SAMPLE_RATE = 44100
    private const val NUM_CHANNELS = 1
    private const val BITS_PER_SAMPLE = 16

    /**
     * Synthesizes audio samples for an instrument note and saves as a standard RIFF/WAV file.
     */
    fun synthesizeNoteWav(
        frequency: Double,
        instrument: Instrument,
        durationSeconds: Double = 2.4,
        destinationFile: File
    ) {
        val totalSamples = (SAMPLE_RATE * durationSeconds).toInt()
        val pcmData = ShortArray(totalSamples)

        when (instrument) {
            Instrument.GRAND_PIANO -> synthesizeGrandPiano(frequency, totalSamples, pcmData)
            Instrument.TRUMPET -> synthesizeTrumpet(frequency, totalSamples, pcmData)
            Instrument.PIPE_ORGAN -> synthesizePipeOrgan(frequency, totalSamples, pcmData)
            Instrument.SAXOPHONE -> synthesizeSaxophone(frequency, totalSamples, pcmData)
            Instrument.CHURCH_ORGAN -> synthesizeChurchOrgan(frequency, totalSamples, pcmData)
            Instrument.VIOLIN -> synthesizeViolin(frequency, totalSamples, pcmData)
            Instrument.FLUTE -> synthesizeFlute(frequency, totalSamples, pcmData)
            Instrument.LEAD_GUITAR -> synthesizeLeadGuitar(frequency, totalSamples, pcmData)
        }

        writeWavFile(pcmData, destinationFile)
    }

    /**
     * Generates a woodblock / click sound for the metronome.
     */
    fun synthesizeMetronomeClick(isHigh: Boolean, destinationFile: File) {
        val duration = 0.08 // 80ms
        val totalSamples = (SAMPLE_RATE * duration).toInt()
        val pcmData = ShortArray(totalSamples)
        val freq = if (isHigh) 1600.0 else 1000.0

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val envelope = exp(-t * 50.0)
            val sample = sin(2.0 * PI * freq * t) * envelope
            pcmData[i] = (sample * 26000).toInt().coerceIn(-32768, 32767).toShort()
        }

        writeWavFile(pcmData, destinationFile)
    }

    private fun synthesizeGrandPiano(freq: Double, totalSamples: Int, out: ShortArray) {
        val b = 0.00015 // Inharmonicity coefficient
        val harmonics = doubleArrayOf(1.0, 0.65, 0.40, 0.25, 0.15, 0.08, 0.04)
        val decayMultiplier = (freq / 440.0).coerceIn(0.6, 3.5)

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            var sample = 0.0

            for (k in harmonics.indices) {
                val harmonicIndex = k + 1
                val harmonicFreq = harmonicIndex * freq * sqrt(1.0 + b * harmonicIndex * harmonicIndex)
                if (harmonicFreq > SAMPLE_RATE / 2.0) break

                val decayRate = (1.5 + k * 1.8) * decayMultiplier
                val envelope = exp(-t * decayRate)
                sample += harmonics[k] * sin(2.0 * PI * harmonicFreq * t) * envelope
            }

            // Percussive hammer click transient in the first 25ms
            if (t < 0.025) {
                val clickEnv = exp(-t * 220.0)
                val noise = ((i * 1103515245 + 12345) % 65536) / 32768.0 - 1.0
                sample += 0.3 * noise * clickEnv
            }

            val attack = if (t < 0.005) t / 0.005 else 1.0
            sample *= attack
            out[i] = (sample * 24000.0).toInt().coerceIn(-32768, 32767).toShort()
        }
    }

    private fun synthesizeTrumpet(freq: Double, totalSamples: Int, out: ShortArray) {
        val harmonics = doubleArrayOf(1.0, 0.85, 0.70, 0.55, 0.38, 0.25, 0.15, 0.08)
        for (i in 0 until totalSamples) {
            val t = i.toDouble() / SAMPLE_RATE

            // Vibrato starts after 0.15s (5.5 Hz)
            val vibrato = if (t > 0.15) sin(2.0 * PI * 5.5 * (t - 0.15)) * 0.006 * min(1.0, (t - 0.15) * 4.0) else 0.0
            val modFreq = freq * (1.0 + vibrato)

            var sample = 0.0
            for (k in harmonics.indices) {
                val hFreq = (k + 1) * modFreq
                if (hFreq < SAMPLE_RATE / 2.0) {
                    sample += harmonics[k] * sin(2.0 * PI * hFreq * t)
                }
            }

            // Brass lip attack (swell in first 30ms with slight buzz)
            val attack = if (t < 0.03) (t / 0.03).pow(1.5) else 1.0
            val decay = exp(-t * 1.1)

            if (t < 0.04) {
                val buzz = sin(2.0 * PI * freq * 0.5 * t) * exp(-t * 80.0) * 0.2
                sample += buzz
            }

            out[i] = (sample * attack * decay * 22000.0).toInt().coerceIn(-32768, 32767).toShort()
        }
    }

    private fun synthesizePipeOrgan(freq: Double, totalSamples: Int, out: ShortArray) {
        // Cathedral pipe organ mixture (16', 8', 4', 2-2/3', 2', 1-3/5')
        val ranks = listOf(
            0.5 to 0.45,  // 16' sub-octave
            1.0 to 1.0,   // 8' principal
            2.0 to 0.65,  // 4' octave
            3.0 to 0.35,  // 2-2/3' twelfth
            4.0 to 0.28,  // 2' fifteenth
            5.0 to 0.15   // 1-3/5' tierce
        )

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            var sample = 0.0
            for ((mult, amp) in ranks) {
                val hFreq = freq * mult
                if (hFreq < SAMPLE_RATE / 2.0) {
                    sample += amp * sin(2.0 * PI * hFreq * t)
                }
            }

            // Pipe chiff transient in first 20ms
            if (t < 0.02) {
                val chiff = ((i * 1103515245 + 54321) % 65536) / 32768.0 - 1.0
                sample += chiff * 0.15 * exp(-t * 150.0)
            }

            val attack = if (t < 0.02) t / 0.02 else 1.0
            val sustain = exp(-t * 0.6) // Long grand cathedral sustain
            out[i] = (sample * attack * sustain * 18000.0).toInt().coerceIn(-32768, 32767).toShort()
        }
    }

    private fun synthesizeSaxophone(freq: Double, totalSamples: Int, out: ShortArray) {
        // Reed instrument with prominent lower odd & even harmonics
        val harmonics = doubleArrayOf(1.0, 0.80, 0.90, 0.45, 0.60, 0.30, 0.25, 0.12)
        for (i in 0 until totalSamples) {
            val t = i.toDouble() / SAMPLE_RATE

            // Warm expressive vibrato (5.0 Hz)
            val vibrato = if (t > 0.12) sin(2.0 * PI * 5.0 * (t - 0.12)) * 0.008 * min(1.0, (t - 0.12) * 3.0) else 0.0
            val modFreq = freq * (1.0 + vibrato)

            var sample = 0.0
            for (k in harmonics.indices) {
                val hFreq = (k + 1) * modFreq
                if (hFreq < SAMPLE_RATE / 2.0) {
                    sample += harmonics[k] * sin(2.0 * PI * hFreq * t)
                }
            }

            // Reed bite attack in first 25ms
            if (t < 0.025) {
                val noise = ((i * 1664525 + 1013904223) % 65536) / 32768.0 - 1.0
                sample += noise * 0.2 * exp(-t * 120.0)
            }

            val attack = if (t < 0.02) t / 0.02 else 1.0
            val decay = exp(-t * 1.0)
            out[i] = (sample * attack * decay * 21000.0).toInt().coerceIn(-32768, 32767).toShort()
        }
    }

    private fun synthesizeChurchOrgan(freq: Double, totalSamples: Int, out: ShortArray) {
        // Devotional organ with gentle beating tremulant (detuned dual pipe rank)
        val harmonics = doubleArrayOf(1.0, 0.70, 0.45, 0.30, 0.20, 0.12)
        for (i in 0 until totalSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            var sample = 0.0

            for (k in harmonics.indices) {
                val hFreq1 = (k + 1) * freq
                val hFreq2 = (k + 1) * freq * 1.0025 // Subtle chorus beat
                if (hFreq1 < SAMPLE_RATE / 2.0) {
                    sample += harmonics[k] * 0.6 * sin(2.0 * PI * hFreq1 * t)
                }
                if (hFreq2 < SAMPLE_RATE / 2.0) {
                    sample += harmonics[k] * 0.4 * sin(2.0 * PI * hFreq2 * t)
                }
            }

            val attack = if (t < 0.03) t / 0.03 else 1.0
            val sustain = exp(-t * 0.7)
            out[i] = (sample * attack * sustain * 20000.0).toInt().coerceIn(-32768, 32767).toShort()
        }
    }

    private fun synthesizeViolin(freq: Double, totalSamples: Int, out: ShortArray) {
        // Bowed string: sawtooth-like harmonic series (~1/k roll-off)
        val harmonics = doubleArrayOf(1.0, 0.55, 0.38, 0.28, 0.22, 0.16, 0.12, 0.08, 0.05)
        for (i in 0 until totalSamples) {
            val t = i.toDouble() / SAMPLE_RATE

            // Lyrical violinist vibrato (6.0 Hz)
            val vibrato = if (t > 0.1) sin(2.0 * PI * 6.0 * (t - 0.1)) * 0.009 * min(1.0, (t - 0.1) * 3.5) else 0.0
            val modFreq = freq * (1.0 + vibrato)

            var sample = 0.0
            for (k in harmonics.indices) {
                val hFreq = (k + 1) * modFreq
                if (hFreq < SAMPLE_RATE / 2.0) {
                    sample += harmonics[k] * sin(2.0 * PI * hFreq * t)
                }
            }

            // Bow scratch transient in initial 30ms
            if (t < 0.03) {
                val bowNoise = ((i * 214013 + 2531011) % 65536) / 32768.0 - 1.0
                sample += bowNoise * 0.25 * exp(-t * 100.0)
            }

            val attack = if (t < 0.035) (t / 0.035).pow(1.3) else 1.0
            val sustain = exp(-t * 0.85)
            out[i] = (sample * attack * sustain * 22000.0).toInt().coerceIn(-32768, 32767).toShort()
        }
    }

    private fun synthesizeFlute(freq: Double, totalSamples: Int, out: ShortArray) {
        // Pure breathy woodwind (fundamental dominant with gentle embouchure noise)
        for (i in 0 until totalSamples) {
            val t = i.toDouble() / SAMPLE_RATE

            // Soft delicate vibrato (5.0 Hz)
            val vibrato = if (t > 0.1) sin(2.0 * PI * 5.0 * (t - 0.1)) * 0.004 * min(1.0, (t - 0.1) * 2.5) else 0.0
            val modFreq = freq * (1.0 + vibrato)

            var sample = sin(2.0 * PI * modFreq * t) * 1.0
            if (modFreq * 2.0 < SAMPLE_RATE / 2.0) sample += sin(2.0 * PI * modFreq * 2.0 * t) * 0.18
            if (modFreq * 3.0 < SAMPLE_RATE / 2.0) sample += sin(2.0 * PI * modFreq * 3.0 * t) * 0.08
            if (modFreq * 4.0 < SAMPLE_RATE / 2.0) sample += sin(2.0 * PI * modFreq * 4.0 * t) * 0.03

            // Airy breath chiff in first 35ms
            if (t < 0.035) {
                val breath = ((i * 1103515245 + 12345) % 65536) / 32768.0 - 1.0
                sample += breath * 0.18 * exp(-t * 80.0)
            }

            val attack = if (t < 0.03) (t / 0.03).pow(1.2) else 1.0
            val sustain = exp(-t * 1.2)
            out[i] = (sample * attack * sustain * 26000.0).toInt().coerceIn(-32768, 32767).toShort()
        }
    }

    private fun synthesizeLeadGuitar(freq: Double, totalSamples: Int, out: ShortArray) {
        // Electric guitar with pick attack, warm overtones, and soft-clipping tube saturation
        val harmonics = doubleArrayOf(1.0, 0.72, 0.52, 0.36, 0.22, 0.12, 0.06)
        for (i in 0 until totalSamples) {
            val t = i.toDouble() / SAMPLE_RATE

            // Subtle finger vibrato on lead guitar after 0.2s (5.8 Hz)
            val vibrato = if (t > 0.2) sin(2.0 * PI * 5.8 * (t - 0.2)) * 0.007 * min(1.0, (t - 0.2) * 2.0) else 0.0
            val modFreq = freq * (1.0 + vibrato)

            var raw = 0.0
            for (k in harmonics.indices) {
                val hFreq = (k + 1) * modFreq
                if (hFreq < SAMPLE_RATE / 2.0) {
                    raw += harmonics[k] * sin(2.0 * PI * hFreq * t)
                }
            }

            // Sharp pick click in first 15ms
            if (t < 0.015) {
                val pick = ((i * 48271 + 3991) % 65536) / 32768.0 - 1.0
                raw += pick * 0.35 * exp(-t * 200.0)
            }

            val attack = if (t < 0.008) t / 0.008 else 1.0
            val decay = exp(-t * 1.1)

            // Warm tube saturation via tanh waveshaper for singing electric sustain
            val saturated = tanh(raw * attack * decay * 1.5)
            out[i] = (saturated * 25000.0).toInt().coerceIn(-32768, 32767).toShort()
        }
    }

    private fun writeWavFile(pcmData: ShortArray, file: File) {
        val totalAudioLen = (pcmData.size * 2).toLong()
        val totalDataLen = totalAudioLen + 36
        val byteRate = (SAMPLE_RATE * NUM_CHANNELS * BITS_PER_SAMPLE / 8).toLong()

        FileOutputStream(file).use { fos ->
            val out = DataOutputStream(fos)
            // RIFF header
            out.writeBytes("RIFF")
            out.writeInt(Integer.reverseBytes(totalDataLen.toInt()))
            out.writeBytes("WAVE")
            // fmt chunk
            out.writeBytes("fmt ")
            out.writeInt(Integer.reverseBytes(16))
            out.writeShort(java.lang.Short.reverseBytes(1.toShort()).toInt())
            out.writeShort(java.lang.Short.reverseBytes(NUM_CHANNELS.toShort()).toInt())
            out.writeInt(Integer.reverseBytes(SAMPLE_RATE))
            out.writeInt(Integer.reverseBytes(byteRate.toInt()))
            out.writeShort(java.lang.Short.reverseBytes((NUM_CHANNELS * BITS_PER_SAMPLE / 8).toShort()).toInt())
            out.writeShort(java.lang.Short.reverseBytes(BITS_PER_SAMPLE.toShort()).toInt())
            // data chunk
            out.writeBytes("data")
            out.writeInt(Integer.reverseBytes(totalAudioLen.toInt()))

            // PCM samples (Little Endian)
            val byteBuffer = ByteArray(pcmData.size * 2)
            var bIdx = 0
            for (sample in pcmData) {
                byteBuffer[bIdx++] = (sample.toInt() and 0xFF).toByte()
                byteBuffer[bIdx++] = ((sample.toInt() shr 8) and 0xFF).toByte()
            }
            out.write(byteBuffer)
            out.flush()
        }
    }
}
