package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: UserProfileEntity)
}

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals ORDER BY isCompleted ASC, createdAt DESC")
    fun observeGoals(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals")
    suspend fun getAllOnce(): List<GoalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: GoalEntity): Long

    @Update
    suspend fun updateGoal(goal: GoalEntity)

    @Delete
    suspend fun deleteGoal(goal: GoalEntity)

    @Query("SELECT * FROM goal_tasks ORDER BY id ASC")
    fun observeAllTasks(): Flow<List<GoalTaskEntity>>

    @Query("SELECT * FROM goal_tasks")
    suspend fun getAllTasksOnce(): List<GoalTaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: GoalTaskEntity): Long

    @Update
    suspend fun updateTask(task: GoalTaskEntity)

    @Delete
    suspend fun deleteTask(task: GoalTaskEntity)

    @Query("DELETE FROM goals")
    suspend fun clearGoals()

    @Query("DELETE FROM goal_tasks")
    suspend fun clearGoalTasks()
}

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits WHERE isArchived = 0 ORDER BY createdAt ASC")
    fun observeHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits")
    suspend fun getAllHabitsOnce(): List<HabitEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity): Long

    @Update
    suspend fun updateHabit(habit: HabitEntity)

    @Delete
    suspend fun deleteHabit(habit: HabitEntity)

    @Query("SELECT * FROM habit_logs")
    fun observeLogs(): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs")
    suspend fun getAllLogsOnce(): List<HabitLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(log: HabitLogEntity)

    @Query("DELETE FROM habit_logs WHERE habitId = :habitId AND epochDay = :epochDay")
    suspend fun deleteLog(habitId: Long, epochDay: Long)

    @Query("DELETE FROM habits")
    suspend fun clearHabits()

    @Query("DELETE FROM habit_logs")
    suspend fun clearLogs()
}

@Dao
interface PlannerDao {
    @Query("SELECT * FROM planner_activities ORDER BY epochDay ASC, startMinute ASC")
    fun observeAll(): Flow<List<PlannerActivityEntity>>

    @Query("SELECT * FROM planner_activities")
    suspend fun getAllOnce(): List<PlannerActivityEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(activity: PlannerActivityEntity): Long

    @Update
    suspend fun update(activity: PlannerActivityEntity)

    @Delete
    suspend fun delete(activity: PlannerActivityEntity)

    @Query("DELETE FROM planner_activities")
    suspend fun clear()
}

@Dao
interface JournalDao {
    @Query("SELECT * FROM journal_entries ORDER BY epochDay DESC, updatedAt DESC")
    fun observeAll(): Flow<List<JournalEntryEntity>>

    @Query("SELECT * FROM journal_entries")
    suspend fun getAllOnce(): List<JournalEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: JournalEntryEntity): Long

    @Update
    suspend fun update(entry: JournalEntryEntity)

    @Delete
    suspend fun delete(entry: JournalEntryEntity)

    @Query("DELETE FROM journal_entries")
    suspend fun clear()
}

@Dao
interface HealthDao {
    @Query("SELECT * FROM workouts ORDER BY epochDay DESC, id DESC")
    fun observeWorkouts(): Flow<List<WorkoutEntity>>

    @Query("SELECT * FROM workouts")
    suspend fun getAllWorkoutsOnce(): List<WorkoutEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkout(workout: WorkoutEntity): Long

    @Delete
    suspend fun deleteWorkout(workout: WorkoutEntity)

    @Query("SELECT * FROM daily_health ORDER BY epochDay DESC")
    fun observeDailyHealth(): Flow<List<DailyHealthEntity>>

    @Query("SELECT * FROM daily_health")
    suspend fun getAllDailyHealthOnce(): List<DailyHealthEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyHealth(health: DailyHealthEntity)

    @Query("DELETE FROM workouts")
    suspend fun clearWorkouts()

    @Query("DELETE FROM daily_health")
    suspend fun clearDailyHealth()
}

@Dao
interface LearningDao {
    @Query("SELECT * FROM study_subjects ORDER BY id DESC")
    fun observeSubjects(): Flow<List<StudySubjectEntity>>

