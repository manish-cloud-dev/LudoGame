package com.example.ludo16.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Infographic-only tactile button (no text labels) */
@Composable
fun InfographicActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    iconTint: Color = MaterialTheme.colorScheme.onSurface,
    size: Dp = 48.dp,
    selected: Boolean = false
) {
    val borderMod = if (selected) Modifier.border(2.5.dp, MaterialTheme.colorScheme.primary, CircleShape) else Modifier
    Box(
        modifier = modifier
            .size(size)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(containerColor)
            .then(borderMod)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(size * 0.52f)
        )
    }
}

/** Tactile 3D-styled Dice with spring wobble on roll */
@Composable
fun TactileDiceView(
    value: Int,
    isActive: Boolean,
    isRolling: Boolean,
    accentColor: Color,
    onRoll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = if (isRolling) 360f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "diceRot"
    )
    val scale by animateFloatAsState(
        targetValue = if (isRolling) 1.18f else if (isActive) 1.05f else 0.92f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "diceScale"
    )

    Box(
        modifier = modifier
            .size(56.dp)
            .scale(scale)
            .rotate(rotation)
            .shadow(if (isActive) 8.dp else 2.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(if (isActive) Color(0xFFFFFBF2) else Color(0xFFBDB5A8))
            .border(if (isActive) 3.dp else 1.dp, if (isActive) accentColor else Color.Gray, RoundedCornerShape(14.dp))
            .clickable(enabled = isActive && !isRolling, onClick = onRoll),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            val r = size.minDimension * 0.11f
            val pipColor = if (value == 1 || value == 6) accentColor else Color(0xFF1E1B18)
            val c = size.width / 2f
            val lo = size.width * 0.22f
            val hi = size.width * 0.78f

            val pips = when (value) {
                1 -> listOf(Offset(c, c))
                2 -> listOf(Offset(lo, lo), Offset(hi, hi))
                3 -> listOf(Offset(lo, lo), Offset(c, c), Offset(hi, hi))
                4 -> listOf(Offset(lo, lo), Offset(hi, lo), Offset(lo, hi), Offset(hi, hi))
                5 -> listOf(Offset(lo, lo), Offset(hi, lo), Offset(c, c), Offset(lo, hi), Offset(hi, hi))
                else -> listOf(Offset(lo, lo), Offset(hi, lo), Offset(lo, c), Offset(hi, c), Offset(lo, hi), Offset(hi, hi))
            }
            pips.forEach { drawCircle(color = pipColor, radius = r, center = it) }
        }
    }
}
