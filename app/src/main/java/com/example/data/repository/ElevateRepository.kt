package com.example.data.repository

import com.example.data.db.AppDatabase
import com.example.data.db.DailyHealthEntity
import com.example.data.db.DevTopicProgressEntity
import com.example.data.db.FinanceBudgetEntity
import com.example.data.db.FinanceTransactionEntity
import com.example.data.db.GoalEntity
import com.example.data.db.GoalTaskEntity
import com.example.data.db.HabitEntity
import com.example.data.db.HabitLogEntity
import com.example.data.db.JournalEntryEntity
import com.example.data.db.MoodLogEntity
import com.example.data.db.PlannerActivityEntity
import com.example.data.db.SavingsGoalEntity
import com.example.data.db.SpiritualNoteEntity
import com.example.data.db.StudySessionEntity
import com.example.data.db.StudySubjectEntity
import com.example.data.db.UserProfileEntity
import com.example.data.db.WorkoutEntity
import kotlinx.coroutines.flow.Flow

class ElevateRepository(private val db: AppDatabase) {
    val backupManager = JsonBackupManager(db)

    val profile: Flow<UserProfileEntity?> = db.userProfileDao().observeProfile()
    val goals: Flow<List<GoalEntity>> = db.goalDao().observeGoals()
    val goalTasks: Flow<List<GoalTaskEntity>> = db.goalDao().observeAllTasks()
    val habits: Flow<List<HabitEntity>> = db.habitDao().observeHabits()
    val habitLogs: Flow<List<HabitLogEntity>> = db.habitDao().observeLogs()
    val plannerActivities: Flow<List<PlannerActivityEntity>> = db.plannerDao().observeAll()
    val journalEntries: Flow<List<JournalEntryEntity>> = db.journalDao().observeAll()
    val workouts: Flow<List<WorkoutEntity>> = db.healthDao().observeWorkouts()
    val dailyHealth: Flow<List<DailyHealthEntity>> = db.healthDao().observeDailyHealth()
    val studySubjects: Flow<List<StudySubjectEntity>> = db.learningDao().observeSubjects()
    val studySessions: Flow<List<StudySessionEntity>> = db.learningDao().observeSessions()
    val transactions: Flow<List<FinanceTransactionEntity>> = db.financeDao().observeTransactions()
    val budgets: Flow<List<FinanceBudgetEntity>> = db.financeDao().observeBudgets()
    val savingsGoals: Flow<List<SavingsGoalEntity>> = db.financeDao().observeSavings()
    val moodLogs: Flow<List<MoodLogEntity>> = db.wellnessDao().observeMoods()
    val devProgress: Flow<List<DevTopicProgressEntity>> = db.wellnessDao().observeDevProgress()
    val spiritualNotes: Flow<List<SpiritualNoteEntity>> = db.wellnessDao().observeSpiritualNotes()

    suspend fun getProfileOnce(): UserProfileEntity =
        db.userProfileDao().getProfileOnce() ?: UserProfileEntity()

    suspend fun saveProfile(profile: UserProfileEntity) = db.userProfileDao().upsert(profile)

    suspend fun saveGoal(goal: GoalEntity): Long = db.goalDao().insertGoal(goal)
    suspend fun updateGoal(goal: GoalEntity) = db.goalDao().updateGoal(goal)
    suspend fun deleteGoal(goal: GoalEntity) = db.goalDao().deleteGoal(goal)
    suspend fun addGoalTask(task: GoalTaskEntity) = db.goalDao().insertTask(task)
    suspend fun updateGoalTask(task: GoalTaskEntity) = db.goalDao().updateTask(task)
    suspend fun deleteGoalTask(task: GoalTaskEntity) = db.goalDao().deleteTask(task)

    suspend fun saveHabit(habit: HabitEntity) = db.habitDao().insertHabit(habit)
    suspend fun deleteHabit(habit: HabitEntity) = db.habitDao().deleteHabit(habit)
    suspend fun toggleHabitLog(habitId: Long, epochDay: Long, completed: Boolean) {
        if (completed) {
            db.habitDao().upsertLog(HabitLogEntity(habitId, epochDay, true))
        } else {
            db.habitDao().deleteLog(habitId, epochDay)
        }
    }

    suspend fun saveActivity(activity: PlannerActivityEntity) = db.plannerDao().insert(activity)
    suspend fun updateActivity(activity: PlannerActivityEntity) = db.plannerDao().update(activity)
    suspend fun deleteActivity(activity: PlannerActivityEntity) = db.plannerDao().delete(activity)

    suspend fun saveJournal(entry: JournalEntryEntity) = db.journalDao().insert(entry)
    suspend fun updateJournal(entry: JournalEntryEntity) = db.journalDao().update(entry)
    suspend fun deleteJournal(entry: JournalEntryEntity) = db.journalDao().delete(entry)

    suspend fun saveWorkout(workout: WorkoutEntity) = db.healthDao().insertWorkout(workout)
    suspend fun deleteWorkout(workout: WorkoutEntity) = db.healthDao().deleteWorkout(workout)
    suspend fun saveDailyHealth(health: DailyHealthEntity) = db.healthDao().upsertDailyHealth(health)

    suspend fun saveSubject(subject: StudySubjectEntity) = db.learningDao().insertSubject(subject)
    suspend fun updateSubject(subject: StudySubjectEntity) = db.learningDao().updateSubject(subject)
    suspend fun deleteSubject(subject: StudySubjectEntity) = db.learningDao().deleteSubject(subject)
    suspend fun saveStudySession(session: StudySessionEntity) = db.learningDao().insertSession(session)
    suspend fun deleteStudySession(session: StudySessionEntity) = db.learningDao().deleteSession(session)

    suspend fun saveTransaction(tx: FinanceTransactionEntity) = db.financeDao().insertTransaction(tx)
    suspend fun deleteTransaction(tx: FinanceTransactionEntity) = db.financeDao().deleteTransaction(tx)
    suspend fun saveBudget(budget: FinanceBudgetEntity) = db.financeDao().upsertBudget(budget)
    suspend fun deleteBudget(budget: FinanceBudgetEntity) = db.financeDao().deleteBudget(budget)
    suspend fun saveSavingsGoal(goal: SavingsGoalEntity) = db.financeDao().insertSavings(goal)
    suspend fun updateSavingsGoal(goal: SavingsGoalEntity) = db.financeDao().updateSavings(goal)
    suspend fun deleteSavingsGoal(goal: SavingsGoalEntity) = db.financeDao().deleteSavings(goal)

    suspend fun saveMood(mood: MoodLogEntity) = db.wellnessDao().upsertMood(mood)
    suspend fun saveDevProgress(progress: DevTopicProgressEntity) = db.wellnessDao().upsertDevProgress(progress)
    suspend fun saveSpiritualNote(note: SpiritualNoteEntity) = db.wellnessDao().insertSpiritualNote(note)
    suspend fun deleteSpiritualNote(note: SpiritualNoteEntity) = db.wellnessDao().deleteSpiritualNote(note)

    suspend fun resetAllData() {
        backupManager.clearAllTables()
        db.userProfileDao().upsert(UserProfileEntity(hasEnteredApp = true, onboardingCompleted = true))
    }
}
