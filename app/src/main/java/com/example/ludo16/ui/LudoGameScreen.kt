package com.example.ludo16.ui

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.example.ludo16.engine.*
import kotlinx.coroutines.CancellationException

@Composable
fun LudoAppRoot(vm: LudoViewModel) {
    val state by vm.state.collectAsState()
    val isDark by vm.isDarkTheme.collectAsState()

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        val currentMatch = state
        if (currentMatch == null) {
            InfographicLobbyScreen(
                isDark = isDark,
                onToggleTheme = vm::toggleTheme,
                onStart = vm::startMatch
            )
        } else {
            ActiveMatchScreen(
                state = currentMatch,
                isRolling = vm.isRollingAnim.collectAsState().value,
                isDark = isDark,
                onToggleTheme = vm::toggleTheme,
                onRollDice = vm::onRollDice,
                onTokenClick = vm::onTokenTapped,
                onPauseToggle = vm::setPaused,
                onRestart = vm::restartMatch,
                onQuit = vm::quitToLobby
            )
        }
    }
}

@Composable
private fun InfographicLobbyScreen(
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onStart: (List<PlayerConfig>, GameMode) -> Unit
) {
    var mode by remember { mutableStateOf(GameMode.CLASSIC) }
    var vsAi by remember { mutableStateOf(true) }
    var aiLevel by remember { mutableStateOf(AiDifficulty.MEDIUM) }
    var playerCount by remember { mutableIntStateOf(4) }

    Column(
        modifier = Modifier.fillMaxSize().systemBarsPadding().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            InfographicActionButton(
                icon = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                contentDescription = "Theme",
                onClick = onToggleTheme
            )
        }

        // Emblem Header
        Icon(
            imageVector = Icons.Rounded.Casino,
            contentDescription = "Ludo Emblem",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(96.dp)
        )

        // Infographic Option Selectors (Icons only)
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
            // Game Mode: Classic (4 tokens) vs Quick (Bolt)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                InfographicActionButton(Icons.Rounded.GridView, "Classic", { mode = GameMode.CLASSIC }, selected = mode == GameMode.CLASSIC, size = 60.dp)
                InfographicActionButton(Icons.Rounded.Bolt, "Quick", { mode = GameMode.QUICK }, selected = mode == GameMode.QUICK, size = 60.dp)
            }
            // Opponent Type: Pass & Play vs AI Bot
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                InfographicActionButton(Icons.Rounded.Groups, "Pass & Play", { vsAi = false }, selected = !vsAi, size = 60.dp)
                InfographicActionButton(Icons.Rounded.SmartToy, "AI", { vsAi = true }, selected = vsAi, size = 60.dp)
            }
            // AI Tier or Player Count
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (vsAi) {
                    listOf(
                        AiDifficulty.EASY to Icons.Rounded.SentimentSatisfied,
                        AiDifficulty.MEDIUM to Icons.Rounded.Psychology,
                        AiDifficulty.HARD to Icons.Rounded.LocalFireDepartment
                    ).forEach { (d, ic) ->
                        InfographicActionButton(ic, d.name, { aiLevel = d }, selected = aiLevel == d)
                    }
                } else {
                    listOf(
                        2 to Icons.Rounded.LooksTwo,
                        3 to Icons.Rounded.Looks3,
                        4 to Icons.Rounded.Looks4
                    ).forEach { (cnt, ic) ->
                        InfographicActionButton(ic, "$cnt Players", { playerCount = cnt }, selected = playerCount == cnt)
                    }
                }
            }
        }

        // Launch Play Button
        InfographicActionButton(
            icon = Icons.Rounded.PlayArrow,
            contentDescription = "Start",
            containerColor = LudoGreen,
            iconTint = Color.White,
            size = 80.dp,
            onClick = {
                val colors = if (!vsAi && playerCount == 2) listOf(PlayerColor.RED, PlayerColor.YELLOW)
                else PlayerColor.entries.take(if (vsAi) 4 else playerCount)
                val roster = colors.mapIndexed { idx, c ->
                    PlayerConfig(c, if (vsAi && idx > 0) aiLevel else AiDifficulty.HUMAN)
                }
                onStart(roster, mode)
            }
        )
    }
}
@Composable
private fun ActiveMatchScreen(
    state: LudoGameState,
    isRolling: Boolean,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onRollDice: () -> Unit,
    onTokenClick: (Int) -> Unit,
    onPauseToggle: (Boolean) -> Unit,
    onRestart: () -> Unit,
    onQuit: () -> Unit
) {
    var backProgress by remember { mutableFloatStateOf(0f) }

    // Android 16 Predictive Back Gesture Integration
    PredictiveBackHandler(enabled = !state.isPaused && state.winner == null) { flow ->
        try {
            flow.collect { event -> backProgress = event.progress }
            backProgress = 0f
            onPauseToggle(true)
        } catch (_: CancellationException) {
            backProgress = 0f
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .graphicsLayer {
                val scale = 1f - (backProgress * 0.06f)
                scaleX = scale; scaleY = scale
            }
            .padding(12.dp)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth > maxHeight
            if (isWide) {
                // Tablet / Foldable Side-by-Side Layout
                Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
                    PlayerHudCluster(listOf(PlayerColor.RED, PlayerColor.BLUE), state, isRolling, onRollDice)
                    LudoBoardView(state, onTokenClick, Modifier.fillMaxHeight().padding(vertical = 8.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        TopActionStrip(isDark, onToggleTheme, { onPauseToggle(true) }, onRestart, onQuit)
                        PlayerHudCluster(listOf(PlayerColor.GREEN, PlayerColor.YELLOW), state, isRolling, onRollDice)
                    }
                }
            } else {
                // Single-Handed Portrait Layout
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
                    TopActionStrip(isDark, onToggleTheme, { onPauseToggle(true) }, onRestart, onQuit)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        PlayerCornerPod(PlayerColor.RED, state, isRolling, onRollDice)
                        PlayerCornerPod(PlayerColor.GREEN, state, isRolling, onRollDice)
                    }
                    LudoBoardView(state, onTokenClick, Modifier.fillMaxWidth())
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        PlayerCornerPod(PlayerColor.BLUE, state, isRolling, onRollDice)
                        PlayerCornerPod(PlayerColor.YELLOW, state, isRolling, onRollDice)
                    }
                }
            }
        }

        // Stop / Pause & Victory Infographic Overlay
        if (state.isPaused || state.winner != null) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color(0xAA000000)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.clip(RoundedCornerShape(28.dp)).background(MaterialTheme.colorScheme.surface).padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Icon(
                        imageVector = if (state.winner != null) Icons.Rounded.EmojiEvents else Icons.Rounded.PauseCircle,
                        contentDescription = "Status",
                        tint = state.winner?.toComposeColor() ?: MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(68.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                        if (state.winner == null) {
                            InfographicActionButton(Icons.Rounded.PlayArrow, "Resume", { onPauseToggle(false) }, containerColor = LudoGreen, iconTint = Color.White, size = 56.dp)
                        }
                        InfographicActionButton(Icons.Rounded.Refresh, "Restart", onRestart, containerColor = LudoYellow, iconTint = Color.Black, size = 56.dp)
                        InfographicActionButton(Icons.AutoMirrored.Rounded.ExitToApp, "Quit", onQuit, containerColor = LudoRed, iconTint = Color.White, size = 56.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun TopActionStrip(isDark: Boolean, onTheme: () -> Unit, onStop: () -> Unit, onRestart: () -> Unit, onQuit: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        InfographicActionButton(if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode, "Theme", onTheme, size = 42.dp)
        InfographicActionButton(Icons.Rounded.Stop, "Stop", onStop, size = 42.dp)
        InfographicActionButton(Icons.Rounded.Refresh, "Restart", onRestart, size = 42.dp)
        InfographicActionButton(Icons.AutoMirrored.Rounded.ExitToApp, "Quit", onQuit, size = 42.dp)
    }
}

@Composable
private fun PlayerHudCluster(colors: List<PlayerColor>, state: LudoGameState, isRolling: Boolean, onRoll: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
        colors.forEach { PlayerCornerPod(it, state, isRolling, onRoll) }
    }
}

@Composable
private fun PlayerCornerPod(color: PlayerColor, state: LudoGameState, isRolling: Boolean, onRoll: () -> Unit) {
    val player = state.players.find { it.color == color } ?: return
    val isTurn = state.activePlayer.color == color && state.winner == null
    val canRoll = isTurn && !state.isDiceRolled && player.difficulty == AiDifficulty.HUMAN

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(if (isTurn) 2.5.dp else 1.dp, if (isTurn) color.toComposeColor() else Color.Transparent, RoundedCornerShape(20.dp))
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier.size(38.dp).clip(CircleShape).background(color.toComposeColor()),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (player.difficulty == AiDifficulty.HUMAN) Icons.Rounded.Person else Icons.Rounded.SmartToy,
                contentDescription = color.name,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
        TactileDiceView(
            value = if (isTurn) state.diceValue else 1,
            isActive = canRoll,
            isRolling = isTurn && isRolling,
            accentColor = color.toComposeColor(),
            onRoll = onRoll
        )
    }
}
