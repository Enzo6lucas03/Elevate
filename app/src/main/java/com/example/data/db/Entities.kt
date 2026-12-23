package com.example.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    val mainGoal: String = "",
    val focusAreasCsv: String = "",
    val wakeTime: String = "07:00",
    val sleepTime: String = "23:00",
    val dailyMinutes: Int = 30,
    val motivation: String = "",
    val darkTheme: Boolean = true,
    val spiritualityEnabled: Boolean = true,
    val remindersEnabled: Boolean = false,
    val reminderHabitsTime: String = "08:00",
    val reminderTasksTime: String = "09:00",
    val reminderStudyTime: String = "17:00",
    val reminderWorkoutTime: String = "18:30",
    val reminderJournalTime: String = "21:30",
    val reminderBedtimeTime: String = "22:30",
    val onboardingCompleted: Boolean = false,
    val hasEnteredApp: Boolean = false
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val category: String = "Personnel",
    val horizon: String = "Mensuel",
    val priority: String = "Moyenne",
    val deadlineEpochDay: Long? = null,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "goal_tasks",
    foreignKeys = [
        ForeignKey(
            entity = GoalEntity::class,
            parentColumns = ["id"],
            childColumns = ["goalId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("goalId")]
)
data class GoalTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goalId: Long,
    val title: String,
    val isDone: Boolean = false
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String = "Discipline",
    val frequency: String = "Quotidien",
    val targetDaysPerWeek: Int = 7,
    val createdAt: Long = System.currentTimeMillis(),
    val isArchived: Boolean = false
)

@Entity(
    tableName = "habit_logs",
    primaryKeys = ["habitId", "epochDay"],
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("habitId"), Index("epochDay")]
)
data class HabitLogEntity(
    val habitId: Long,
    val epochDay: Long,
    val completed: Boolean = true
)

@Entity(tableName = "planner_activities")
data class PlannerActivityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val epochDay: Long,
    val startMinute: Int,
    val endMinute: Int,
    val routine: String = "Matin",
    val priority: String = "Moyenne",
    val isCompleted: Boolean = false
)

@Entity(tableName = "journal_entries")
data class JournalEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val epochDay: Long,
    val type: String = "Journal",
    val mood: Int = 3,
    val title: String,
    val content: String = "",
    val learnedToday: String = "",
    val doBetter: String = "",
    val gratefulFor: String = "",
    val priorityTomorrow: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "workouts")
data class WorkoutEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val type: String = "Musculation",
    val durationMinutes: Int = 30,
    val distanceKm: Double = 0.0,
    val epochDay: Long,
    val notes: String = ""
)

@Entity(tableName = "daily_health")
data class DailyHealthEntity(
    @PrimaryKey val epochDay: Long,
    val waterGlasses: Int = 0,
    val waterTarget: Int = 8,
    val sleepHours: Double = 0.0,
    val stepsNote: Int = 0
)

@Entity(tableName = "study_subjects")
data class StudySubjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val targetHours: Double = 10.0,
    val completedLessons: Int = 0,
    val totalLessons: Int = 10,
    val notes: String = ""
)

@Entity(tableName = "study_sessions")
data class StudySessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long? = null,
    val title: String,
    val durationMinutes: Int,
    val pagesRead: Int = 0,
    val epochDay: Long,
    val notes: String = ""
)

@Entity(tableName = "finance_transactions")
data class FinanceTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Double,
    val isIncome: Boolean,
    val category: String,
    val epochDay: Long,
    val notes: String = ""
)

@Entity(tableName = "finance_budgets")
data class FinanceBudgetEntity(
    @PrimaryKey val category: String,
    val monthlyLimit: Double
)

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val targetAmount: Double,
    val currentAmount: Double = 0.0
)

@Entity(tableName = "mood_logs")
data class MoodLogEntity(
    @PrimaryKey val epochDay: Long,
    val moodScore: Int = 3,
    val stressLevel: Int = 3,
    val note: String = ""
)

@Entity(tableName = "dev_topic_progress")
data class DevTopicProgressEntity(
    @PrimaryKey val topicId: String,
    val completedLessonsCsv: String = "",
    val lastExerciseEpochDay: Long = -1L,
    val reflectionNote: String = ""
)

@Entity(tableName = "spiritual_notes")
data class SpiritualNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val epochDay: Long,
    val category: String = "Réflexion",
    val title: String,
    val content: String
)
