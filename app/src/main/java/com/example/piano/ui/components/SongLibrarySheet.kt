package com.example.piano.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.piano.model.DemoSong
import com.example.piano.model.DemoSongs
import com.example.piano.model.UserRecording
import com.example.piano.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongLibrarySheet(
    activeSongTitle: String?,
    savedRecordings: List<UserRecording>,
    onPlayDemoSong: (DemoSong) -> Unit,
    onPlayUserRecording: (UserRecording) -> Unit,
    onDeleteRecording: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0 = Demo Songs, 1 = My Recordings

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = PianoWoodDark,
        dragHandle = {
            BottomSheetDefaults.DragHandle(color = PianoGoldDark)
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Text(
                text = "SONG LIBRARY & RECORDINGS",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = PianoGold,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Tab Row
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = PianoWoodMedium,
                contentColor = PianoGold,
                indicator = {}
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text(
                            text = "Demo Songs (${DemoSongs.all.size})",
                            fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedTab == 0) PianoGoldLight else Color.Gray
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(
                            text = "My Recordings (${savedRecordings.size})",
                            fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedTab == 1) PianoGoldLight else Color.Gray
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (selectedTab == 0) {
                // Demo Songs List
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(DemoSongs.all) { song ->
                        val isCurrentPlaying = activeSongTitle == song.title

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isCurrentPlaying) PianoWoodLight else PianoWoodMedium,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isCurrentPlaying) PianoGold else Color(0xFF383838)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPlayDemoSong(song) }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = song.title,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCurrentPlaying) PianoGold else Color.White
                                    )
                                    Text(
                                        text = "${song.composer} • ${song.description}",
                                        fontSize = 12.sp,
                                        color = Color.LightGray
                                    )
                                    Text(
                                        text = "${song.bpm} BPM • ${song.notes.size} notes",
                                        fontSize = 11.sp,
                                        color = PianoGoldDark
                                    )
                                }

                                IconButton(
                                    onClick = { onPlayDemoSong(song) },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isCurrentPlaying) PianoGold else PianoWoodLight)
                                ) {
                                    Icon(
                                        imageVector = if (isCurrentPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = "Play",
                                        tint = if (isCurrentPlaying) PianoWoodDark else PianoGoldLight
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // User Recordings List
                if (savedRecordings.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No recordings yet.\nTap 'REC' on the top bar to record your playing!",
                            color = Color.Gray,
                            fontSize = 13.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(savedRecordings) { rec ->
                            val isCurrentPlaying = activeSongTitle == rec.title

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isCurrentPlaying) PianoWoodLight else PianoWoodMedium,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isCurrentPlaying) PianoGold else Color(0xFF383838)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onPlayUserRecording(rec) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = rec.title,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isCurrentPlaying) PianoGold else Color.White
                                        )
                                        Text(
                                            text = "${rec.dateFormatted} • ${(rec.durationMs / 1000)}s • ${rec.notes.size} notes",
                                            fontSize = 12.sp,
                                            color = Color.LightGray
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { onPlayUserRecording(rec) },
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(PianoWoodLight)
                                        ) {
                                            Icon(
                                                imageVector = if (isCurrentPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                contentDescription = "Play",
                                                tint = PianoGold
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(6.dp))

                                        IconButton(
                                            onClick = { onDeleteRecording(rec.id) },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DeleteOutline,
                                                contentDescription = "Delete",
                                                tint = Color(0xFFEF5350),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
