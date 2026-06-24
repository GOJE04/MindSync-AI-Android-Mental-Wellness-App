package com.mindsyncai.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ─── Mood DAO ────────────────────────────────────────────────────────────────
@Dao
interface MoodDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: MoodEntry): Long

    @Delete
    suspend fun delete(entry: MoodEntry)

    @Query("SELECT * FROM mood_entries ORDER BY timestamp DESC")
    fun getAllFlow(): Flow<List<MoodEntry>>

    @Query("SELECT * FROM mood_entries WHERE timestamp >= :since ORDER BY timestamp DESC")
    fun getSinceFlow(since: Long): Flow<List<MoodEntry>>

    @Query("SELECT * FROM mood_entries ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatest(): MoodEntry?

    @Query("SELECT AVG(intensity) FROM mood_entries WHERE timestamp >= :since")
    suspend fun avgIntensitySince(since: Long): Float?

    @Query("SELECT COUNT(*) FROM mood_entries WHERE date(timestamp/1000, 'unixepoch', 'localtime') = date('now', 'localtime')")
    suspend fun countToday(): Int
}

// ─── Journal DAO ─────────────────────────────────────────────────────────────
@Dao
interface JournalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: JournalEntry): Long

    @Update
    suspend fun update(entry: JournalEntry)

    @Delete
    suspend fun delete(entry: JournalEntry)

    @Query("SELECT * FROM journal_entries ORDER BY timestamp DESC")
    fun getAllFlow(): Flow<List<JournalEntry>>

    @Query("SELECT * FROM journal_entries WHERE timestamp >= :since ORDER BY timestamp DESC")
    fun getSinceFlow(since: Long): Flow<List<JournalEntry>>

    @Query("SELECT SUM(wordCount) FROM journal_entries")
    suspend fun totalWords(): Int?
}

// ─── Breathing DAO ───────────────────────────────────────────────────────────
@Dao
interface BreathingDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: BreathingSession): Long

    @Query("SELECT * FROM breathing_sessions ORDER BY timestamp DESC")
    fun getAllFlow(): Flow<List<BreathingSession>>

    @Query("SELECT SUM(durationSeconds) FROM breathing_sessions")
    suspend fun totalSeconds(): Int?

    @Query("SELECT COUNT(*) FROM breathing_sessions WHERE date(timestamp/1000,'unixepoch','localtime') = date('now','localtime')")
    suspend fun countToday(): Int
}

// ─── Gratitude DAO ───────────────────────────────────────────────────────────
@Dao
interface GratitudeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: GratitudeEntry): Long

    @Query("SELECT * FROM gratitude_entries ORDER BY timestamp DESC")
    fun getAllFlow(): Flow<List<GratitudeEntry>>

    @Query("SELECT COUNT(*) FROM gratitude_entries")
    suspend fun count(): Int
}

// ─── Daily Goals DAO ─────────────────────────────────────────────────────────
@Dao
interface DailyGoalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(goal: DailyGoal): Long

    @Update
    suspend fun update(goal: DailyGoal)

    @Delete
    suspend fun delete(goal: DailyGoal)

    @Query("SELECT * FROM daily_goals WHERE date = :date ORDER BY timestamp ASC")
    fun getForDateFlow(date: String): Flow<List<DailyGoal>>

    @Query("SELECT COUNT(*) FROM daily_goals WHERE date = :date AND isCompleted = 1")
    suspend fun completedCount(date: String): Int

    @Query("SELECT COUNT(*) FROM daily_goals WHERE date = :date")
    suspend fun totalCount(date: String): Int
}
