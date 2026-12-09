package com.example.piano.model

import kotlin.math.pow

enum class NotePitch(
    val pitchName: String,
    val solfege: String,
    val isBlack: Boolean,
    val semitoneOffset: Int
) {
    C("C", "Do", false, 0),
    C_SHARP("C#", "Do#", true, 1),
    D("D", "Re", false, 2),
    D_SHARP("D#", "Re#", true, 3),
    E("E", "Mi", false, 4),
    F("F", "Fa", false, 5),
    F_SHARP("F#", "Fa#", true, 6),
    G("G", "Sol", false, 7),
    G_SHARP("G#", "Sol#", true, 8),
    A("A", "La", false, 9),
    A_SHARP("A#", "La#", true, 10),
    B("B", "Si", false, 11);

    companion object {
        fun fromSemitone(semitone: Int): NotePitch {
            val normalized = (semitone % 12 + 12) % 12
            return entries.first { it.semitoneOffset == normalized }
        }
    }
}

enum class NoteLabelStyle {
    ENGLISH,   // C4, D4, etc.
    SOLFEGE,   // Do4, Re4, etc.
    NONE
}

data class PianoNote(
    val pitch: NotePitch,
    val octave: Int,
    val midiNumber: Int = (octave + 1) * 12 + pitch.semitoneOffset
) {
    val isBlackKey: Boolean get() = pitch.isBlack

    val frequency: Double
        get() = 440.0 * 2.0.pow((midiNumber - 69) / 12.0)

    fun getDisplayName(style: NoteLabelStyle = NoteLabelStyle.ENGLISH): String {
        return when (style) {
            NoteLabelStyle.ENGLISH -> "${pitch.pitchName}$octave"
            NoteLabelStyle.SOLFEGE -> "${pitch.solfege}$octave"
            NoteLabelStyle.NONE -> ""
        }
    }

    companion object {
        fun fromMidi(midiNumber: Int): PianoNote {
            val octave = (midiNumber / 12) - 1
            val semitone = midiNumber % 12
            return PianoNote(
                pitch = NotePitch.fromSemitone(semitone),
                octave = octave,
                midiNumber = midiNumber
            )
        }

        /**
         * Generates chromatic notes between startMidi and endMidi inclusive.
         * Default range: C2 (MIDI 36) to C7 (MIDI 96) - 5 full octaves (61 notes).
         */
        fun generateRange(startMidi: Int = 36, endMidi: Int = 96): List<PianoNote> {
            return (startMidi..endMidi).map { fromMidi(it) }
        }
    }
}
