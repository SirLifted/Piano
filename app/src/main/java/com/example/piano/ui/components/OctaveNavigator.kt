package com.example.piano.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.piano.ui.theme.*

@Composable
fun OctaveNavigator(
    currentOctave: Int,
    octaveCount: Int,
    onOctaveSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val maxOctave = (7 - octaveCount).coerceAtLeast(2)

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(PianoWoodMedium)
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Octave down button
        IconButton(
            onClick = { onOctaveSelected((currentOctave - 1).coerceIn(2, maxOctave)) },
            modifier = Modifier.size(32.dp),
            enabled = currentOctave > 2
        ) {
            Icon(
                imageVector = Icons.Default.ChevronLeft,
                contentDescription = "Octave Down",
                tint = if (currentOctave > 2) PianoGold else Color.Gray,
                modifier = Modifier.size(20.dp)
            )
        }

        // Current Octave Label
        Text(
            text = "C$currentOctave - C${currentOctave + octaveCount}",
            color = PianoGoldLight,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp)
        )

        // Mini Keyboard Overview
        Box(
            modifier = Modifier
                .width(130.dp)
                .height(24.dp)
                .clip(RoundedCornerShape(4.dp))
                .border(1.dp, Color(0xFF444444), RoundedCornerShape(4.dp))
                .background(Color(0xFF222222))
                .pointerInput(maxOctave) {
                    detectTapGestures { offset ->
                        val fraction = (offset.x / size.width).coerceIn(0f, 1f)
                        val targetOctave = (2 + (fraction * (maxOctave - 1)).toInt()).coerceIn(2, maxOctave)
                        onOctaveSelected(targetOctave)
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val numOctaves = 5 // C2 to C6
                val octWidth = size.width / numOctaves

                // Draw mini keys
                for (o in 0 until numOctaves) {
                    val octLeft = o * octWidth
                    // White key background
                    drawRect(
                        color = Color(0xFFE0E0E0),
                        topLeft = Offset(octLeft, 0f),
                        size = Size(octWidth - 1f, size.height)
                    )
                    // Mini black key blocks
                    val bPattern = listOf(0.14f, 0.28f, 0.57f, 0.71f, 0.85f)
                    for (p in bPattern) {
                        drawRect(
                            color = Color(0xFF1E1E1E),
                            topLeft = Offset(octLeft + p * octWidth - 1.5f, 0f),
                            size = Size(3f, size.height * 0.58f)
                        )
                    }
                }

                // Draw Active Window Highlight
                val activeOctaveOffset = (currentOctave - 2).coerceIn(0, 4)
                val windowLeft = activeOctaveOffset * octWidth
                val windowWidth = octWidth * octaveCount

                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0x66FFD54F), Color(0x99FFB300))
                    ),
                    topLeft = Offset(windowLeft, 0f),
                    size = Size(windowWidth, size.height),
                    cornerRadius = CornerRadius(4f, 4f)
                )

                drawRoundRect(
                    color = PianoGold,
                    topLeft = Offset(windowLeft, 0f),
                    size = Size(windowWidth, size.height),
                    cornerRadius = CornerRadius(4f, 4f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
                )
            }
        }

        // Octave up button
        IconButton(
            onClick = { onOctaveSelected((currentOctave + 1).coerceIn(2, maxOctave)) },
            modifier = Modifier.size(32.dp),
            enabled = currentOctave < maxOctave
        ) {
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Octave Up",
                tint = if (currentOctave < maxOctave) PianoGold else Color.Gray,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
