package com.example.piano.model

data class SongNoteEvent(
    val midiNumber: Int,
    val startOffsetMs: Long,
    val durationMs: Long
)

data class DemoSong(
    val id: String,
    val title: String,
    val composer: String,
    val description: String,
    val bpm: Int,
    val notes: List<SongNoteEvent>
)

object DemoSongs {

    val furElise: DemoSong by lazy {
        val notes = mutableListOf<SongNoteEvent>()
        var t = 0L
        val eighth = 300L
        val quarter = 600L

        // Main theme: E5, D#5, E5, D#5, E5, B4, D5, C5, A4
        val melody = listOf(
            Pair(76, eighth), // E5
            Pair(75, eighth), // D#5
            Pair(76, eighth), // E5
            Pair(75, eighth), // D#5
            Pair(76, eighth), // E5
            Pair(71, eighth), // B4
            Pair(74, eighth), // D5
            Pair(72, eighth), // C5
            Pair(69, quarter), // A4
            // C3, E3, A3, B3
            Pair(48, eighth), // C3
            Pair(52, eighth), // E3
            Pair(57, eighth), // A3
            Pair(59, quarter), // B3
            // E3, G#3, B3, C4
            Pair(52, eighth), // E3
            Pair(56, eighth), // G#3
            Pair(59, eighth), // B3
            Pair(60, quarter), // C4
            // E3, E5, D#5, E5, D#5, E5, B4, D5, C5, A4
            Pair(52, eighth),
            Pair(76, eighth),
            Pair(75, eighth),
            Pair(76, eighth),
            Pair(75, eighth),
            Pair(76, eighth),
            Pair(71, eighth),
            Pair(74, eighth),
            Pair(72, eighth),
            Pair(69, quarter * 2)
        )

        for ((midi, dur) in melody) {
            notes.add(SongNoteEvent(midi, t, dur - 30))
            t += dur
        }

        DemoSong(
            id = "fur_elise",
            title = "Für Elise",
            composer = "L. v. Beethoven",
            description = "Iconic romantic bagatelle in A minor",
            bpm = 130,
            notes = notes
        )
    }

    val odeToJoy: DemoSong by lazy {
        val notes = mutableListOf<SongNoteEvent>()
        var t = 0L
        val quarter = 450L
        val half = 900L

        // E4, E4, F4, G4, G4, F4, E4, D4, C4, C4, D4, E4, E4, D4, D4
        val melody = listOf(
            Pair(64, quarter), Pair(64, quarter), Pair(65, quarter), Pair(67, quarter),
            Pair(67, quarter), Pair(65, quarter), Pair(64, quarter), Pair(62, quarter),
            Pair(60, quarter), Pair(60, quarter), Pair(62, quarter), Pair(64, quarter),
            Pair(64, quarter + quarter / 2), Pair(62, quarter / 2), Pair(62, half),
            // Repeat variation
            Pair(64, quarter), Pair(64, quarter), Pair(65, quarter), Pair(67, quarter),
            Pair(67, quarter), Pair(65, quarter), Pair(64, quarter), Pair(62, quarter),
            Pair(60, quarter), Pair(60, quarter), Pair(62, quarter), Pair(64, quarter),
            Pair(62, quarter + quarter / 2), Pair(60, quarter / 2), Pair(60, half)
        )

        for ((midi, dur) in melody) {
            notes.add(SongNoteEvent(midi, t, dur - 40))
            t += dur
        }

        DemoSong(
            id = "ode_to_joy",
            title = "Ode to Joy",
            composer = "L. v. Beethoven",
            description = "Symphony No. 9 celebratory anthem",
            bpm = 120,
            notes = notes
        )
    }

    val twinkleTwinkle: DemoSong by lazy {
        val notes = mutableListOf<SongNoteEvent>()
        var t = 0L
        val beat = 500L

        // C4 C4 G4 G4 A4 A4 G4 | F4 F4 E4 E4 D4 D4 C4
        val melody = listOf(
            Pair(60, beat), Pair(60, beat), Pair(67, beat), Pair(67, beat),
            Pair(69, beat), Pair(69, beat), Pair(67, beat * 2),
            Pair(65, beat), Pair(65, beat), Pair(64, beat), Pair(64, beat),
            Pair(62, beat), Pair(62, beat), Pair(60, beat * 2)
        )

        for ((midi, dur) in melody) {
            notes.add(SongNoteEvent(midi, t, dur - 50))
            t += dur
        }

        DemoSong(
            id = "twinkle_twinkle",
            title = "Twinkle Twinkle Little Star",
            composer = "Traditional / Mozart",
            description = "Classic beginner melody",
            bpm = 100,
            notes = notes
        )
    }

    val canonInD: DemoSong by lazy {
        val notes = mutableListOf<SongNoteEvent>()
        var t = 0L
        val beat = 400L

        // F#4, E4, D4, C#4, B3, A3, B3, C#4
        val melody = listOf(
            Pair(66, beat * 2), Pair(64, beat * 2), Pair(62, beat * 2), Pair(61, beat * 2),
            Pair(59, beat * 2), Pair(57, beat * 2), Pair(59, beat * 2), Pair(61, beat * 2),
            Pair(66, beat), Pair(67, beat), Pair(69, beat), Pair(66, beat),
            Pair(67, beat), Pair(69, beat), Pair(71, beat), Pair(73, beat),
            Pair(74, beat * 2), Pair(73, beat * 2), Pair(71, beat * 2), Pair(69, beat * 2)
        )

        for ((midi, dur) in melody) {
            notes.add(SongNoteEvent(midi, t, dur - 40))
            t += dur
        }

        DemoSong(
            id = "canon_in_d",
            title = "Canon in D",
            composer = "Johann Pachelbel",
            description = "Timeless Baroque progression",
            bpm = 85,
            notes = notes
        )
    }

    val all: List<DemoSong> = listOf(furElise, odeToJoy, twinkleTwinkle, canonInD)
}
