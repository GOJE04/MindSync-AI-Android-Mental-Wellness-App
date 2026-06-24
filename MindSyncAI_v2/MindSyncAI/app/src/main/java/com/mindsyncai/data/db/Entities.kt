package com.mindsyncai.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

// ─── Mood Entry ──────────────────────────────────────────────────────────────
@Entity(tableName = "mood_entries")
data class MoodEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mood: String,           // "Joyful" | "Calm" | "Neutral" | "Anxious" | "Sad" | "Angry"
    val intensity: Int,         // 1–10
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val tags: String = "",      // comma-separated tags e.g. "work,tired"
)

// ─── Journal Entry ───────────────────────────────────────────────────────────
@Entity(tableName = "journal_entries")
data class JournalEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String = "",
    val body: String,
    val sentiment: String = "Neutral",   // Positive | Neutral | Negative
    val sentimentScore: Float = 0f,      // -1.0 to 1.0
    val wordCount: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val prompt: String = "",             // which journal prompt was used, if any
)

// ─── Breathing Session ───────────────────────────────────────────────────────
@Entity(tableName = "breathing_sessions")
data class BreathingSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val technique: String,    // "Box" | "4-7-8" | "Coherence" | "Triangle"
    val durationSeconds: Int,
    val cyclesCompleted: Int,
    val timestamp: Long = System.currentTimeMillis(),
)

// ─── Gratitude Entry ─────────────────────────────────────────────────────────
@Entity(tableName = "gratitude_entries")
data class GratitudeEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val entry1: String,
    val entry2: String = "",
    val entry3: String = "",
    val timestamp: Long = System.currentTimeMillis(),
)

// ─── Daily Goal ──────────────────────────────────────────────────────────────
@Entity(tableName = "daily_goals")
data class DailyGoal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val isCompleted: Boolean = false,
    val date: String,          // "yyyy-MM-dd"
    val timestamp: Long = System.currentTimeMillis(),
)
