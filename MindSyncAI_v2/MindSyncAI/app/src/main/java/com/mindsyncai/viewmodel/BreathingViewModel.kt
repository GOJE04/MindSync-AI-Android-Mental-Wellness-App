package com.mindsyncai.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mindsyncai.data.db.BreathingSession
import com.mindsyncai.data.db.MindSyncDatabase
import com.mindsyncai.data.repository.MindSyncRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

enum class BreathPhase { INHALE, HOLD_IN, EXHALE, HOLD_OUT, IDLE }

data class BreathingTechnique(
    val name: String,
    val description: String,
    val inhale: Int,   // seconds
    val holdIn: Int,
    val exhale: Int,
    val holdOut: Int,
    val recommendedCycles: Int = 4,
)

val breathingTechniques = listOf(
    BreathingTechnique("Box Breathing",    "Equal sides — popular with Navy SEALs for stress control",   4, 4, 4, 4, 4),
    BreathingTechnique("4-7-8 Technique", "Calms the nervous system quickly — great before sleep",       4, 7, 8, 0, 4),
    BreathingTechnique("Coherence",       "5-second rhythm that synchronises heart rate and breathing",  5, 0, 5, 0, 5),
    BreathingTechnique("Triangle",        "Simple 3-step pattern for quick grounding",                   4, 4, 4, 0, 4),
)

class BreathingViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = MindSyncRepository(MindSyncDatabase.getInstance(app))

    val sessions: StateFlow<List<BreathingSession>> = repo.allBreathingSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // ── Active session state ──────────────────────────────────────────────────
    private val _selectedTechnique = MutableStateFlow(breathingTechniques[0])
    val selectedTechnique: StateFlow<BreathingTechnique> = _selectedTechnique

    private val _phase        = MutableStateFlow(BreathPhase.IDLE)
    val phase: StateFlow<BreathPhase> = _phase

    private val _countdown    = MutableStateFlow(0)
    val countdown: StateFlow<Int> = _countdown

    private val _cycleCount   = MutableStateFlow(0)
    val cycleCount: StateFlow<Int> = _cycleCount

    private val _isRunning    = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning

    private val _sessionElapsed = MutableStateFlow(0)
    val sessionElapsed: StateFlow<Int> = _sessionElapsed

    private var sessionJob: Job? = null

    fun selectTechnique(t: BreathingTechnique) {
        if (!_isRunning.value) _selectedTechnique.value = t
    }

    fun startSession() {
        if (_isRunning.value) return
        _isRunning.value = true
        _cycleCount.value = 0
        _sessionElapsed.value = 0

        sessionJob = viewModelScope.launch {
            val t = _selectedTechnique.value
            while (isActive && _isRunning.value) {
                runPhase(BreathPhase.INHALE,   t.inhale)
                if (t.holdIn   > 0) runPhase(BreathPhase.HOLD_IN,  t.holdIn)
                runPhase(BreathPhase.EXHALE,   t.exhale)
                if (t.holdOut  > 0) runPhase(BreathPhase.HOLD_OUT, t.holdOut)
                _cycleCount.value++
            }
        }
    }

    fun stopSession() {
        sessionJob?.cancel()
        val technique = _selectedTechnique.value.name
        val elapsed   = _sessionElapsed.value
        val cycles    = _cycleCount.value
        _isRunning.value = false
        _phase.value  = BreathPhase.IDLE
        _countdown.value = 0

        if (elapsed >= 10) {
            viewModelScope.launch {
                repo.addBreathingSession(
                    BreathingSession(
                        technique       = technique,
                        durationSeconds = elapsed,
                        cyclesCompleted = cycles,
                    )
                )
            }
        }
    }

    private suspend fun runPhase(phase: BreathPhase, seconds: Int) {
        _phase.value = phase
        for (i in seconds downTo 1) {
            _countdown.value = i
            delay(1_000)
            _sessionElapsed.value++
        }
    }

    override fun onCleared() {
        stopSession()
        super.onCleared()
    }
}
