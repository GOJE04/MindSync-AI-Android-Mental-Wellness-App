package com.mindsyncai.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        MoodEntry::class,
        JournalEntry::class,
        BreathingSession::class,
        GratitudeEntry::class,
        DailyGoal::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class MindSyncDatabase : RoomDatabase() {

    abstract fun moodDao(): MoodDao
    abstract fun journalDao(): JournalDao
    abstract fun breathingDao(): BreathingDao
    abstract fun gratitudeDao(): GratitudeDao
    abstract fun dailyGoalDao(): DailyGoalDao

    companion object {
        @Volatile private var INSTANCE: MindSyncDatabase? = null

        fun getInstance(context: Context): MindSyncDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MindSyncDatabase::class.java,
                    "mindsync_db",
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
