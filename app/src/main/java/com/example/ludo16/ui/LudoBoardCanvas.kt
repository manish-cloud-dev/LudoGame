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
            .border(3.dp, Color(0xFF4A3F35), RoundedCornerShape(18.dp))
    ) {
        val cellSize = maxWidth / 15f

        // 1. Static 15x15 Tabletop Board Layer
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cell = size.width / 15f
            // Draw 4 Corner Yards
            drawRect(LudoRed, Offset(0f, 0f), Size(cell * 6, cell * 6))
            drawRect(LudoGreen, Offset(cell * 9, 0f), Size(cell * 6, cell * 6))
            drawRect(LudoYellow, Offset(cell * 9, cell * 9), Size(cell * 6, cell * 6))
            drawRect(LudoBlue, Offset(0f, cell * 9), Size(cell * 6, cell * 6))

            // Inner white yard cards
            listOf(Offset(cell, cell), Offset(cell * 10, cell), Offset(cell * 10, cell * 10), Offset(cell, cell * 10))
                .forEach { drawRect(Color(0xFFFAF6EE), it, Size(cell * 4, cell * 4)) }

            // Home Stretches & Start Squares
            LudoBoardCoords.homeStretches.forEach { (color, pts) ->
                pts.forEach { p -> drawRect(color.toComposeColor(), Offset(p.col * cell, p.row * cell), Size(cell, cell)) }
            }
            PlayerColor.entries.forEach { c ->
                val startPt = LudoBoardCoords.outerTrack[c.startTrackOffset]
                drawRect(c.toComposeColor(), Offset(startPt.col * cell, startPt.row * cell), Size(cell, cell))
            }

            // Center 4-Triangle Crown
            val cLeft = cell * 6; val cTop = cell * 6; val cRight = cell * 9; val cBot = cell * 9; val mid = cell * 7.5f
            drawPath(Path().apply { moveTo(cLeft, cTop); lineTo(mid, mid); lineTo(cLeft, cBot); close() }, LudoRed)
            drawPath(Path().apply { moveTo(cLeft, cTop); lineTo(cRight, cTop); lineTo(mid, mid); close() }, LudoGreen)
            drawPath(Path().apply { moveTo(cRight, cTop); lineTo(cRight, cBot); lineTo(mid, mid); close() }, LudoYellow)
            drawPath(Path().apply { moveTo(cLeft, cBot); lineTo(cRight, cBot); lineTo(mid, mid); close() }, LudoBlue)

            // Crisp Grid Lines
            for (i in 0..15) {
                if (i in 6..9) {
                    drawLine(Color(0x33000000), Offset(i * cell, 0f), Offset(i * cell, size.height), 1.5f)
                    drawLine(Color(0x33000000), Offset(0f, i * cell), Offset(size.width, i * cell), 1.5f)
                }
            }
            drawRect(Color(0xFF4A3F35), Offset(cLeft, cTop), Size(cell * 3, cell * 3), style = Stroke(2.5f))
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
                Icon(Icons.Rounded.Star, contentDescription = "Safe Zone", tint = Color(0x66261E18), modifier = Modifier.size(cellSize * 0.65f))
            }
        }

        // 3. Spring-Animated Tokens
        val activeColor = state.activePlayer.color
        state.tokens.forEach { token ->
            val pt = LudoBoardCoords.getGridPoint(token)
            val animCol by animateFloatAsState(
                targetValue = pt.col.toFloat(),
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
                label = "tokCol"
            )
            val animRow by animateFloatAsState(
                targetValue = pt.row.toFloat(),
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
                label = "tokRow"
            )
            val isSelectable = token.color == activeColor && token.id in state.validTokenIds

            Box(
                modifier = Modifier
                    .offset(x = cellSize * animCol, y = cellSize * animRow)
                    .size(cellSize)
                    .padding(cellSize * 0.12f)
                    .shadow(if (isSelectable) 6.dp else 3.dp, CircleShape)
                    .clip(CircleShape)
                    .background(token.color.toComposeColor())
                    .border(if (isSelectable) 2.5.dp else 1.5.dp, Color.White, CircleShape)
                    .clickable(enabled = isSelectable) { onTokenClick(token.id) },
                contentAlignment = Alignment.Center
            ) {
                Box(modifier = Modifier.size(cellSize * 0.28f).clip(CircleShape).background(Color(0x55FFFFFF)))
            }
        }
    }
}
