package com.mindsyncai.data.repository

import com.mindsyncai.data.db.*
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class MindSyncRepository(private val db: MindSyncDatabase) {

    // ── Mood ──────────────────────────────────────────────────────────────────
    val allMoods: Flow<List<MoodEntry>>   = db.moodDao().getAllFlow()
    fun moodsSince(ms: Long)              = db.moodDao().getSinceFlow(ms)
    suspend fun addMood(e: MoodEntry)     = db.moodDao().insert(e)
    suspend fun deleteMood(e: MoodEntry)  = db.moodDao().delete(e)
    suspend fun latestMood()              = db.moodDao().getLatest()
    suspend fun moodsLoggedToday()        = db.moodDao().countToday()

    // ── Journal ───────────────────────────────────────────────────────────────
    val allJournals: Flow<List<JournalEntry>>  = db.journalDao().getAllFlow()
    fun journalsSince(ms: Long)                = db.journalDao().getSinceFlow(ms)
    suspend fun addJournal(e: JournalEntry)    = db.journalDao().insert(e)
    suspend fun updateJournal(e: JournalEntry) = db.journalDao().update(e)
    suspend fun deleteJournal(e: JournalEntry) = db.journalDao().delete(e)
    suspend fun totalWordsWritten()            = db.journalDao().totalWords() ?: 0

    // ── Breathing ─────────────────────────────────────────────────────────────
    val allBreathingSessions: Flow<List<BreathingSession>> = db.breathingDao().getAllFlow()
    suspend fun addBreathingSession(s: BreathingSession)   = db.breathingDao().insert(s)
    suspend fun totalBreathingSeconds()                    = db.breathingDao().totalSeconds() ?: 0
    suspend fun breathingSessionsToday()                   = db.breathingDao().countToday()

    // ── Gratitude ─────────────────────────────────────────────────────────────
    val allGratitude: Flow<List<GratitudeEntry>> = db.gratitudeDao().getAllFlow()
    suspend fun addGratitude(e: GratitudeEntry)  = db.gratitudeDao().insert(e)
    suspend fun gratitudeCount()                 = db.gratitudeDao().count()

    // ── Daily Goals ───────────────────────────────────────────────────────────
    fun goalsForDate(date: String): Flow<List<DailyGoal>> = db.dailyGoalDao().getForDateFlow(date)
    fun todayGoals(): Flow<List<DailyGoal>> = goalsForDate(LocalDate.now().toString())
    suspend fun addGoal(g: DailyGoal)           = db.dailyGoalDao().insert(g)
    suspend fun updateGoal(g: DailyGoal)        = db.dailyGoalDao().update(g)
    suspend fun deleteGoal(g: DailyGoal)        = db.dailyGoalDao().delete(g)
}
