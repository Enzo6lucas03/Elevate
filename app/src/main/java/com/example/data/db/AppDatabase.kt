package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        GoalEntity::class,
        GoalTaskEntity::class,
        HabitEntity::class,
        HabitLogEntity::class,
        PlannerActivityEntity::class,
        JournalEntryEntity::class,
        WorkoutEntity::class,
        DailyHealthEntity::class,
        StudySubjectEntity::class,
        StudySessionEntity::class,
        FinanceTransactionEntity::class,
        FinanceBudgetEntity::class,
        SavingsGoalEntity::class,
        MoodLogEntity::class,
        DevTopicProgressEntity::class,
        SpiritualNoteEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun goalDao(): GoalDao
    abstract fun habitDao(): HabitDao
    abstract fun plannerDao(): PlannerDao
    abstract fun journalDao(): JournalDao
    abstract fun healthDao(): HealthDao
    abstract fun learningDao(): LearningDao
    abstract fun financeDao(): FinanceDao
    abstract fun wellnessDao(): WellnessDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "elevate_local.db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
