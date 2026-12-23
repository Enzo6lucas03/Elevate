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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class JsonBackupManager(private val db: AppDatabase) {

    suspend fun exportToJson(): String = withContext(Dispatchers.IO) {
        val root = JSONObject()
        root.put("app", "ELEVATE")
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())

        db.userProfileDao().getProfileOnce()?.let { p ->
            root.put("profile", JSONObject().apply {
                put("name", p.name)
                put("mainGoal", p.mainGoal)
                put("focusAreasCsv", p.focusAreasCsv)
                put("wakeTime", p.wakeTime)
                put("sleepTime", p.sleepTime)
                put("dailyMinutes", p.dailyMinutes)
                put("motivation", p.motivation)
                put("darkTheme", p.darkTheme)
                put("spiritualityEnabled", p.spiritualityEnabled)
                put("remindersEnabled", p.remindersEnabled)
                put("reminderHabitsTime", p.reminderHabitsTime)
                put("reminderTasksTime", p.reminderTasksTime)
                put("reminderStudyTime", p.reminderStudyTime)
                put("reminderWorkoutTime", p.reminderWorkoutTime)
                put("reminderJournalTime", p.reminderJournalTime)
                put("reminderBedtimeTime", p.reminderBedtimeTime)
                put("onboardingCompleted", p.onboardingCompleted)
                put("hasEnteredApp", p.hasEnteredApp)
            })
        }

        root.put("goals", JSONArray().apply {
            db.goalDao().getAllOnce().forEach { g ->
                put(JSONObject().apply {
                    put("id", g.id)
                    put("title", g.title)
                    put("description", g.description)
                    put("category", g.category)
                    put("horizon", g.horizon)
                    put("priority", g.priority)
                    if (g.deadlineEpochDay != null) put("deadlineEpochDay", g.deadlineEpochDay)
                    put("isCompleted", g.isCompleted)
                    put("createdAt", g.createdAt)
                })
            }
        })

        root.put("goalTasks", JSONArray().apply {
            db.goalDao().getAllTasksOnce().forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id)
                    put("goalId", t.goalId)
                    put("title", t.title)
                    put("isDone", t.isDone)
                })
            }
        })

        root.put("habits", JSONArray().apply {
            db.habitDao().getAllHabitsOnce().forEach { h ->
                put(JSONObject().apply {
                    put("id", h.id)
                    put("title", h.title)
                    put("category", h.category)
                    put("frequency", h.frequency)
                    put("targetDaysPerWeek", h.targetDaysPerWeek)
                    put("createdAt", h.createdAt)
                    put("isArchived", h.isArchived)
                })
            }
        })

        root.put("habitLogs", JSONArray().apply {
            db.habitDao().getAllLogsOnce().forEach { l ->
                put(JSONObject().apply {
                    put("habitId", l.habitId)
                    put("epochDay", l.epochDay)
                    put("completed", l.completed)
                })
            }
        })

        root.put("planner", JSONArray().apply {
            db.plannerDao().getAllOnce().forEach { a ->
                put(JSONObject().apply {
                    put("id", a.id)
                    put("title", a.title)
                    put("description", a.description)
                    put("epochDay", a.epochDay)
                    put("startMinute", a.startMinute)
                    put("endMinute", a.endMinute)
                    put("routine", a.routine)
                    put("priority", a.priority)
                    put("isCompleted", a.isCompleted)
                })
            }
        })

        root.put("journal", JSONArray().apply {
            db.journalDao().getAllOnce().forEach { j ->
                put(JSONObject().apply {
                    put("id", j.id)
                    put("epochDay", j.epochDay)
                    put("type", j.type)
                    put("mood", j.mood)
                    put("title", j.title)
                    put("content", j.content)
                    put("learnedToday", j.learnedToday)
                    put("doBetter", j.doBetter)
                    put("gratefulFor", j.gratefulFor)
                    put("priorityTomorrow", j.priorityTomorrow)
                    put("updatedAt", j.updatedAt)
                })
            }
        })

        root.put("workouts", JSONArray().apply {
            db.healthDao().getAllWorkoutsOnce().forEach { w ->
                put(JSONObject().apply {
                    put("id", w.id)
                    put("title", w.title)
                    put("type", w.type)
                    put("durationMinutes", w.durationMinutes)
                    put("distanceKm", w.distanceKm)
                    put("epochDay", w.epochDay)
                    put("notes", w.notes)
                })
            }
        })

        root.put("dailyHealth", JSONArray().apply {
            db.healthDao().getAllDailyHealthOnce().forEach { h ->
                put(JSONObject().apply {
                    put("epochDay", h.epochDay)
                    put("waterGlasses", h.waterGlasses)
                    put("waterTarget", h.waterTarget)
                    put("sleepHours", h.sleepHours)
                    put("stepsNote", h.stepsNote)
                })
            }
        })

        root.put("studySubjects", JSONArray().apply {
            db.learningDao().getAllSubjectsOnce().forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id)
                    put("name", s.name)
                    put("targetHours", s.targetHours)
                    put("completedLessons", s.completedLessons)
                    put("totalLessons", s.totalLessons)
                    put("notes", s.notes)
                })
            }
        })

        root.put("studySessions", JSONArray().apply {
            db.learningDao().getAllSessionsOnce().forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id)
                    if (s.subjectId != null) put("subjectId", s.subjectId)
                    put("title", s.title)
                    put("durationMinutes", s.durationMinutes)
                    put("pagesRead", s.pagesRead)
                    put("epochDay", s.epochDay)
                    put("notes", s.notes)
                })
            }
        })

        root.put("transactions", JSONArray().apply {
            db.financeDao().getAllTransactionsOnce().forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id)
                    put("title", t.title)
                    put("amount", t.amount)
                    put("isIncome", t.isIncome)
                    put("category", t.category)
                    put("epochDay", t.epochDay)
                    put("notes", t.notes)
                })
            }
        })

        root.put("budgets", JSONArray().apply {
            db.financeDao().getAllBudgetsOnce().forEach { b ->
                put(JSONObject().apply {
                    put("category", b.category)
                    put("monthlyLimit", b.monthlyLimit)
                })
            }
        })

        root.put("savings", JSONArray().apply {
            db.financeDao().getAllSavingsOnce().forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id)
                    put("title", s.title)
                    put("targetAmount", s.targetAmount)
                    put("currentAmount", s.currentAmount)
                })
            }
        })

        root.put("moods", JSONArray().apply {
            db.wellnessDao().getAllMoodsOnce().forEach { m ->
                put(JSONObject().apply {
                    put("epochDay", m.epochDay)
                    put("moodScore", m.moodScore)
                    put("stressLevel", m.stressLevel)
                    put("note", m.note)
                })
            }
        })

        root.put("devProgress", JSONArray().apply {
            db.wellnessDao().getAllDevProgressOnce().forEach { d ->
                put(JSONObject().apply {
                    put("topicId", d.topicId)
                    put("completedLessonsCsv", d.completedLessonsCsv)
                    put("lastExerciseEpochDay", d.lastExerciseEpochDay)
                    put("reflectionNote", d.reflectionNote)
                })
            }
        })

        root.put("spiritualNotes", JSONArray().apply {
            db.wellnessDao().getAllSpiritualNotesOnce().forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id)
                    put("epochDay", s.epochDay)
                    put("category", s.category)
                    put("title", s.title)
                    put("content", s.content)
                })
            }
        })

        root.toString(2)
    }

    suspend fun importFromJson(rawJson: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val root = JSONObject(rawJson)
            require(root.optString("app") == "ELEVATE") {
                "Ce fichier ne correspond pas à une sauvegarde ELEVATE valide."
            }

            // Clear existing records before restoring to preserve referential integrity
            clearAllTables()

            root.optJSONObject("profile")?.let { p ->
                db.userProfileDao().upsert(
                    UserProfileEntity(
                        id = 1,
                        name = p.optString("name"),
                        mainGoal = p.optString("mainGoal"),
                        focusAreasCsv = p.optString("focusAreasCsv"),
                        wakeTime = p.optString("wakeTime", "07:00"),
                        sleepTime = p.optString("sleepTime", "23:00"),
                        dailyMinutes = p.optInt("dailyMinutes", 30),
                        motivation = p.optString("motivation"),
                        darkTheme = p.optBoolean("darkTheme", true),
                        spiritualityEnabled = p.optBoolean("spiritualityEnabled", true),
                        remindersEnabled = p.optBoolean("remindersEnabled", false),
                        reminderHabitsTime = p.optString("reminderHabitsTime", "08:00"),
                        reminderTasksTime = p.optString("reminderTasksTime", "09:00"),
                        reminderStudyTime = p.optString("reminderStudyTime", "17:00"),
                        reminderWorkoutTime = p.optString("reminderWorkoutTime", "18:30"),
                        reminderJournalTime = p.optString("reminderJournalTime", "21:30"),
                        reminderBedtimeTime = p.optString("reminderBedtimeTime", "22:30"),
                        onboardingCompleted = p.optBoolean("onboardingCompleted", true),
                        hasEnteredApp = p.optBoolean("hasEnteredApp", true)
                    )
                )
            }

            root.optJSONArray("goals")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.goalDao().insertGoal(
                        GoalEntity(
                            id = o.optLong("id", 0),
                            title = o.optString("title"),
                            description = o.optString("description"),
                            category = o.optString("category", "Personnel"),
                            horizon = o.optString("horizon", "Mensuel"),
                            priority = o.optString("priority", "Moyenne"),
                            deadlineEpochDay = if (o.has("deadlineEpochDay")) o.optLong("deadlineEpochDay") else null,
                            isCompleted = o.optBoolean("isCompleted", false),
                            createdAt = o.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }
            }

            root.optJSONArray("goalTasks")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.goalDao().insertTask(
                        GoalTaskEntity(
                            id = o.optLong("id", 0),
                            goalId = o.getLong("goalId"),
                            title = o.optString("title"),
                            isDone = o.optBoolean("isDone", false)
                        )
                    )
                }
            }

            root.optJSONArray("habits")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.habitDao().insertHabit(
                        HabitEntity(
                            id = o.optLong("id", 0),
                            title = o.optString("title"),
                            category = o.optString("category", "Discipline"),
                            frequency = o.optString("frequency", "Quotidien"),
                            targetDaysPerWeek = o.optInt("targetDaysPerWeek", 7),
                            createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                            isArchived = o.optBoolean("isArchived", false)
                        )
                    )
                }
            }

            root.optJSONArray("habitLogs")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.habitDao().upsertLog(
                        HabitLogEntity(
                            habitId = o.getLong("habitId"),
                            epochDay = o.getLong("epochDay"),
                            completed = o.optBoolean("completed", true)
                        )
                    )
                }
            }

            root.optJSONArray("planner")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.plannerDao().insert(
                        PlannerActivityEntity(
                            id = o.optLong("id", 0),
                            title = o.optString("title"),
                            description = o.optString("description"),
                            epochDay = o.getLong("epochDay"),
                            startMinute = o.optInt("startMinute", 480),
                            endMinute = o.optInt("endMinute", 540),
                            routine = o.optString("routine", "Matin"),
                            priority = o.optString("priority", "Moyenne"),
                            isCompleted = o.optBoolean("isCompleted", false)
                        )
                    )
                }
            }

            root.optJSONArray("journal")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.journalDao().insert(
                        JournalEntryEntity(
                            id = o.optLong("id", 0),
                            epochDay = o.getLong("epochDay"),
                            type = o.optString("type", "Journal"),
                            mood = o.optInt("mood", 3),
                            title = o.optString("title"),
                            content = o.optString("content"),
                            learnedToday = o.optString("learnedToday"),
                            doBetter = o.optString("doBetter"),
                            gratefulFor = o.optString("gratefulFor"),
                            priorityTomorrow = o.optString("priorityTomorrow"),
                            updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                        )
                    )
                }
            }

            root.optJSONArray("workouts")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.healthDao().insertWorkout(
                        WorkoutEntity(
                            id = o.optLong("id", 0),
                            title = o.optString("title"),
                            type = o.optString("type", "Musculation"),
                            durationMinutes = o.optInt("durationMinutes", 30),
                            distanceKm = o.optDouble("distanceKm", 0.0),
                            epochDay = o.getLong("epochDay"),
                            notes = o.optString("notes")
                        )
                    )
                }
            }

            root.optJSONArray("dailyHealth")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.healthDao().upsertDailyHealth(
                        DailyHealthEntity(
                            epochDay = o.getLong("epochDay"),
                            waterGlasses = o.optInt("waterGlasses", 0),
                            waterTarget = o.optInt("waterTarget", 8),
                            sleepHours = o.optDouble("sleepHours", 0.0),
                            stepsNote = o.optInt("stepsNote", 0)
                        )
                    )
                }
            }

            root.optJSONArray("studySubjects")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.learningDao().insertSubject(
                        StudySubjectEntity(
                            id = o.optLong("id", 0),
                            name = o.optString("name"),
                            targetHours = o.optDouble("targetHours", 10.0),
                            completedLessons = o.optInt("completedLessons", 0),
                            totalLessons = o.optInt("totalLessons", 10),
                            notes = o.optString("notes")
                        )
                    )
                }
            }

            root.optJSONArray("studySessions")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.learningDao().insertSession(
                        StudySessionEntity(
                            id = o.optLong("id", 0),
                            subjectId = if (o.has("subjectId")) o.optLong("subjectId") else null,
                            title = o.optString("title"),
                            durationMinutes = o.optInt("durationMinutes", 25),
                            pagesRead = o.optInt("pagesRead", 0),
                            epochDay = o.getLong("epochDay"),
                            notes = o.optString("notes")
                        )
                    )
                }
            }

            root.optJSONArray("transactions")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.financeDao().insertTransaction(
                        FinanceTransactionEntity(
                            id = o.optLong("id", 0),
                            title = o.optString("title"),
                            amount = o.optDouble("amount", 0.0),
                            isIncome = o.optBoolean("isIncome", false),
                            category = o.optString("category", "Autre"),
                            epochDay = o.getLong("epochDay"),
                            notes = o.optString("notes")
                        )
                    )
                }
            }

            root.optJSONArray("budgets")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.financeDao().upsertBudget(
                        FinanceBudgetEntity(
                            category = o.getString("category"),
                            monthlyLimit = o.optDouble("monthlyLimit", 0.0)
                        )
                    )
                }
            }

            root.optJSONArray("savings")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.financeDao().insertSavings(
                        SavingsGoalEntity(
                            id = o.optLong("id", 0),
                            title = o.optString("title"),
                            targetAmount = o.optDouble("targetAmount", 0.0),
                            currentAmount = o.optDouble("currentAmount", 0.0)
                        )
                    )
                }
            }

            root.optJSONArray("moods")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.wellnessDao().upsertMood(
                        MoodLogEntity(
                            epochDay = o.getLong("epochDay"),
                            moodScore = o.optInt("moodScore", 3),
                            stressLevel = o.optInt("stressLevel", 3),
                            note = o.optString("note")
                        )
                    )
                }
            }

            root.optJSONArray("devProgress")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.wellnessDao().upsertDevProgress(
                        DevTopicProgressEntity(
                            topicId = o.getString("topicId"),
                            completedLessonsCsv = o.optString("completedLessonsCsv"),
                            lastExerciseEpochDay = o.optLong("lastExerciseEpochDay", -1L),
                            reflectionNote = o.optString("reflectionNote")
                        )
                    )
                }
            }

            root.optJSONArray("spiritualNotes")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.wellnessDao().insertSpiritualNote(
                        SpiritualNoteEntity(
                            id = o.optLong("id", 0),
                            epochDay = o.getLong("epochDay"),
                            category = o.optString("category", "Réflexion"),
                            title = o.optString("title"),
                            content = o.optString("content")
                        )
                    )
                }
            }
            Unit
        }
    }

    suspend fun clearAllTables() = withContext(Dispatchers.IO) {
        db.goalDao().clearGoalTasks()
        db.goalDao().clearGoals()
        db.habitDao().clearLogs()
        db.habitDao().clearHabits()
        db.plannerDao().clear()
        db.journalDao().clear()
        db.healthDao().clearWorkouts()
        db.healthDao().clearDailyHealth()
        db.learningDao().clearSessions()
        db.learningDao().clearSubjects()
        db.financeDao().clearTransactions()
        db.financeDao().clearBudgets()
        db.financeDao().clearSavings()
        db.wellnessDao().clearMoods()
        db.wellnessDao().clearDevProgress()
        db.wellnessDao().clearSpiritualNotes()
    }
}
