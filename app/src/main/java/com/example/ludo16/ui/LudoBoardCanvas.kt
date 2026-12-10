package com.example.ludo16.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ludo16.engine.*

@Composable
fun LudoBoardView(
    state: LudoGameState,
    onTokenClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(1f)
            .shadow(12.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFFFAF6EE))
            .border(3.dp, Color(0xFF2B241E), RoundedCornerShape(18.dp))
    ) {
        val cellSize = maxWidth / 15f
        val borderColor = Color(0xFF2B241E)

        // 1. Static 15x15 Tabletop Board Layer
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cell = size.width / 15f
            drawRect(LudoRed, Offset(0f, 0f), Size(cell * 6, cell * 6))
            drawRect(LudoGreen, Offset(cell * 9, 0f), Size(cell * 6, cell * 6))
            drawRect(LudoYellow, Offset(cell * 9, cell * 9), Size(cell * 6, cell * 6))
            drawRect(LudoBlue, Offset(0f, cell * 9), Size(cell * 6, cell * 6))

            listOf(Offset(cell, cell), Offset(cell * 10, cell), Offset(cell * 10, cell * 10), Offset(cell, cell * 10))
                .forEach {
                    drawRect(Color(0xFFFAF6EE), it, Size(cell * 4, cell * 4))
                    drawRect(borderColor, it, Size(cell * 4, cell * 4), style = Stroke(3f))
                }

            LudoBoardCoords.yardSlots.forEach { (color, slots) ->
                slots.forEach { pt ->
                    val center = Offset((pt.col + 0.5f) * cell, (pt.row + 0.5f) * cell)
                    drawCircle(color.toComposeColor().copy(alpha = 0.25f), radius = cell * 0.42f, center = center)
                    drawCircle(borderColor.copy(alpha = 0.45f), radius = cell * 0.42f, center = center, style = Stroke(2f))
                }
            }

            LudoBoardCoords.homeStretches.forEach { (color, pts) ->
                pts.forEach { p -> drawRect(color.toComposeColor(), Offset(p.col * cell, p.row * cell), Size(cell, cell)) }
            }
            PlayerColor.entries.forEach { c ->
                val startPt = LudoBoardCoords.outerTrack[c.startTrackOffset]
                drawRect(c.toComposeColor(), Offset(startPt.col * cell, startPt.row * cell), Size(cell, cell))
            }

            for (i in 0..15) {
                if (i in 6..9) {
                    drawLine(borderColor, Offset(i * cell, 0f), Offset(i * cell, size.height), 2.5f)
                    drawLine(borderColor, Offset(0f, i * cell), Offset(size.width, i * cell), 2.5f)
                }
            }
            for (i in 1..5) {
                drawLine(borderColor, Offset(i * cell, cell * 6), Offset(i * cell, cell * 9), 2.5f)
                drawLine(borderColor, Offset(cell * 6, i * cell), Offset(cell * 9, i * cell), 2.5f)
            }
            for (i in 10..14) {
                drawLine(borderColor, Offset(i * cell, cell * 6), Offset(i * cell, cell * 9), 2.5f)
                drawLine(borderColor, Offset(cell * 6, i * cell), Offset(cell * 9, i * cell), 2.5f)
            }

            val cLeft = cell * 6; val cTop = cell * 6; val cRight = cell * 9; val cBot = cell * 9; val mid = cell * 7.5f
            drawPath(Path().apply { moveTo(cLeft, cTop); lineTo(mid, mid); lineTo(cLeft, cBot); close() }, LudoRed)
            drawPath(Path().apply { moveTo(cLeft, cTop); lineTo(cRight, cTop); lineTo(mid, mid); close() }, LudoGreen)
            drawPath(Path().apply { moveTo(cRight, cTop); lineTo(cRight, cBot); lineTo(mid, mid); close() }, LudoYellow)
            drawPath(Path().apply { moveTo(cLeft, cBot); lineTo(cRight, cBot); lineTo(mid, mid); close() }, LudoBlue)
            drawRect(borderColor, Offset(cLeft, cTop), Size(cell * 3, cell * 3), style = Stroke(3f))
            drawLine(borderColor, Offset(cLeft, cTop), Offset(cRight, cBot), 2.5f)
            drawLine(borderColor, Offset(cRight, cTop), Offset(cLeft, cBot), 2.5f)
        }

        // 2. Safe Zone Star Markers
        LudoBoardCoords.safeTrackIndices.forEach { idx ->
            val pt = LudoBoardCoords.outerTrack[idx]
            Box(
                modifier = Modifier
                    .offset(x = cellSize * pt.col, y = cellSize * pt.row)
                    .size(cellSize),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Star, contentDescription = "Safe Zone", tint = Color(0x991E1B18), modifier = Modifier.size(cellSize * 0.72f))
            }
        }

        // 3. Spring-Animated Coins with Automatic Safe-Zone Stacking
        val activeColor = state.activePlayer.color
        val groupedByCell = state.tokens.groupBy { LudoBoardCoords.getGridPoint(it) }

        groupedByCell.forEach { (pt, cellTokens) ->
            val count = cellTokens.size
            cellTokens.forEachIndexed { stackIdx, token ->
                // Fan coins cleanly when 2+ share a square
                val (subCol, subRow, scaleFactor) = if (count == 1) {
                    Triple(0f, 0f, 1f)
                } else {
                    val shift = 0.22f
                    val dx = if (stackIdx % 2 == 0) -shift else shift
                    val dy = if (count > 2 && stackIdx >= 2) shift else if (count > 2) -shift else 0f
                    Triple(dx, dy, 0.74f)
                }

                val animCol by animateFloatAsState(
                    targetValue = pt.col + subCol,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
                    label = "tokCol_${token.color}_${token.id}"
                )
                val animRow by animateFloatAsState(
                    targetValue = pt.row + subRow,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
                    label = "tokRow_${token.color}_${token.id}"
                )
                val isSelectable = token.color == activeColor && token.id in state.validTokenIds

                Box(
                    modifier = Modifier
                        .offset(x = cellSize * animCol, y = cellSize * animRow)
                        .size(cellSize)
                        .padding(cellSize * (1f - 0.92f * scaleFactor) / 2f)
                        .shadow(if (isSelectable) 8.dp else 4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(token.color.toComposeColor())
                        .border(if (isSelectable) 3.dp else 2.dp, if (isSelectable) Color.White else borderColor, CircleShape)
                        .clickable(enabled = isSelectable) { onTokenClick(token.id) },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(cellSize * 0.42f * scaleFactor)
                            .clip(CircleShape)
                            .background(Color(0x55FFFFFF))
                            .border(1.dp, Color(0x88FFFFFF), CircleShape)
                    )
                }
            }
        }
    }
}
