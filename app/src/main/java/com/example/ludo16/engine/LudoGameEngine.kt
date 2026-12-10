package com.example.ludo16.engine

import kotlin.random.Random

class LudoGameEngine {

    fun createMatch(players: List<PlayerConfig>, mode: GameMode): LudoGameState {
        val tokens = players.flatMap { p -> (0..3).map { id -> Token(id, p.color, -1) } }
        return LudoGameState(mode = mode, players = players, tokens = tokens)
    }

    fun rollDice(state: LudoGameState): LudoGameState {
        if (state.isDiceRolled || state.winner != null || state.isPaused) return state
        val roll = Random.nextInt(1, 7)
        val sixes = if (roll == 6) state.consecutiveSixes + 1 else 0

        if (sixes == 3) {
            return advanceTurn(state.copy(diceValue = roll, consecutiveSixes = 0, lastEvent = GameEvent.THREE_SIXES_PENALTY))
        }

        val activeColor = state.activePlayer.color
        val validIds = state.tokens
            .filter { it.color == activeColor && canMove(it, roll) }
            .map { it.id }
            .toSet()

        if (validIds.isEmpty()) {
            return advanceTurn(state.copy(diceValue = roll, consecutiveSixes = sixes, lastEvent = GameEvent.DICE_ROLLED))
        }

        return state.copy(
            diceValue = roll,
            isDiceRolled = true,
            consecutiveSixes = sixes,
            validTokenIds = validIds,
            lastEvent = if (roll == 6) GameEvent.SIX_ROLLED else GameEvent.DICE_ROLLED
        )
    }

    fun moveToken(state: LudoGameState, tokenId: Int): LudoGameState {
        if (!state.isDiceRolled || tokenId !in state.validTokenIds || state.winner != null) return state
        val activeColor = state.activePlayer.color
        val target = state.tokens.first { it.color == activeColor && it.id == tokenId }
        val newSteps = if (target.isInYard) 0 else target.stepsMoved + state.diceValue
        val movedToken = target.copy(stepsMoved = newSteps)

        var captured = false
        val newGlobalIdx = LudoBoardCoords.toGlobalTrackIndex(activeColor, newSteps)
        val updatedTokens = state.tokens.map { t ->
            if (t.color == activeColor && t.id == tokenId) movedToken
            else if (newGlobalIdx != null && newGlobalIdx !in LudoBoardCoords.safeTrackIndices &&
                t.color != activeColor && LudoBoardCoords.toGlobalTrackIndex(t.color, t.stepsMoved) == newGlobalIdx
            ) {
                captured = true
                t.copy(stepsMoved = -1)
            } else t
        }

        val finishedCount = updatedTokens.count { it.color == activeColor && it.isFinished }
        val hasWon = if (state.mode == GameMode.QUICK) finishedCount >= 1 else finishedCount == 4
        val event = when {
            hasWon -> GameEvent.GAME_WON
            captured -> GameEvent.CAPTURE_MADE
            movedToken.isFinished -> GameEvent.REACHED_HOME
            else -> GameEvent.TOKEN_MOVED
        }

        val bonusTurn = (state.diceValue == 6 || captured || movedToken.isFinished) && !hasWon
        val nextState = state.copy(
            tokens = updatedTokens,
            isDiceRolled = false,
            validTokenIds = emptySet(),
            winner = if (hasWon) activeColor else null,
            lastEvent = event
        )
        return if (bonusTurn || hasWon) nextState else advanceTurn(nextState)
    }

    fun chooseAiToken(state: LudoGameState): Int? {
        val valid = state.validTokenIds.toList()
        if (valid.isEmpty()) return null
        val diff = state.activePlayer.difficulty
        if (diff == AiDifficulty.EASY) return valid.random()

        val activeColor = state.activePlayer.color
        return valid.maxByOrNull { id ->
            val token = state.tokens.first { it.color == activeColor && it.id == id }
            val nextSteps = if (token.isInYard) 0 else token.stepsMoved + state.diceValue
            val nextIdx = LudoBoardCoords.toGlobalTrackIndex(activeColor, nextSteps)
            var score = nextSteps
            if (token.isInYard) score += 40
            if (nextSteps == 56) score += 80
            if (nextIdx != null && nextIdx in LudoBoardCoords.safeTrackIndices) score += 30
            if (diff == AiDifficulty.HARD && nextIdx != null && nextIdx !in LudoBoardCoords.safeTrackIndices) {
                val canCapture = state.tokens.any {
                    it.color != activeColor && LudoBoardCoords.toGlobalTrackIndex(it.color, it.stepsMoved) == nextIdx
                }
                if (canCapture) score += 120
            }
            score
        }
    }

    private fun canMove(token: Token, dice: Int): Boolean = when {
        token.isFinished -> false
        token.isInYard -> dice == 6
        else -> token.stepsMoved + dice <= 56
    }

    private fun advanceTurn(state: LudoGameState): LudoGameState = state.copy(
        currentTurnIndex = (state.currentTurnIndex + 1) % state.players.size,
        isDiceRolled = false,
        consecutiveSixes = 0,
        validTokenIds = emptySet()
    )
}

