package com.example.ludo16.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ludo16.audio.SoundHapticManager
import com.example.ludo16.engine.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class LudoViewModel(app: Application) : AndroidViewModel(app) {
    private val engine = LudoGameEngine()
    val feedback = SoundHapticManager(app)

    private val _state = MutableStateFlow<LudoGameState?>(null)
    val state: StateFlow<LudoGameState?> = _state.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(true)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _isRollingAnim = MutableStateFlow(false)
    val isRollingAnim: StateFlow<Boolean> = _isRollingAnim.asStateFlow()

    private var lastConfig: Pair<List<PlayerConfig>, GameMode>? = null
    private var aiJob: Job? = null

    fun toggleTheme() { _isDarkTheme.update { !it } }

    fun startMatch(players: List<PlayerConfig>, mode: GameMode) {
        aiJob?.cancel()
        lastConfig = players to mode
        _state.value = engine.createMatch(players, mode)
        scheduleAiIfNeeded()
    }

    fun restartMatch() {
        lastConfig?.let { (players, mode) -> startMatch(players, mode) }
    }

    fun quitToLobby() {
        aiJob?.cancel()
        _state.value = null
    }

    fun setPaused(paused: Boolean) {
        _state.update { it?.copy(isPaused = paused) }
    }

    fun onRollDice() {
        val current = _state.value ?: return
        if (current.isDiceRolled || _isRollingAnim.value || current.isPaused) return
        viewModelScope.launch {
            _isRollingAnim.value = true
            delay(280)
            _isRollingAnim.value = false
            val next = engine.rollDice(current)
            _state.value = next
            feedback.triggerForEvent(next.lastEvent)
            scheduleAiIfNeeded()
        }
    }

    fun onTokenTapped(tokenId: Int) {
        val current = _state.value ?: return
        if (current.activePlayer.difficulty != AiDifficulty.HUMAN) return
        applyMove(current, tokenId)
    }

    private fun applyMove(current: LudoGameState, tokenId: Int) {
        val next = engine.moveToken(current, tokenId)
        if (next != current) {
            _state.value = next
            feedback.triggerForEvent(next.lastEvent)
            scheduleAiIfNeeded()
        }
    }

    private fun scheduleAiIfNeeded() {
        aiJob?.cancel()
        val current = _state.value ?: return
        if (current.winner != null || current.isPaused) return
        if (current.activePlayer.difficulty == AiDifficulty.HUMAN) return

        aiJob = viewModelScope.launch {
            delay(550)
            val s1 = _state.value ?: return@launch
            if (!s1.isDiceRolled) {
                onRollDice()
            } else {
                engine.chooseAiToken(s1)?.let { applyMove(s1, it) }
            }
        }
    }

    override fun onCleared() {
        feedback.release()
        super.onCleared()
    }
}