    @Query("SELECT * FROM study_subjects")
    suspend fun getAllSubjectsOnce(): List<StudySubjectEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(subject: StudySubjectEntity): Long

    @Update
    suspend fun updateSubject(subject: StudySubjectEntity)

    @Delete
    suspend fun deleteSubject(subject: StudySubjectEntity)

    @Query("SELECT * FROM study_sessions ORDER BY epochDay DESC, id DESC")
    fun observeSessions(): Flow<List<StudySessionEntity>>

    @Query("SELECT * FROM study_sessions")
    suspend fun getAllSessionsOnce(): List<StudySessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: StudySessionEntity): Long

    @Delete
    suspend fun deleteSession(session: StudySessionEntity)

    @Query("DELETE FROM study_subjects")
    suspend fun clearSubjects()

    @Query("DELETE FROM study_sessions")
    suspend fun clearSessions()
}

@Dao
interface FinanceDao {
    @Query("SELECT * FROM finance_transactions ORDER BY epochDay DESC, id DESC")
    fun observeTransactions(): Flow<List<FinanceTransactionEntity>>

    @Query("SELECT * FROM finance_transactions")
    suspend fun getAllTransactionsOnce(): List<FinanceTransactionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: FinanceTransactionEntity): Long

    @Delete
    suspend fun deleteTransaction(tx: FinanceTransactionEntity)

    @Query("SELECT * FROM finance_budgets ORDER BY category ASC")
    fun observeBudgets(): Flow<List<FinanceBudgetEntity>>

    @Query("SELECT * FROM finance_budgets")
    suspend fun getAllBudgetsOnce(): List<FinanceBudgetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudget(budget: FinanceBudgetEntity)

    @Delete
    suspend fun deleteBudget(budget: FinanceBudgetEntity)

    @Query("SELECT * FROM savings_goals ORDER BY id DESC")
    fun observeSavings(): Flow<List<SavingsGoalEntity>>

    @Query("SELECT * FROM savings_goals")
    suspend fun getAllSavingsOnce(): List<SavingsGoalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavings(goal: SavingsGoalEntity): Long

    @Update
    suspend fun updateSavings(goal: SavingsGoalEntity)

    @Delete
    suspend fun deleteSavings(goal: SavingsGoalEntity)

    @Query("DELETE FROM finance_transactions")
    suspend fun clearTransactions()

    @Query("DELETE FROM finance_budgets")
    suspend fun clearBudgets()

    @Query("DELETE FROM savings_goals")
    suspend fun clearSavings()
}

@Dao
interface WellnessDao {
    @Query("SELECT * FROM mood_logs ORDER BY epochDay DESC")
    fun observeMoods(): Flow<List<MoodLogEntity>>

    @Query("SELECT * FROM mood_logs")
    suspend fun getAllMoodsOnce(): List<MoodLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMood(mood: MoodLogEntity)

    @Query("SELECT * FROM dev_topic_progress")
    fun observeDevProgress(): Flow<List<DevTopicProgressEntity>>

    @Query("SELECT * FROM dev_topic_progress")
    suspend fun getAllDevProgressOnce(): List<DevTopicProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDevProgress(progress: DevTopicProgressEntity)

    @Query("SELECT * FROM spiritual_notes ORDER BY epochDay DESC, id DESC")
    fun observeSpiritualNotes(): Flow<List<SpiritualNoteEntity>>

    @Query("SELECT * FROM spiritual_notes")
    suspend fun getAllSpiritualNotesOnce(): List<SpiritualNoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpiritualNote(note: SpiritualNoteEntity): Long

    @Delete
    suspend fun deleteSpiritualNote(note: SpiritualNoteEntity)

    @Query("DELETE FROM mood_logs")
    suspend fun clearMoods()

    @Query("DELETE FROM dev_topic_progress")
    suspend fun clearDevProgress()

    @Query("DELETE FROM spiritual_notes")
    suspend fun clearSpiritualNotes()
}
