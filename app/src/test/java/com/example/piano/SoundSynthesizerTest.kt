package com.example.piano

import com.example.piano.audio.Instrument
import com.example.piano.audio.SoundSynthesizer
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.RandomAccessFile

class SoundSynthesizerTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun testSynthesizeGrandPianoWav() {
        val testFile = tempFolder.newFile("test_piano.wav")
        SoundSynthesizer.synthesizeNoteWav(
            frequency = 440.0,
            instrument = Instrument.GRAND_PIANO,
            durationSeconds = 0.5,
            destinationFile = testFile
        )

        assertTrue(testFile.exists())
        assertTrue("WAV file should have non-trivial size", testFile.length() > 1000)

        // Verify RIFF and WAVE headers
        RandomAccessFile(testFile, "r").use { raf ->
            val riffHeader = ByteArray(4)
            raf.readFully(riffHeader)
            assertEquals("RIFF", String(riffHeader))

            raf.seek(8)
            val waveHeader = ByteArray(4)
            raf.readFully(waveHeader)
            assertEquals("WAVE", String(waveHeader))

            raf.seek(12)
            val fmtHeader = ByteArray(4)
            raf.readFully(fmtHeader)
            assertEquals("fmt ", String(fmtHeader))
        }
    }

    @Test
    fun testAllEightInstrumentsSynthesizeValidWav() {
        assertEquals(8, Instrument.entries.size)

        for (inst in Instrument.entries) {
            val testFile = tempFolder.newFile("test_${inst.name}.wav")
            SoundSynthesizer.synthesizeNoteWav(
                frequency = 440.0,
                instrument = inst,
                durationSeconds = 0.25,
                destinationFile = testFile
            )

            assertTrue("WAV file for ${inst.displayName} should exist", testFile.exists())
            assertTrue("WAV file for ${inst.displayName} should have audio data", testFile.length() > 800)

            RandomAccessFile(testFile, "r").use { raf ->
                val riffHeader = ByteArray(4)
                raf.readFully(riffHeader)
                assertEquals("RIFF", String(riffHeader))

                raf.seek(8)
                val waveHeader = ByteArray(4)
                raf.readFully(waveHeader)
                assertEquals("WAVE", String(waveHeader))
            }
        }
    }

    @Test
    fun testSynthesizeMetronomeClick() {
        val testFile = tempFolder.newFile("test_click.wav")
        SoundSynthesizer.synthesizeMetronomeClick(isHigh = true, destinationFile = testFile)

        assertTrue(testFile.exists())
        assertTrue(testFile.length() > 500)
    }
}
