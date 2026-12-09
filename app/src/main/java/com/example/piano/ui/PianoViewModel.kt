package com.example.piano.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.piano.audio.Instrument
import com.example.piano.audio.PianoAudioEngine
import com.example.piano.model.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PianoViewModel(application: Application) : AndroidViewModel(application) {

    val audioEngine = PianoAudioEngine(application.applicationContext)
    private val recordingManager = RecordingManager(application.applicationContext)

    private val _activePressedKeys = MutableStateFlow<Set<Int>>(emptySet())
    val activePressedKeys: StateFlow<Set<Int>> = _activePressedKeys.asStateFlow()

    private val _guideKeys = MutableStateFlow<Set<Int>>(emptySet())
    val guideKeys: StateFlow<Set<Int>> = _guideKeys.asStateFlow()

    private val _currentInstrument = MutableStateFlow(Instrument.GRAND_PIANO)
    val currentInstrument: StateFlow<Instrument> = _currentInstrument.asStateFlow()

    private val _isSustainEnabled = MutableStateFlow(false)
    val isSustainEnabled: StateFlow<Boolean> = _isSustainEnabled.asStateFlow()

    // Base starting octave for visible keyboard (Default: C3 = MIDI 48, Octave 3)
    private val _startOctave = MutableStateFlow(3)
    val startOctave: StateFlow<Int> = _startOctave.asStateFlow()

    private val _octaveCount = MutableStateFlow(3) // 3 octaves visible at once
    val octaveCount: StateFlow<Int> = _octaveCount.asStateFlow()

    private val _noteLabelStyle = MutableStateFlow(NoteLabelStyle.ENGLISH)
    val noteLabelStyle: StateFlow<NoteLabelStyle> = _noteLabelStyle.asStateFlow()

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _savedRecordings = MutableStateFlow<List<UserRecording>>(emptyList())
    val savedRecordings: StateFlow<List<UserRecording>> = _savedRecordings.asStateFlow()

    private val _metronomeBpm = MutableStateFlow(120)
    val metronomeBpm: StateFlow<Int> = _metronomeBpm.asStateFlow()

    private val _isMetronomeRunning = MutableStateFlow(false)
    val isMetronomeRunning: StateFlow<Boolean> = _isMetronomeRunning.asStateFlow()

    private val _metronomeBeat = MutableStateFlow(0)
    val metronomeBeat: StateFlow<Int> = _metronomeBeat.asStateFlow()

    private val _activeSongTitle = MutableStateFlow<String?>(null)
    val activeSongTitle: StateFlow<String?> = _activeSongTitle.asStateFlow()

    private var metronomeJob: Job? = null
    private var songPlaybackJob: Job? = null

    init {
        loadSavedRecordings()
    }

    fun onKeyDown(midiNumber: Int) {
        if (!_activePressedKeys.value.contains(midiNumber)) {
            _activePressedKeys.value = _activePressedKeys.value + midiNumber
            audioEngine.playNote(midiNumber)
            recordingManager.onNotePressed(midiNumber)
        }
    }

    fun onKeyUp(midiNumber: Int) {
        if (_activePressedKeys.value.contains(midiNumber)) {
            _activePressedKeys.value = _activePressedKeys.value - midiNumber
            audioEngine.stopNote(midiNumber)
            recordingManager.onNoteReleased(midiNumber)
        }
    }

    fun toggleSustain() {
        val newState = !_isSustainEnabled.value
        _isSustainEnabled.value = newState
        audioEngine.isSustainEnabled = newState
    }

    fun setInstrument(instrument: Instrument) {
        _currentInstrument.value = instrument
        audioEngine.setInstrument(instrument)
    }

    fun shiftOctave(delta: Int) {
        val maxOct = (7 - _octaveCount.value).coerceAtLeast(2)
        val newOctave = (_startOctave.value + delta).coerceIn(2, maxOct)
        _startOctave.value = newOctave
    }

    fun setOctave(octave: Int) {
        val maxOct = (7 - _octaveCount.value).coerceAtLeast(2)
        _startOctave.value = octave.coerceIn(2, maxOct)
    }

    fun setOctaveCount(count: Int) {
        _octaveCount.value = count.coerceIn(1, 3)
    }

    fun setNoteLabelStyle(style: NoteLabelStyle) {
        _noteLabelStyle.value = style
    }

    // Metronome
    fun toggleMetronome() {
        if (_isMetronomeRunning.value) {
            stopMetronome()
        } else {
            startMetronome()
        }
    }

    fun setMetronomeBpm(bpm: Int) {
        _metronomeBpm.value = bpm.coerceIn(40, 240)
        if (_isMetronomeRunning.value) {
            startMetronome()
        }
    }

    private fun startMetronome() {
        metronomeJob?.cancel()
        _isMetronomeRunning.value = true
        metronomeJob = viewModelScope.launch {
            var beat = 0
            while (_isMetronomeRunning.value) {
                val intervalMs = (60_000L / _metronomeBpm.value.toLong())
                val isHigh = (beat % 4 == 0)
                _metronomeBeat.value = (beat % 4) + 1
                audioEngine.playMetronomeClick(isHigh)
                beat++
                delay(intervalMs)
            }
        }
    }

    fun stopMetronome() {
        _isMetronomeRunning.value = false
        _metronomeBeat.value = 0
        metronomeJob?.cancel()
        metronomeJob = null
    }

    // Recording
    fun toggleRecording() {
        if (_isRecording.value) {
            val rec = recordingManager.stopRecording()
            _isRecording.value = false
            loadSavedRecordings()
        } else {
            recordingManager.startRecording()
            _isRecording.value = true
        }
    }

    private fun loadSavedRecordings() {
        viewModelScope.launch {
            _savedRecordings.value = recordingManager.loadAllRecordings()
        }
    }

    fun deleteRecording(id: String) {
        recordingManager.deleteRecording(id)
        loadSavedRecordings()
    }

    // Song Playback
    fun playSong(title: String, notes: List<SongNoteEvent>) {
        stopSongPlayback()
        _activeSongTitle.value = title

        songPlaybackJob = viewModelScope.launch {
            val startTime = System.currentTimeMillis()
            var eventIndex = 0
            val activeSongNotes = mutableSetOf<Int>()

            while (eventIndex < notes.size) {
                val currentOffset = System.currentTimeMillis() - startTime
                val event = notes[eventIndex]

                if (currentOffset >= event.startOffsetMs) {
                    val midi = event.midiNumber
                    activeSongNotes.add(midi)
                    _guideKeys.value = activeSongNotes.toSet()
                    audioEngine.playNote(midi)

                    // Launch note release after its duration
                    launch {
                        delay(event.durationMs)
                        activeSongNotes.remove(midi)
                        _guideKeys.value = activeSongNotes.toSet()
                        audioEngine.stopNote(midi)
                    }

                    eventIndex++
                } else {
                    val waitTime = (event.startOffsetMs - currentOffset).coerceAtMost(20L)
                    delay(waitTime)
                }
            }

            // Wait for last notes to finish
            delay(1500L)
            _guideKeys.value = emptySet()
            _activeSongTitle.value = null
        }
    }

    fun stopSongPlayback() {
        songPlaybackJob?.cancel()
        songPlaybackJob = null
        _guideKeys.value = emptySet()
        _activeSongTitle.value = null
    }

    override fun onCleared() {
        super.onCleared()
        stopMetronome()
        stopSongPlayback()
        audioEngine.release()
    }
}
