package com.example.piano

import com.example.piano.model.NoteLabelStyle
import com.example.piano.model.NotePitch
import com.example.piano.model.PianoNote
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.abs

class PianoNoteTest {

    @Test
    fun testMidiNumberCalculations() {
        val middleC = PianoNote.fromMidi(60)
        assertEquals(NotePitch.C, middleC.pitch)
        assertEquals(4, middleC.octave)
        assertEquals(60, middleC.midiNumber)
        assertFalse(middleC.isBlackKey)

        val concertA = PianoNote.fromMidi(69)
        assertEquals(NotePitch.A, concertA.pitch)
        assertEquals(4, concertA.octave)
        assertEquals(69, concertA.midiNumber)
        assertFalse(concertA.isBlackKey)

        val cSharp = PianoNote.fromMidi(61)
        assertEquals(NotePitch.C_SHARP, cSharp.pitch)
        assertEquals(4, cSharp.octave)
        assertTrue(cSharp.isBlackKey)
    }

    @Test
    fun testNoteFrequencies() {
        val a4 = PianoNote.fromMidi(69) // A4 = 440 Hz
        assertTrue("A4 should be 440Hz", abs(a4.frequency - 440.0) < 0.001)

        val a3 = PianoNote.fromMidi(57) // A3 = 220 Hz
        assertTrue("A3 should be 220Hz", abs(a3.frequency - 220.0) < 0.001)

        val c4 = PianoNote.fromMidi(60) // Middle C = ~261.63 Hz
        assertTrue("Middle C should be ~261.63Hz", abs(c4.frequency - 261.625) < 0.01)
    }

    @Test
    fun testGenerateRange() {
        val range = PianoNote.generateRange(36, 96) // C2 to C7
        assertEquals(61, range.size)
        assertEquals(36, range.first().midiNumber)
        assertEquals(96, range.last().midiNumber)
    }

    @Test
    fun testDisplayNameStyles() {
        val c4 = PianoNote(NotePitch.C, 4)
        assertEquals("C4", c4.getDisplayName(NoteLabelStyle.ENGLISH))
        assertEquals("Do4", c4.getDisplayName(NoteLabelStyle.SOLFEGE))
        assertEquals("", c4.getDisplayName(NoteLabelStyle.NONE))

        val fSharp = PianoNote(NotePitch.F_SHARP, 3)
        assertEquals("F#3", fSharp.getDisplayName(NoteLabelStyle.ENGLISH))
        assertEquals("Fa#3", fSharp.getDisplayName(NoteLabelStyle.SOLFEGE))
    }
}
