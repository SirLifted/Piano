package com.example.piano.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.util.Log
import com.example.piano.model.PianoNote
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.ConcurrentHashMap

class PianoAudioEngine(private val context: Context) {

    private val tag = "PianoAudioEngine"
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    private var soundPool: SoundPool? = null
    private val midiToSoundId = ConcurrentHashMap<Int, Int>()
    private val activeStreams = ConcurrentHashMap<Int, Int>()

    private var highClickSoundId: Int = 0
    private var lowClickSoundId: Int = 0

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _loadingProgress = MutableStateFlow(0f)
    val loadingProgress: StateFlow<Float> = _loadingProgress.asStateFlow()

    private var currentInstrument: Instrument = Instrument.GRAND_PIANO
    var isSustainEnabled: Boolean = false
    var masterVolume: Float = 1.0f

    init {
        initSoundPool()
        loadInstrument(Instrument.GRAND_PIANO)
    }

    private fun initSoundPool() {
        soundPool?.release()
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(32)
            .setAudioAttributes(audioAttributes)
            .build()
    }

    fun setInstrument(instrument: Instrument) {
        if (currentInstrument == instrument) return
        currentInstrument = instrument
        loadInstrument(instrument)
    }

    private fun loadInstrument(instrument: Instrument) {
        scope.launch {
            _isLoading.value = true
            _loadingProgress.value = 0f
            activeStreams.clear()
            midiToSoundId.clear()

            val cacheDir = File(context.cacheDir, "sounds_${instrument.name}").apply {
                if (!exists()) mkdirs()
            }

            // Metronome clicks
            val highClickFile = File(cacheDir, "click_high.wav")
            if (!highClickFile.exists()) {
                SoundSynthesizer.synthesizeMetronomeClick(isHigh = true, highClickFile)
            }
            highClickSoundId = soundPool?.load(highClickFile.absolutePath, 1) ?: 0

            val lowClickFile = File(cacheDir, "click_low.wav")
            if (!lowClickFile.exists()) {
                SoundSynthesizer.synthesizeMetronomeClick(isHigh = false, lowClickFile)
            }
            lowClickSoundId = soundPool?.load(lowClickFile.absolutePath, 1) ?: 0

            // Generate chromatic range: C2 (MIDI 36) to C7 (MIDI 96) = 61 notes
            val notes = PianoNote.generateRange(36, 96)
            val totalNotes = notes.size

            for ((index, note) in notes.withIndex()) {
                val soundFile = File(cacheDir, "note_${note.midiNumber}.wav")
                if (!soundFile.exists()) {
                    SoundSynthesizer.synthesizeNoteWav(
                        frequency = note.frequency,
                        instrument = instrument,
                        durationSeconds = when (instrument) {
                            Instrument.PIPE_ORGAN, Instrument.CHURCH_ORGAN -> 3.0
                            Instrument.VIOLIN, Instrument.TRUMPET, Instrument.SAXOPHONE, Instrument.LEAD_GUITAR -> 2.6
                            else -> 2.2
                        },
                        destinationFile = soundFile
                    )
                }

                val soundId = soundPool?.load(soundFile.absolutePath, 1) ?: 0
                if (soundId != 0) {
                    midiToSoundId[note.midiNumber] = soundId
                }

                _loadingProgress.value = (index + 1).toFloat() / totalNotes
            }

            _isLoading.value = false
        }
    }

    fun playNote(midiNumber: Int, velocity: Float = 1.0f) {
        val soundId = midiToSoundId[midiNumber] ?: return
        val vol = (velocity * masterVolume).coerceIn(0.1f, 1.0f)
        val streamId = soundPool?.play(soundId, vol, vol, 1, 0, 1.0f) ?: 0
        if (streamId != 0) {
            activeStreams[midiNumber] = streamId
        }
    }

    fun stopNote(midiNumber: Int) {
        if (!isSustainEnabled) {
            val streamId = activeStreams.remove(midiNumber)
            if (streamId != null && streamId != 0) {
                // Smoothly stop stream
                soundPool?.stop(streamId)
            }
        }
    }

    fun playMetronomeClick(isHigh: Boolean) {
        val soundId = if (isHigh) highClickSoundId else lowClickSoundId
        if (soundId != 0) {
            soundPool?.play(soundId, masterVolume * 0.9f, masterVolume * 0.9f, 2, 0, 1.0f)
        }
    }

    fun release() {
        soundPool?.release()
        soundPool = null
        midiToSoundId.clear()
        activeStreams.clear()
    }
}
