package com.mindsyncai.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mindsyncai.data.db.DailyGoal
import com.mindsyncai.data.db.GratitudeEntry
import com.mindsyncai.data.db.MindSyncDatabase
import com.mindsyncai.data.repository.MindSyncRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

class WellnessViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = MindSyncRepository(MindSyncDatabase.getInstance(app))

    // ── Gratitude ─────────────────────────────────────────────────────────────
    val gratitudeEntries: StateFlow<List<GratitudeEntry>> = repo.allGratitude
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addGratitude(e1: String, e2: String, e3: String) {
        if (e1.isBlank()) return
        viewModelScope.launch {
            repo.addGratitude(GratitudeEntry(entry1 = e1, entry2 = e2, entry3 = e3))
        }
    }

    // ── Daily Goals ───────────────────────────────────────────────────────────
    val todayGoals: StateFlow<List<DailyGoal>> = repo.todayGoals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val todayProgress: StateFlow<Float> = todayGoals.map { goals ->
        if (goals.isEmpty()) 0f
        else goals.count { it.isCompleted }.toFloat() / goals.size
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0f)

    fun addGoal(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repo.addGoal(DailyGoal(text = text, date = LocalDate.now().toString()))
        }
    }

    fun toggleGoal(goal: DailyGoal) {
        viewModelScope.launch {
            repo.updateGoal(goal.copy(isCompleted = !goal.isCompleted))
        }
    }

    fun deleteGoal(goal: DailyGoal) {
        viewModelScope.launch { repo.deleteGoal(goal) }
    }

    // ── Affirmations (rotates daily) ──────────────────────────────────────────
    private val affirmations = listOf(
        "You are worthy of rest and care.",
        "Progress, not perfection, is the goal.",
        "Your feelings are valid and temporary.",
        "Small steps forward still count as movement.",
        "Healing is not linear — be patient with yourself.",
        "You have overcome difficult days before.",
        "It is okay to ask for help.",
        "Your presence matters to the people around you.",
        "Breathe. You are doing better than you think.",
        "One moment at a time is enough.",
        "Courage is feeling the fear and going anyway.",
        "Rest is productive. Sleep is healing.",
    )

    val todayAffirmation: String get() {
        val dayOfYear = LocalDate.now().dayOfYear
        return affirmations[dayOfYear % affirmations.size]
    }
}
