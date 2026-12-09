package com.example.piano

import com.example.piano.model.DemoSongs
import org.junit.Assert.*
import org.junit.Test

class DemoSongsTest {

    @Test
    fun testDemoSongsLoaded() {
        val songs = DemoSongs.all
        assertTrue("Should have demo songs", songs.size >= 4)

        for (song in songs) {
            assertTrue("Song title should not be blank", song.title.isNotBlank())
            assertTrue("Song should have notes", song.notes.isNotEmpty())
            assertTrue("Song BPM should be positive", song.bpm > 0)

            // Verify notes are sorted chronologically
            for (i in 0 until song.notes.size - 1) {
                assertTrue(
                    "Notes in ${song.title} should be chronologically ordered",
                    song.notes[i].startOffsetMs <= song.notes[i + 1].startOffsetMs
                )
            }
        }
    }
}
