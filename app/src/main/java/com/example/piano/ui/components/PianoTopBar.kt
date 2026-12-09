package com.example.piano.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.res.painterResource
import com.example.piano.R
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.piano.audio.Instrument
import com.example.piano.model.NoteLabelStyle
import com.example.piano.ui.theme.*

@Composable
fun PianoTopBar(
    currentInstrument: Instrument,
    isSustainActive: Boolean,
    isRecording: Boolean,
    isMetronomeActive: Boolean,
    metronomeBeat: Int,
    activeSongTitle: String?,
    startOctave: Int,
    octaveCount: Int,
    labelStyle: NoteLabelStyle,
    onInstrumentSelected: (Instrument) -> Unit,
    onToggleSustain: () -> Unit,
    onToggleRecording: () -> Unit,
    onToggleMetronome: () -> Unit,
    onOpenMetronomeDialog: () -> Unit,
    onOctaveChanged: (Int) -> Unit,
    onToggleLabelStyle: () -> Unit,
    onToggleOctaveCount: () -> Unit,
    onOpenSongLibrary: () -> Unit,
    onStopSong: () -> Unit,
    modifier: Modifier = Modifier
) {
    var instrumentMenuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(PianoWoodDark, PianoWoodMedium)
                )
            )
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        // Active Song Playing Banner (if any)
        AnimatedVisibility(visible = activeSongTitle != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF2E7D32))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Playing: $activeSongTitle",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(
                    onClick = onStopSong,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Stop",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left Group: Brand Logo & Title & Instrument Selector
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.app_logo),
                    contentDescription = "Piano App Logo",
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(6.dp))
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "GRAND PIANO",
                    color = PianoGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.padding(end = 8.dp)
                )

                // Instrument Picker Dropdown
                Box {
                    Surface(
                        onClick = { instrumentMenuExpanded = true },
                        shape = RoundedCornerShape(6.dp),
                        color = PianoWoodLight,
                        border = androidx.compose.foundation.BorderStroke(1.dp, PianoGoldDark),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Piano,
                                contentDescription = null,
                                tint = PianoGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = currentInstrument.displayName,
                                color = PianoGoldLight,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = null,
                                tint = PianoGold,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = instrumentMenuExpanded,
                        onDismissRequest = { instrumentMenuExpanded = false },
                        modifier = Modifier.background(PianoWoodMedium)
                    ) {
                        Instrument.entries.forEach { inst ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = inst.displayName,
                                        color = if (inst == currentInstrument) PianoGold else Color.White,
                                        fontWeight = if (inst == currentInstrument) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    onInstrumentSelected(inst)
                                    instrumentMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Center Group: Octave Navigator
            OctaveNavigator(
                currentOctave = startOctave,
                octaveCount = octaveCount,
                onOctaveSelected = onOctaveChanged
            )

            // Right Group: Sustain, Metronome, Record, Songs & Settings
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Sustain Pedal Button with Indicator Lamp
                val sustainBg by animateColorAsState(
                    targetValue = if (isSustainActive) Color(0xFFE5A93C) else PianoWoodLight,
                    label = "sustainBg"
                )
                Surface(
                    onClick = onToggleSustain,
                    shape = RoundedCornerShape(6.dp),
                    color = sustainBg,
                    border = androidx.compose.foundation.BorderStroke(1.dp, PianoGoldDark),
                    modifier = Modifier.height(32.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isSustainActive) Color(0xFF00E676) else Color(0xFF757575))
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "SUSTAIN",
                            color = if (isSustainActive) PianoWoodDark else PianoGoldLight,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Metronome Button
                Surface(
                    onClick = onOpenMetronomeDialog,
                    shape = RoundedCornerShape(6.dp),
                    color = PianoWoodLight,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isMetronomeActive) PianoGold else Color(0xFF444444)
                    ),
                    modifier = Modifier.height(32.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    ) {
                        // Flashing beat indicator
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        !isMetronomeActive -> Color(0xFF555555)
                                        metronomeBeat == 1 -> Color(0xFFFF1744) // Beat 1 high accent
                                        else -> Color(0xFFFFD600)
                                    }
                                )
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Metronome",
                            tint = if (isMetronomeActive) PianoGold else Color.LightGray,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Record Button
                Surface(
                    onClick = onToggleRecording,
                    shape = RoundedCornerShape(6.dp),
                    color = if (isRecording) Color(0xFFD32F2F) else PianoWoodLight,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isRecording) Color.Red else Color(0xFF555555)
                    ),
                    modifier = Modifier.height(32.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isRecording) Color.White else Color(0xFFE53935))
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isRecording) "REC" else "REC",
                            color = if (isRecording) Color.White else Color.LightGray,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Song Library & Practice
                IconButton(
                    onClick = onOpenSongLibrary,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(PianoWoodLight)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                        contentDescription = "Songs & Recordings",
                        tint = PianoGold,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Label Style Toggle Button (C4 -> Do4 -> None)
                Surface(
                    onClick = onToggleLabelStyle,
                    shape = RoundedCornerShape(6.dp),
                    color = PianoWoodLight,
                    modifier = Modifier.height(32.dp)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when (labelStyle) {
                                NoteLabelStyle.ENGLISH -> "C-D"
                                NoteLabelStyle.SOLFEGE -> "Do"
                                NoteLabelStyle.NONE -> "–"
                            },
                            color = PianoGoldLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Octave Count Toggle (1.5 / 2 / 2.5 keys visible)
                Surface(
                    onClick = onToggleOctaveCount,
                    shape = RoundedCornerShape(6.dp),
                    color = PianoWoodLight,
                    modifier = Modifier.height(32.dp)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${octaveCount} Oct",
                            color = PianoGoldLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
