package com.mindsyncai.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mindsyncai.data.db.MindSyncDatabase
import com.mindsyncai.data.db.MoodEntry
import com.mindsyncai.data.repository.MindSyncRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.temporal.ChronoUnit

class MoodViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = MindSyncRepository(MindSyncDatabase.getInstance(app))

    val allMoods: StateFlow<List<MoodEntry>> = repo.allMoods
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val last7Days: StateFlow<List<MoodEntry>> = repo
        .moodsSince(Instant.now().minus(7, ChronoUnit.DAYS).toEpochMilli())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val last30Days: StateFlow<List<MoodEntry>> = repo
        .moodsSince(Instant.now().minus(30, ChronoUnit.DAYS).toEpochMilli())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // ── Derived insight ───────────────────────────────────────────────────────
    val moodDistribution: StateFlow<Map<String, Int>> = last30Days.map { entries ->
        entries.groupBy { it.mood }.mapValues { it.value.size }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val avgIntensity7d: StateFlow<Float> = last7Days.map { entries ->
        if (entries.isEmpty()) 0f else entries.map { it.intensity }.average().toFloat()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0f)

    val streakDays: StateFlow<Int> = allMoods.map { entries ->
        if (entries.isEmpty()) return@map 0
        var streak = 0
        val now = Instant.now()
        var day = now.truncatedTo(ChronoUnit.DAYS)
        while (entries.any {
                val ts = Instant.ofEpochMilli(it.timestamp).truncatedTo(ChronoUnit.DAYS)
                ts == day
            }) {
            streak++
            day = day.minus(1, ChronoUnit.DAYS)
        }
        streak
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    // ── Wellness score 0-100 ──────────────────────────────────────────────────
    val wellnessScore: StateFlow<Int> = combine(last7Days, streakDays) { entries, streak ->
        if (entries.isEmpty()) return@combine 50
        val moodScore = entries.map { moodToScore(it.mood) }.average()
        val intensityScore = entries.map { it.intensity }.average() / 10.0
        val streakBonus = (streak * 2).coerceAtMost(20)
        ((moodScore * 50 + intensityScore * 30 + streakBonus)).toInt().coerceIn(0, 100)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 50)

    fun logMood(mood: String, intensity: Int, notes: String, tags: String = "") {
        viewModelScope.launch {
            repo.addMood(MoodEntry(mood = mood, intensity = intensity, notes = notes, tags = tags))
        }
    }

    fun deleteMood(entry: MoodEntry) {
        viewModelScope.launch { repo.deleteMood(entry) }
    }

    private fun moodToScore(mood: String): Double = when (mood) {
        "Joyful"  -> 1.0
        "Calm"    -> 0.85
        "Neutral" -> 0.6
        "Anxious" -> 0.4
        "Sad"     -> 0.25
        "Angry"   -> 0.15
        else      -> 0.5
    }
}
