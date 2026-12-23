package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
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
import com.example.data.repository.ElevateRepository
import com.example.notifications.ReminderScheduler
import com.example.util.DateUtilsFr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppRoute {
    COVER,
    ONBOARDING,
    MAIN
}

enum class MainTab(val label: String) {
    HOME("Accueil"),
    GOALS("Objectifs"),
    HABITS("Habitudes"),
    JOURNAL("Journal"),
    PROFILE("Profil")
}

enum class SubModule(val title: String) {
    MORE("Tous les modules"),
    DEVELOPMENT("Développement"),
    PLANNER("Planificateur"),
    HEALTH("Santé & Sport"),
    LEARNING("Éducation"),
    FINANCE("Finances"),
    WELLNESS("Bien-être mental"),
    SPIRITUALITY("Spiritualité & Valeurs"),
    STATS("Statistiques"),
    REMINDERS("Rappels")
}

data class ElevateUiState(
    val isLoaded: Boolean = false,
    val profile: UserProfileEntity = UserProfileEntity(),
    val goals: List<GoalEntity> = emptyList(),
    val goalTasks: List<GoalTaskEntity> = emptyList(),
    val habits: List<HabitEntity> = emptyList(),
    val habitLogs: List<HabitLogEntity> = emptyList(),
    val plannerActivities: List<PlannerActivityEntity> = emptyList(),
    val journalEntries: List<JournalEntryEntity> = emptyList(),
    val workouts: List<WorkoutEntity> = emptyList(),
    val dailyHealth: List<DailyHealthEntity> = emptyList(),
    val studySubjects: List<StudySubjectEntity> = emptyList(),
    val studySessions: List<StudySessionEntity> = emptyList(),
    val transactions: List<FinanceTransactionEntity> = emptyList(),
    val budgets: List<FinanceBudgetEntity> = emptyList(),
    val savingsGoals: List<SavingsGoalEntity> = emptyList(),
    val moodLogs: List<MoodLogEntity> = emptyList(),
    val devProgress: List<DevTopicProgressEntity> = emptyList(),
    val spiritualNotes: List<SpiritualNoteEntity> = emptyList()
) {
    val today: Long get() = DateUtilsFr.todayEpochDay()

    val todayHabitsDone: Int
        get() {
            val ids = habits.map { it.id }.toSet()
            return habitLogs.count { it.epochDay == today && it.completed && it.habitId in ids }
        }

    val todayActivities: List<PlannerActivityEntity>
        get() = plannerActivities.filter { it.epochDay == today }.sortedBy { it.startMinute }

    val todayTasksDone: Int
        get() = todayActivities.count { it.isCompleted }

    val activeGoalsCount: Int
        get() = goals.count { !it.isCompleted }

    val dailyProgressFraction: Float
        get() {
            val total = habits.size + todayActivities.size
            if (total == 0) return 0f
            val done = todayHabitsDone + todayTasksDone
            return (done.toFloat() / total.toFloat()).coerceIn(0f, 1f)
        }

    val todayHealth: DailyHealthEntity
        get() = dailyHealth.firstOrNull { it.epochDay == today } ?: DailyHealthEntity(epochDay = today)

    val todayMood: MoodLogEntity?
        get() = moodLogs.firstOrNull { it.epochDay == today }

    fun habitStreak(habitId: Long): Int {
        val doneDays = habitLogs.filter { it.habitId == habitId && it.completed }.map { it.epochDay }.toSet()
        var cursor = today
        if (cursor !in doneDays) cursor -= 1
        var streak = 0
        while (cursor in doneDays) {
            streak++
            cursor--
        }
        return streak
    }

    fun isHabitDoneOn(habitId: Long, epochDay: Long): Boolean =
        habitLogs.any { it.habitId == habitId && it.epochDay == epochDay && it.completed }
}

class ElevateViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val repo = ElevateRepository(db)

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    private val _currentRoute = MutableStateFlow<AppRoute?>(null)
    val currentRoute: StateFlow<AppRoute?> = _currentRoute

    private val groupA = combine(
        repo.profile,
        repo.goals,
        repo.goalTasks,
        repo.habits,
        repo.habitLogs
    ) { profile, goals, tasks, habits, logs ->
        GroupA(profile, goals, tasks, habits, logs)
    }

    private val groupB = combine(
        repo.plannerActivities,
        repo.journalEntries,
        repo.workouts,
        repo.dailyHealth,
        repo.studySubjects
    ) { planner, journal, workouts, health, subjects ->
        GroupB(planner, journal, workouts, health, subjects)
    }

    private val groupC = combine(
        repo.studySessions,
        repo.transactions,
        repo.budgets,
        repo.savingsGoals,
        repo.moodLogs
    ) { sessions, txs, budgets, savings, moods ->
        GroupC(sessions, txs, budgets, savings, moods)
    }

    private val groupD = combine(
        repo.devProgress,
        repo.spiritualNotes
    ) { dev, spiritual ->
        GroupD(dev, spiritual)
    }

    val uiState: StateFlow<ElevateUiState> = combine(groupA, groupB, groupC, groupD) { a, b, c, d ->
        ElevateUiState(
            isLoaded = true,
            profile = a.profile ?: UserProfileEntity(),
            goals = a.goals,
            goalTasks = a.tasks,
            habits = a.habits,
            habitLogs = a.logs,
            plannerActivities = b.planner,
            journalEntries = b.journal,
            workouts = b.workouts,
            dailyHealth = b.health,
            studySubjects = b.subjects,
            studySessions = c.sessions,
            transactions = c.txs,
            budgets = c.budgets,
            savingsGoals = c.savings,
            moodLogs = c.moods,
            devProgress = d.dev,
            spiritualNotes = d.spiritual
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ElevateUiState()
    )

    init {
        viewModelScope.launch {
            val profile = repo.getProfileOnce()
            _currentRoute.value = if (profile.hasEnteredApp && profile.onboardingCompleted) {
                AppRoute.MAIN
            } else {
                AppRoute.COVER
            }
        }
    }

    fun startOnboarding() {
        _currentRoute.value = AppRoute.ONBOARDING
    }

    fun enterDirectlyFromCover() {
        viewModelScope.launch {
            val current = repo.getProfileOnce()
            repo.saveProfile(current.copy(hasEnteredApp = true, onboardingCompleted = true))
            _currentRoute.value = AppRoute.MAIN
        }
    }

    fun completeOnboarding(
        name: String,
        mainGoal: String,
        focusAreas: List<String>,
        wakeTime: String,
        sleepTime: String,
        dailyMinutes: Int,
        motivation: String
    ) {
        viewModelScope.launch {
            val current = repo.getProfileOnce()
            repo.saveProfile(
                current.copy(
                    name = name.trim(),
                    mainGoal = mainGoal.trim(),
                    focusAreasCsv = focusAreas.joinToString(","),
                    wakeTime = wakeTime.trim().ifEmpty { "07:00" },
                    sleepTime = sleepTime.trim().ifEmpty { "23:00" },
                    dailyMinutes = dailyMinutes,
                    motivation = motivation.trim(),
                    onboardingCompleted = true,
                    hasEnteredApp = true
                )
            )
            _currentRoute.value = AppRoute.MAIN
            _toastMessage.tryEmit("Bienvenue sur ELEVATE !")
        }
    }

    fun reopenCover() {
        _currentRoute.value = AppRoute.COVER
    }

    fun updateProfile(transform: (UserProfileEntity) -> UserProfileEntity, feedback: String? = null) {
        viewModelScope.launch {
            runCatching {
                val updated = transform(repo.getProfileOnce())
                repo.saveProfile(updated)
            }.onSuccess {
                feedback?.let { _toastMessage.tryEmit(it) }
            }.onFailure {
                _toastMessage.tryEmit("Impossible d'enregistrer les paramètres.")
            }
        }
    }

    fun toggleTheme() {
        updateProfile({ it.copy(darkTheme = !it.darkTheme) })
    }

    fun applyReminders(context: Context, enabled: Boolean, profile: UserProfileEntity) {
        viewModelScope.launch {
            repo.saveProfile(profile.copy(remindersEnabled = enabled))
            if (enabled) {
                ReminderScheduler.scheduleDailyReminder(context, 2001, profile.reminderHabitsTime, "Habitudes ELEVATE", "Prenez un moment pour valider vos habitudes.")
                ReminderScheduler.scheduleDailyReminder(context, 2002, profile.reminderTasksTime, "Priorités du jour", "Consultez votre planificateur quotidien.")
                ReminderScheduler.scheduleDailyReminder(context, 2003, profile.reminderStudyTime, "Session d'étude", "C'est l'heure de développer vos compétences.")
                ReminderScheduler.scheduleDailyReminder(context, 2004, profile.reminderWorkoutTime, "Séance sportive", "Prenez soin de votre énergie physique.")
                ReminderScheduler.scheduleDailyReminder(context, 2005, profile.reminderJournalTime, "Journal privé", "Notez vos leçons et gratitudes du jour.")
                ReminderScheduler.scheduleDailyReminder(context, 2006, profile.reminderBedtimeTime, "Heure du coucher", "Préparez une nuit réparatrice.")
                _toastMessage.tryEmit("Rappels quotidiens activés")
            } else {
                ReminderScheduler.cancelAll(context)
                _toastMessage.tryEmit("Rappels désactivés")
            }
        }
    }

    // Goals
    fun saveGoal(goal: GoalEntity) = launchSafe("Objectif enregistré") { repo.saveGoal(goal) }
    fun updateGoal(goal: GoalEntity) = launchSafe("Objectif mis à jour") { repo.updateGoal(goal) }
    fun deleteGoal(goal: GoalEntity) = launchSafe("Objectif supprimé") { repo.deleteGoal(goal) }
    fun addGoalTask(goalId: Long, title: String) = launchSafe {
        if (title.isNotBlank()) repo.addGoalTask(GoalTaskEntity(goalId = goalId, title = title.trim()))
    }
    fun toggleGoalTask(task: GoalTaskEntity) = launchSafe { repo.updateGoalTask(task.copy(isDone = !task.isDone)) }
    fun deleteGoalTask(task: GoalTaskEntity) = launchSafe { repo.deleteGoalTask(task) }

    // Habits
    fun saveHabit(title: String, category: String, frequency: String, targetDays: Int) =
        launchSafe("Habitude ajoutée") {
            repo.saveHabit(
                HabitEntity(
                    title = title.trim(),
                    category = category,
                    frequency = frequency,
                    targetDaysPerWeek = targetDays.coerceIn(1, 7)
                )
            )
        }
    fun deleteHabit(habit: HabitEntity) = launchSafe("Habitude supprimée") { repo.deleteHabit(habit) }
    fun toggleHabit(habitId: Long, epochDay: Long, done: Boolean) = launchSafe {
        repo.toggleHabitLog(habitId, epochDay, done)
    }

    // Planner
    fun saveActivity(activity: PlannerActivityEntity) = launchSafe("Activité planifiée") { repo.saveActivity(activity) }
    fun updateActivity(activity: PlannerActivityEntity) = launchSafe { repo.updateActivity(activity) }
    fun deleteActivity(activity: PlannerActivityEntity) = launchSafe("Activité supprimée") { repo.deleteActivity(activity) }

    // Journal
    fun saveJournal(entry: JournalEntryEntity) = launchSafe("Entrée enregistrée en local") {
        repo.saveJournal(entry.copy(updatedAt = System.currentTimeMillis()))
    }
    fun deleteJournal(entry: JournalEntryEntity) = launchSafe("Entrée supprimée") { repo.deleteJournal(entry) }

    // Health
    fun saveWorkout(workout: WorkoutEntity) = launchSafe("Séance ajoutée") { repo.saveWorkout(workout) }
    fun deleteWorkout(workout: WorkoutEntity) = launchSafe("Séance supprimée") { repo.deleteWorkout(workout) }
    fun updateTodayWater(delta: Int) = launchSafe {
        val current = uiState.value.todayHealth
        val next = (current.waterGlasses + delta).coerceIn(0, 20)
        repo.saveDailyHealth(current.copy(waterGlasses = next))
    }
    fun updateTodaySleep(hours: Double) = launchSafe("Sommeil enregistré") {
        val current = uiState.value.todayHealth
        repo.saveDailyHealth(current.copy(sleepHours = hours.coerceIn(0.0, 24.0)))
    }

    // Learning
    fun saveSubject(subject: StudySubjectEntity) = launchSafe("Matière enregistrée") { repo.saveSubject(subject) }
    fun updateSubject(subject: StudySubjectEntity) = launchSafe { repo.updateSubject(subject) }
    fun deleteSubject(subject: StudySubjectEntity) = launchSafe("Matière supprimée") { repo.deleteSubject(subject) }
    fun saveStudySession(session: StudySessionEntity) = launchSafe("Session enregistrée") { repo.saveStudySession(session) }
    fun deleteStudySession(session: StudySessionEntity) = launchSafe("Session supprimée") { repo.deleteStudySession(session) }

    // Finance
    fun saveTransaction(tx: FinanceTransactionEntity) = launchSafe("Transaction enregistrée") { repo.saveTransaction(tx) }
    fun deleteTransaction(tx: FinanceTransactionEntity) = launchSafe("Transaction supprimée") { repo.deleteTransaction(tx) }
    fun saveBudget(category: String, limit: Double) = launchSafe("Budget défini") {
        repo.saveBudget(FinanceBudgetEntity(category, limit.coerceAtLeast(0.0)))
    }
    fun saveSavingsGoal(goal: SavingsGoalEntity) = launchSafe("Objectif d'épargne enregistré") { repo.saveSavingsGoal(goal) }
    fun updateSavingsGoal(goal: SavingsGoalEntity) = launchSafe { repo.updateSavingsGoal(goal) }
    fun deleteSavingsGoal(goal: SavingsGoalEntity) = launchSafe("Objectif d'épargne supprimé") { repo.deleteSavingsGoal(goal) }

    // Wellness / Dev / Spirituality
    fun saveMood(moodScore: Int, stressLevel: Int, note: String) = launchSafe("Humeur enregistrée") {
        repo.saveMood(
            MoodLogEntity(
                epochDay = DateUtilsFr.todayEpochDay(),
                moodScore = moodScore.coerceIn(1, 5),
                stressLevel = stressLevel.coerceIn(1, 5),
                note = note.trim()
            )
        )
    }

    fun toggleDevLesson(topicId: String, lessonId: String) = launchSafe {
        val current = uiState.value.devProgress.firstOrNull { it.topicId == topicId }
            ?: DevTopicProgressEntity(topicId = topicId)
        val set = current.completedLessonsCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
        if (!set.add(lessonId)) set.remove(lessonId)
        repo.saveDevProgress(current.copy(completedLessonsCsv = set.joinToString(",")))
    }

    fun markDevExerciseDone(topicId: String) = launchSafe("Exercice du jour validé !") {
        val current = uiState.value.devProgress.firstOrNull { it.topicId == topicId }
            ?: DevTopicProgressEntity(topicId = topicId)
        repo.saveDevProgress(current.copy(lastExerciseEpochDay = DateUtilsFr.todayEpochDay()))
    }

    fun saveDevReflection(topicId: String, note: String) = launchSafe("Réflexion sauvegardée") {
        val current = uiState.value.devProgress.firstOrNull { it.topicId == topicId }
            ?: DevTopicProgressEntity(topicId = topicId)
        repo.saveDevProgress(current.copy(reflectionNote = note.trim()))
    }

    fun saveSpiritualNote(note: SpiritualNoteEntity) = launchSafe("Note enregistrée") { repo.saveSpiritualNote(note) }
    fun deleteSpiritualNote(note: SpiritualNoteEntity) = launchSafe("Note supprimée") { repo.deleteSpiritualNote(note) }

    // Backup & Restore
    fun exportJsonToUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val json = repo.backupManager.exportToJson()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Impossible d'ouvrir le fichier cible.")
                }
            }.onSuccess {
                _toastMessage.tryEmit("Sauvegarde JSON exportée avec succès")
            }.onFailure {
                _toastMessage.tryEmit("Échec de l'export : ${it.message ?: "erreur inconnue"}")
            }
        }
    }

    fun importJsonFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val text = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                        ?: error("Impossible de lire le fichier.")
                }
                repo.backupManager.importFromJson(text).getOrThrow()
            }.onSuccess {
                _toastMessage.tryEmit("Données restaurées avec succès")
            }.onFailure {
                _toastMessage.tryEmit("Import invalide : ${it.message ?: "fichier corrompu"}")
            }
        }
    }

    fun resetAllData() = launchSafe("Toutes les données ont été réinitialisées") {
        repo.resetAllData()
    }

    private fun launchSafe(successMsg: String? = null, block: suspend () -> Unit) {
        viewModelScope.launch {
            runCatching { block() }
                .onSuccess { successMsg?.let { _toastMessage.tryEmit(it) } }
                .onFailure { _toastMessage.tryEmit("Erreur lors de la sauvegarde locale.") }
        }
    }

    private data class GroupA(
        val profile: UserProfileEntity?,
        val goals: List<GoalEntity>,
        val tasks: List<GoalTaskEntity>,
        val habits: List<HabitEntity>,
        val logs: List<HabitLogEntity>
    )
    private data class GroupB(
        val planner: List<PlannerActivityEntity>,
        val journal: List<JournalEntryEntity>,
        val workouts: List<WorkoutEntity>,
        val health: List<DailyHealthEntity>,
        val subjects: List<StudySubjectEntity>
    )
    private data class GroupC(
        val sessions: List<StudySessionEntity>,
        val txs: List<FinanceTransactionEntity>,
        val budgets: List<FinanceBudgetEntity>,
        val savings: List<SavingsGoalEntity>,
        val moods: List<MoodLogEntity>
    )
    private data class GroupD(
        val dev: List<DevTopicProgressEntity>,
        val spiritual: List<SpiritualNoteEntity>
    )
}
