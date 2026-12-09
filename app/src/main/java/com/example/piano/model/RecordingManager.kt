package com.example.piano.model

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

data class UserRecording(
    val id: String,
    val title: String,
    val dateFormatted: String,
    val durationMs: Long,
    val notes: List<SongNoteEvent>
)

class RecordingManager(private val context: Context) {

    private val recordingsDir = File(context.filesDir, "user_recordings").apply {
        if (!exists()) mkdirs()
    }

    private var isRecording = false
    private var recordingStartTime = 0L
    private val pendingNoteOn = mutableMapOf<Int, Long>() // midiNumber -> startOffsetMs
    private val recordedEvents = mutableListOf<SongNoteEvent>()

    fun startRecording() {
        recordedEvents.clear()
        pendingNoteOn.clear()
        recordingStartTime = System.currentTimeMillis()
        isRecording = true
    }

    fun onNotePressed(midiNumber: Int) {
        if (!isRecording) return
        val offset = System.currentTimeMillis() - recordingStartTime
        pendingNoteOn[midiNumber] = offset
    }

    fun onNoteReleased(midiNumber: Int) {
        if (!isRecording) return
        val startOffset = pendingNoteOn.remove(midiNumber) ?: return
        val currentOffset = System.currentTimeMillis() - recordingStartTime
        val duration = (currentOffset - startOffset).coerceAtLeast(100L)
        recordedEvents.add(SongNoteEvent(midiNumber, startOffset, duration))
    }

    fun stopRecording(customTitle: String? = null): UserRecording? {
        if (!isRecording) return null
        isRecording = false
        val totalDuration = System.currentTimeMillis() - recordingStartTime

        // Close any lingering notes
        for ((midi, startOffset) in pendingNoteOn) {
            val dur = (totalDuration - startOffset).coerceAtLeast(150L)
            recordedEvents.add(SongNoteEvent(midi, startOffset, dur))
        }
        pendingNoteOn.clear()

        if (recordedEvents.isEmpty()) return null

        val id = UUID.randomUUID().toString()
        val dateFormat = SimpleDateFormat("MMM d, yyyy HH:mm", Locale.getDefault())
        val dateFormatted = dateFormat.format(Date())
        val title = customTitle ?: "Recording ${SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())}"

        val recording = UserRecording(
            id = id,
            title = title,
            dateFormatted = dateFormatted,
            durationMs = totalDuration,
            notes = recordedEvents.sortedBy { it.startOffsetMs }
        )

        saveRecording(recording)
        return recording
    }

    fun saveRecording(recording: UserRecording) {
        val file = File(recordingsDir, "${recording.id}.json")
        val json = JSONObject().apply {
            put("id", recording.id)
            put("title", recording.title)
            put("dateFormatted", recording.dateFormatted)
            put("durationMs", recording.durationMs)
            val arr = JSONArray()
            for (note in recording.notes) {
                val nObj = JSONObject().apply {
                    put("midi", note.midiNumber)
                    put("start", note.startOffsetMs)
                    put("duration", note.durationMs)
                }
                arr.put(nObj)
            }
            put("notes", arr)
        }
        file.writeText(json.toString())
    }

    fun loadAllRecordings(): List<UserRecording> {
        val list = mutableListOf<UserRecording>()
        val files = recordingsDir.listFiles { _, name -> name.endsWith(".json") } ?: return emptyList()

        for (file in files) {
            try {
                val json = JSONObject(file.readText())
                val id = json.getString("id")
                val title = json.getString("title")
                val dateFormatted = json.getString("dateFormatted")
                val durationMs = json.getLong("durationMs")
                val arr = json.getJSONArray("notes")
                val notes = mutableListOf<SongNoteEvent>()
                for (i in 0 until arr.length()) {
                    val nObj = arr.getJSONObject(i)
                    notes.add(
                        SongNoteEvent(
                            midiNumber = nObj.getInt("midi"),
                            startOffsetMs = nObj.getLong("start"),
                            durationMs = nObj.getLong("duration")
                        )
                    )
                }
                list.add(UserRecording(id, title, dateFormatted, durationMs, notes))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return list.sortedByDescending { it.dateFormatted }
    }

    fun deleteRecording(id: String) {
        val file = File(recordingsDir, "$id.json")
        if (file.exists()) file.delete()
    }
}
