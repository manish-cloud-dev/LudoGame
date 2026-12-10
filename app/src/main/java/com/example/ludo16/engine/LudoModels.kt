package com.example.ludo16.engine

enum class PlayerColor(val startTrackOffset: Int) {
    RED(0), GREEN(13), YELLOW(26), BLUE(39)
}

enum class GameMode { CLASSIC, QUICK }
enum class AiDifficulty { HUMAN, EASY, MEDIUM, HARD }

data class Token(
    val id: Int, // 0..3 per player
    val color: PlayerColor,
    val stepsMoved: Int = -1 // -1 = Yard, 0..50 = Outer Track, 51..55 = Home Stretch, 56 = Home
) {
    val isInYard: Boolean get() = stepsMoved == -1
    val isFinished: Boolean get() = stepsMoved == 56
}

data class PlayerConfig(
    val color: PlayerColor,
    val difficulty: AiDifficulty = AiDifficulty.HUMAN
)

enum class GameEvent {
    NONE, DICE_ROLLED, SIX_ROLLED, THREE_SIXES_PENALTY,
    TOKEN_MOVED, CAPTURE_MADE, REACHED_HOME, GAME_WON
}

data class LudoGameState(
    val mode: GameMode = GameMode.CLASSIC,
    val players: List<PlayerConfig> = emptyList(),
    val tokens: List<Token> = emptyList(),
    val currentTurnIndex: Int = 0,
    val diceValue: Int = 1,
    val isDiceRolled: Boolean = false,
    val consecutiveSixes: Int = 0,
    val validTokenIds: Set<Int> = emptySet(),
    val winner: PlayerColor? = null,
    val lastEvent: GameEvent = GameEvent.NONE,
    val isPaused: Boolean = false
) {
    val activePlayer: PlayerConfig get() = players[currentTurnIndex]
}

