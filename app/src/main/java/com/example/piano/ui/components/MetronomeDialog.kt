package com.example.piano.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.piano.ui.theme.*

@Composable
fun MetronomeDialog(
    bpm: Int,
    isRunning: Boolean,
    currentBeat: Int,
    onBpmChanged: (Int) -> Unit,
    onToggleRunning: () -> Unit,
    onDismiss: () -> Unit
) {
    var tapTimes by remember { mutableStateOf(listOf<Long>()) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = PianoWoodMedium,
            border = androidx.compose.foundation.BorderStroke(1.dp, PianoGoldDark),
            modifier = Modifier.width(320.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "METRONOME",
                    color = PianoGold,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Beat visualization (4 beats)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (b in 1..4) {
                        val isCurrent = isRunning && currentBeat == b
                        val isAccent = b == 1
                        val color = when {
                            !isCurrent -> Color(0xFF444444)
                            isAccent -> Color(0xFFFF1744) // Beat 1 high accent
                            else -> Color(0xFFFFD600)
                        }
                        Box(
                            modifier = Modifier
                                .size(if (isCurrent) 18.dp else 14.dp)
                                .clip(CircleShape)
                                .background(color)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Large BPM Display
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    IconButton(
                        onClick = { onBpmChanged((bpm - 1).coerceAtLeast(40)) },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(PianoWoodLight)
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease BPM", tint = PianoGold)
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    ) {
                        Text(
                            text = bpm.toString(),
                            fontSize = 42.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PianoGoldLight
                        )
                        Text(
                            text = "BPM",
                            fontSize = 12.sp,
                            color = Color.LightGray
                        )
                    }

                    IconButton(
                        onClick = { onBpmChanged((bpm + 1).coerceAtMost(240)) },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(PianoWoodLight)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase BPM", tint = PianoGold)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // BPM Slider
                Slider(
                    value = bpm.toFloat(),
                    onValueChange = { onBpmChanged(it.toInt()) },
                    valueRange = 40f..240f,
                    colors = SliderDefaults.colors(
                        thumbColor = PianoGold,
                        activeTrackColor = PianoGold,
                        inactiveTrackColor = Color(0xFF555555)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Tap Tempo Button
                    OutlinedButton(
                        onClick = {
                            val now = System.currentTimeMillis()
                            val recentTaps = (tapTimes + now).takeLast(4)
                            if (recentTaps.size >= 2) {
                                val intervals = recentTaps.zipWithNext { a, b -> b - a }
                                val avgInterval = intervals.average()
                                if (avgInterval in 200.0..1500.0) {
                                    val calcBpm = (60_000.0 / avgInterval).toInt().coerceIn(40, 240)
                                    onBpmChanged(calcBpm)
                                }
                            }
                            tapTimes = recentTaps
                        },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = PianoGoldLight
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, PianoGoldDark),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("TAP TEMPO", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    // Start / Stop Button
                    Button(
                        onClick = onToggleRunning,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isRunning) Color(0xFFD32F2F) else PianoGold,
                            contentColor = if (isRunning) Color.White else PianoWoodDark
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (isRunning) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isRunning) "STOP" else "START", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
