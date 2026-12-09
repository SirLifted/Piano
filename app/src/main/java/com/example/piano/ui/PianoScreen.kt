package com.example.piano.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.res.painterResource
import com.example.piano.R
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.piano.model.NoteLabelStyle
import com.example.piano.ui.components.MetronomeDialog
import com.example.piano.ui.components.PianoKeyboard
import com.example.piano.ui.components.PianoTopBar
import com.example.piano.ui.components.SongLibrarySheet
import com.example.piano.ui.theme.*

@Composable
fun PianoScreen(
    viewModel: PianoViewModel,
    modifier: Modifier = Modifier
) {
    val activePressedKeys by viewModel.activePressedKeys.collectAsStateWithLifecycle()
    val guideKeys by viewModel.guideKeys.collectAsStateWithLifecycle()
    val currentInstrument by viewModel.currentInstrument.collectAsStateWithLifecycle()
    val isSustainActive by viewModel.isSustainEnabled.collectAsStateWithLifecycle()
    val startOctave by viewModel.startOctave.collectAsStateWithLifecycle()
    val octaveCount by viewModel.octaveCount.collectAsStateWithLifecycle()
    val labelStyle by viewModel.noteLabelStyle.collectAsStateWithLifecycle()
    val isRecording by viewModel.isRecording.collectAsStateWithLifecycle()
    val savedRecordings by viewModel.savedRecordings.collectAsStateWithLifecycle()
    val metronomeBpm by viewModel.metronomeBpm.collectAsStateWithLifecycle()
    val isMetronomeActive by viewModel.isMetronomeRunning.collectAsStateWithLifecycle()
    val metronomeBeat by viewModel.metronomeBeat.collectAsStateWithLifecycle()
    val activeSongTitle by viewModel.activeSongTitle.collectAsStateWithLifecycle()

    val isAudioLoading by viewModel.audioEngine.isLoading.collectAsStateWithLifecycle()
    val audioLoadingProgress by viewModel.audioEngine.loadingProgress.collectAsStateWithLifecycle()

    var showMetronomeDialog by remember { mutableStateOf(false) }
    var showSongLibrarySheet by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Controls Bar
            PianoTopBar(
                currentInstrument = currentInstrument,
                isSustainActive = isSustainActive,
                isRecording = isRecording,
                isMetronomeActive = isMetronomeActive,
                metronomeBeat = metronomeBeat,
                activeSongTitle = activeSongTitle,
                startOctave = startOctave,
                octaveCount = octaveCount,
                labelStyle = labelStyle,
                onInstrumentSelected = { viewModel.setInstrument(it) },
                onToggleSustain = { viewModel.toggleSustain() },
                onToggleRecording = { viewModel.toggleRecording() },
                onToggleMetronome = { viewModel.toggleMetronome() },
                onOpenMetronomeDialog = { showMetronomeDialog = true },
                onOctaveChanged = { viewModel.setOctave(it) },
                onToggleLabelStyle = {
                    val nextStyle = when (labelStyle) {
                        NoteLabelStyle.ENGLISH -> NoteLabelStyle.SOLFEGE
                        NoteLabelStyle.SOLFEGE -> NoteLabelStyle.NONE
                        NoteLabelStyle.NONE -> NoteLabelStyle.ENGLISH
                    }
                    viewModel.setNoteLabelStyle(nextStyle)
                },
                onToggleOctaveCount = {
                    val nextCount = when (octaveCount) {
                        3 -> 2
                        2 -> 1
                        else -> 3
                    }
                    viewModel.setOctaveCount(nextCount)
                },
                onOpenSongLibrary = { showSongLibrarySheet = true },
                onStopSong = { viewModel.stopSongPlayback() }
            )

            // Piano Keyboard
            PianoKeyboard(
                startOctave = startOctave,
                octaveCount = octaveCount,
                activeKeys = activePressedKeys,
                guideKeys = guideKeys,
                labelStyle = labelStyle,
                onKeyDown = { viewModel.onKeyDown(it) },
                onKeyUp = { viewModel.onKeyUp(it) },
                modifier = Modifier.weight(1f)
            )
        }

        // Loading Overlay while synthesizing audio samples
        AnimatedVisibility(
            visible = isAudioLoading,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PianoWoodDark.copy(alpha = 0.95f),
                border = androidx.compose.foundation.BorderStroke(1.dp, PianoGold),
                modifier = Modifier.padding(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.app_logo),
                        contentDescription = "Piano App Logo",
                        modifier = Modifier
                            .size(68.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    CircularProgressIndicator(
                        progress = { audioLoadingProgress },
                        color = PianoGold,
                        trackColor = Color(0xFF444444),
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Tuning ${currentInstrument.displayName}...",
                        color = PianoGoldLight,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${(audioLoadingProgress * 100).toInt()}%",
                        color = Color.LightGray,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Metronome Dialog
        if (showMetronomeDialog) {
            MetronomeDialog(
                bpm = metronomeBpm,
                isRunning = isMetronomeActive,
                currentBeat = metronomeBeat,
                onBpmChanged = { viewModel.setMetronomeBpm(it) },
                onToggleRunning = { viewModel.toggleMetronome() },
                onDismiss = { showMetronomeDialog = false }
            )
        }

        // Song Library & Recordings Sheet
        if (showSongLibrarySheet) {
            SongLibrarySheet(
                activeSongTitle = activeSongTitle,
                savedRecordings = savedRecordings,
                onPlayDemoSong = { song ->
                    if (activeSongTitle == song.title) {
                        viewModel.stopSongPlayback()
                    } else {
                        viewModel.playSong(song.title, song.notes)
                    }
                },
                onPlayUserRecording = { rec ->
                    if (activeSongTitle == rec.title) {
                        viewModel.stopSongPlayback()
                    } else {
                        viewModel.playSong(rec.title, rec.notes)
                    }
                },
                onDeleteRecording = { id ->
                    viewModel.deleteRecording(id)
                },
                onDismiss = { showSongLibrarySheet = false }
            )
        }
    }
}
