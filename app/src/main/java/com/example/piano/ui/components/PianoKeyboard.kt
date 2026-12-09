package com.example.piano.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.piano.model.NoteLabelStyle
import com.example.piano.model.NotePitch
import com.example.piano.model.PianoNote
import com.example.piano.ui.theme.*

private data class KeyGeometry(
    val note: PianoNote,
    val bounds: Rect,
    val isBlack: Boolean
)

@OptIn(ExperimentalTextApi::class)
@Composable
fun PianoKeyboard(
    startOctave: Int,
    octaveCount: Int,
    activeKeys: Set<Int>,
    guideKeys: Set<Int>,
    labelStyle: NoteLabelStyle,
    onKeyDown: (Int) -> Unit,
    onKeyUp: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // Generate all notes in the visible range
    // Each octave has 7 white keys + 5 black keys
    // We add an extra top C note at the end for musical completeness
    val whiteNotes = remember(startOctave, octaveCount) {
        val list = mutableListOf<PianoNote>()
        for (oct in startOctave until (startOctave + octaveCount)) {
            val pitches = listOf(
                NotePitch.C, NotePitch.D, NotePitch.E,
                NotePitch.F, NotePitch.G, NotePitch.A, NotePitch.B
            )
            for (p in pitches) {
                list.add(PianoNote(p, oct))
            }
        }
        // Append final C note of the next octave
        list.add(PianoNote(NotePitch.C, startOctave + octaveCount))
        list
    }

    val blackNotes = remember(startOctave, octaveCount) {
        val list = mutableListOf<PianoNote>()
        for (oct in startOctave until (startOctave + octaveCount)) {
            val pitches = listOf(
                NotePitch.C_SHARP, NotePitch.D_SHARP,
                NotePitch.F_SHARP, NotePitch.G_SHARP, NotePitch.A_SHARP
            )
            for (p in pitches) {
                list.add(PianoNote(p, oct))
            }
        }
        list
    }

    val textMeasurer = rememberTextMeasurer()
    var currentHitKeys by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var keyGeometries by remember { mutableStateOf<List<KeyGeometry>>(emptyList()) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
    ) {
        // Red Felt Damper Strip above keys
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(PianoFeltRedDark, PianoFeltRed, PianoFeltRedDark)
                    )
                )
        )

        // Piano Keybed Canvas with multi-touch hit detection
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .pointerInput(keyGeometries) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        val activePointers = mutableMapOf<Long, Offset>()
                        activePointers[down.id.value] = down.position

                        fun updateHits() {
                            val newHits = mutableSetOf<Int>()
                            for (pos in activePointers.values) {
                                // Black keys have precedence (top 60% of keyboard)
                                val blackHit = keyGeometries
                                    .filter { it.isBlack }
                                    .firstOrNull { it.bounds.contains(pos) }

                                if (blackHit != null) {
                                    newHits.add(blackHit.note.midiNumber)
                                } else {
                                    val whiteHit = keyGeometries
                                        .filter { !it.isBlack }
                                        .firstOrNull { it.bounds.contains(pos) }
                                    if (whiteHit != null) {
                                        newHits.add(whiteHit.note.midiNumber)
                                    }
                                }
                            }

                            // Calculate newly pressed and released keys
                            val pressed = newHits - currentHitKeys
                            val released = currentHitKeys - newHits

                            pressed.forEach { onKeyDown(it) }
                            released.forEach { onKeyUp(it) }

                            currentHitKeys = newHits
                        }

                        updateHits()

                        while (true) {
                            val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                            activePointers.clear()
                            for (change in event.changes) {
                                if (change.pressed) {
                                    activePointers[change.id.value] = change.position
                                }
                            }

                            updateHits()

                            if (activePointers.isEmpty()) {
                                break
                            }
                        }
                    }
                }
        ) {
            val totalWhiteKeys = whiteNotes.size
            if (totalWhiteKeys == 0) return@Canvas

            val wKeyWidth = size.width / totalWhiteKeys
            val bKeyWidth = wKeyWidth * 0.62f
            val bKeyHeight = size.height * 0.60f
            val cornerRadius = CornerRadius(10f, 10f)

            val computedGeometries = mutableListOf<KeyGeometry>()

            // 1. Draw and register White Keys
            whiteNotes.forEachIndexed { index, note ->
                val left = index * wKeyWidth
                val right = left + wKeyWidth
                val rect = Rect(left, 0f, right, size.height)
                computedGeometries.add(KeyGeometry(note, rect, false))

                val isPressed = activeKeys.contains(note.midiNumber)
                val isGuided = guideKeys.contains(note.midiNumber)

                // White key fill color / gradient
                val fillBrush = when {
                    isGuided -> Brush.verticalGradient(
                        listOf(Color(0xFF80D8FF), GuideNoteActive)
                    )
                    isPressed -> Brush.verticalGradient(
                        listOf(Color(0xFFE8E5DF), WhiteKeyPressed)
                    )
                    else -> Brush.verticalGradient(
                        listOf(Color(0xFFFFFFFF), WhiteKeyIdle, Color(0xFFECEBE6))
                    )
                }

                // Key body with rounded bottom corners
                val keyPath = Path().apply {
                    addRoundRect(
                        RoundRect(
                            rect = rect.deflate(0.5f),
                            bottomLeft = cornerRadius,
                            bottomRight = cornerRadius
                        )
                    )
                }
                drawPath(keyPath, fillBrush)

                // Key border divider
                drawRect(
                    color = WhiteKeyBorder,
                    topLeft = Offset(left, 0f),
                    size = Size(1f, size.height)
                )

                // Bottom bevel shadow
                drawLine(
                    color = if (isPressed) Color(0xFF9E9E9E) else Color(0xFFBDBDBD),
                    start = Offset(left + 2f, size.height - 2f),
                    end = Offset(right - 2f, size.height - 2f),
                    strokeWidth = 3f
                )

                // Note label
                if (labelStyle != NoteLabelStyle.NONE) {
                    val label = note.getDisplayName(labelStyle)
                    val textLayout = textMeasurer.measure(
                        text = AnnotatedString(label),
                        style = TextStyle(
                            fontSize = 11.sp,
                            fontWeight = if (isPressed) FontWeight.Bold else FontWeight.Medium,
                            color = if (isGuided) Color.Black else if (isPressed) PianoGoldDark else Color(0xFF555555)
                        )
                    )
                    val textX = left + (wKeyWidth - textLayout.size.width) / 2f
                    val textY = size.height - textLayout.size.height - 12f
                    drawText(textLayout, topLeft = Offset(textX, textY))
                }
            }

            // 2. Draw and register Black Keys
            // Map each black key to its relative position in the white key sequence
            // Pattern in octave: C# after C(0), D# after D(1), F# after F(3), G# after G(4), A# after A(5)
            val blackKeyRelativeOffsets = listOf(
                NotePitch.C_SHARP to 1,
                NotePitch.D_SHARP to 2,
                NotePitch.F_SHARP to 4,
                NotePitch.G_SHARP to 5,
                NotePitch.A_SHARP to 6
            )

            for (oct in startOctave until (startOctave + octaveCount)) {
                val octaveWhiteBaseIndex = (oct - startOctave) * 7
                for ((pitch, whiteIndexOffset) in blackKeyRelativeOffsets) {
                    val whiteIndex = octaveWhiteBaseIndex + whiteIndexOffset
                    val centerBoundaryX = whiteIndex * wKeyWidth
                    val bLeft = centerBoundaryX - (bKeyWidth / 2f)
                    val bRight = bLeft + bKeyWidth
                    val bRect = Rect(bLeft, 0f, bRight, bKeyHeight)

                    val bNote = PianoNote(pitch, oct)
                    computedGeometries.add(KeyGeometry(bNote, bRect, true))

                    val isPressed = activeKeys.contains(bNote.midiNumber)
                    val isGuided = guideKeys.contains(bNote.midiNumber)

                    // Black key 3D drop shadow
                    drawRoundRect(
                        color = Color(0x66000000),
                        topLeft = Offset(bLeft + 2f, 0f),
                        size = Size(bKeyWidth, bKeyHeight + 3f),
                        cornerRadius = cornerRadius
                    )

                    // Black key fill gradient
                    val bBrush = when {
                        isGuided -> Brush.verticalGradient(
                            listOf(GuideNoteNext, Color(0xFFFFAB00))
                        )
                        isPressed -> Brush.verticalGradient(
                            listOf(Color(0xFF424242), BlackKeyPressed)
                        )
                        else -> Brush.verticalGradient(
                            listOf(BlackKeyTop, BlackKeyIdle, Color(0xFF111111))
                        )
                    }

                    drawRoundRect(
                        brush = bBrush,
                        topLeft = Offset(bLeft, 0f),
                        size = Size(bKeyWidth, bKeyHeight),
                        cornerRadius = cornerRadius
                    )

                    // Top highlight bevel on black key
                    drawLine(
                        color = if (isPressed) Color(0xFF616161) else Color(0xFF484848),
                        start = Offset(bLeft + 3f, 4f),
                        end = Offset(bRight - 3f, 4f),
                        strokeWidth = 2f
                    )

                    // Black key label if enabled
                    if (labelStyle != NoteLabelStyle.NONE) {
                        val label = bNote.getDisplayName(labelStyle)
                        val textLayout = textMeasurer.measure(
                            text = AnnotatedString(label),
                            style = TextStyle(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Normal,
                                color = if (isGuided) Color.Black else if (isPressed) PianoGoldLight else Color(0xFFB0B0B0)
                            )
                        )
                        val textX = bLeft + (bKeyWidth - textLayout.size.width) / 2f
                        val textY = bKeyHeight - textLayout.size.height - 8f
                        drawText(textLayout, topLeft = Offset(textX, textY))
                    }
                }
            }

            keyGeometries = computedGeometries
        }
    }
}
