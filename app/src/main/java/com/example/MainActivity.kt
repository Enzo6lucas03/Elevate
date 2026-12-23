package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.intro.CoverScreen
import com.example.ui.screens.intro.OnboardingScreen
import com.example.ui.screens.main.GoalsScreen
import com.example.ui.screens.main.HabitsScreen
import com.example.ui.screens.main.HomeScreen
import com.example.ui.screens.main.JournalScreen
import com.example.ui.screens.main.MoreHubScreen
import com.example.ui.screens.main.ProfileScreen
import com.example.ui.screens.modules.DevModuleScreen
import com.example.ui.screens.modules.FinanceScreen
import com.example.ui.screens.modules.HealthScreen
import com.example.ui.screens.modules.LearningScreen
import com.example.ui.screens.modules.MentalWellnessScreen
import com.example.ui.screens.modules.PlannerScreen
import com.example.ui.screens.modules.RemindersScreen
import com.example.ui.screens.modules.SpiritualityScreen
import com.example.ui.screens.modules.StatsScreen
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevateTheme
import com.example.ui.theme.ElevateThemeExtras
import com.example.ui.viewmodel.AppRoute
import com.example.ui.viewmodel.ElevateViewModel
import com.example.ui.viewmodel.MainTab
import com.example.ui.viewmodel.SubModule

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: ElevateViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val route by viewModel.currentRoute.collectAsStateWithLifecycle()

            ElevateTheme(darkTheme = state.profile.darkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (!state.isLoaded || route == null) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = ElectricBlue)
                        }
                    } else {
                        Crossfade(
                            targetState = route!!,
                            animationSpec = tween(350),
                            label = "root_route"
                        ) { currentRoute ->
                            when (currentRoute) {
                                AppRoute.COVER -> CoverScreen(
                                    onStartJourney = { viewModel.startOnboarding() },
                                    onContinueExisting = { viewModel.enterDirectlyFromCover() }
                                )

                                AppRoute.ONBOARDING -> OnboardingScreen(
                                    onComplete = { name, goal, areas, wake, sleep, minutes, motiv ->
                                        viewModel.completeOnboarding(name, goal, areas, wake, sleep, minutes, motiv)
                                    }
                                )

                                AppRoute.MAIN -> ElevateMainHost(
                                    viewModel = viewModel,
                                    state = state
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ElevateMainHost(
    viewModel: ElevateViewModel,
    state: com.example.ui.viewmodel.ElevateUiState
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var activeModule by remember { mutableStateOf<SubModule?>(null) }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    BackHandler(enabled = activeModule != null) {
        activeModule = if (activeModule != SubModule.MORE) null else null
    }

    val extra = ElevateThemeExtras.colors

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.statusBars,
        bottomBar = {
            if (activeModule == null) {
                NavigationBar(
                    containerColor = extra.cardSurface,
                    tonalElevation = 4.dp,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    MainTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        val icon = when (tab) {
                            MainTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
                            MainTab.GOALS -> if (selected) Icons.Rounded.Flag else Icons.Outlined.Flag
                            MainTab.HABITS -> if (selected) Icons.Rounded.Repeat else Icons.Outlined.Repeat
                            MainTab.JOURNAL -> if (selected) Icons.Rounded.Book else Icons.Outlined.Book
                            MainTab.PROFILE -> if (selected) Icons.Rounded.Person else Icons.Outlined.Person
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            icon = { Icon(icon, contentDescription = tab.label) },
                            label = { Text(tab.label, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ElectricBlue,
                                selectedTextColor = ElectricBlue,
                                indicatorColor = ElectricBlue.copy(alpha = 0.16f),
                                unselectedIconColor = extra.subtleText,
                                unselectedTextColor = extra.subtleText
                            ),
                            modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .then(
                    if (activeModule != null) Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    else Modifier
                )
        ) {
            val module = activeModule
            if (module != null) {
                when (module) {
                    SubModule.MORE -> MoreHubScreen(
                        spiritualityEnabled = state.profile.spiritualityEnabled,
                        onBack = { activeModule = null },
                        onOpenModule = { activeModule = it }
                    )

                    SubModule.DEVELOPMENT -> DevModuleScreen(
                        state = state,
                        onBack = { activeModule = null },
                        onToggleLesson = { t, l -> viewModel.toggleDevLesson(t, l) },
                        onMarkExerciseDone = { t -> viewModel.markDevExerciseDone(t) },
                        onSaveReflection = { t, note -> viewModel.saveDevReflection(t, note) }
                    )

                    SubModule.PLANNER -> PlannerScreen(
                        state = state,
                        onBack = { activeModule = null },
                        onSaveActivity = { viewModel.saveActivity(it) },
                        onUpdateActivity = { viewModel.updateActivity(it) },
                        onDeleteActivity = { viewModel.deleteActivity(it) }
                    )

                    SubModule.HEALTH -> HealthScreen(
                        state = state,
                        onBack = { activeModule = null },
                        onUpdateWater = { viewModel.updateTodayWater(it) },
                        onUpdateSleep = { viewModel.updateTodaySleep(it) },
                        onSaveWorkout = { viewModel.saveWorkout(it) },
                        onDeleteWorkout = { viewModel.deleteWorkout(it) }
                    )

                    SubModule.LEARNING -> LearningScreen(
                        state = state,
                        onBack = { activeModule = null },
                        onSaveSubject = { viewModel.saveSubject(it) },
                        onUpdateSubject = { viewModel.updateSubject(it) },
                        onDeleteSubject = { viewModel.deleteSubject(it) },
                        onSaveSession = { viewModel.saveStudySession(it) },
                        onDeleteSession = { viewModel.deleteStudySession(it) }
                    )

                    SubModule.FINANCE -> FinanceScreen(
                        state = state,
                        onBack = { activeModule = null },
                        onSaveTransaction = { viewModel.saveTransaction(it) },
                        onDeleteTransaction = { viewModel.deleteTransaction(it) },
                        onSaveBudget = { c, l -> viewModel.saveBudget(c, l) },
                        onSaveSavingsGoal = { viewModel.saveSavingsGoal(it) },
                        onUpdateSavingsGoal = { viewModel.updateSavingsGoal(it) },
                        onDeleteSavingsGoal = { viewModel.deleteSavingsGoal(it) }
                    )

                    SubModule.WELLNESS -> MentalWellnessScreen(
                        state = state,
                        onBack = { activeModule = null },
                        onSaveMood = { m, s, n -> viewModel.saveMood(m, s, n) }
                    )

                    SubModule.SPIRITUALITY -> SpiritualityScreen(
                        state = state,
                        onBack = { activeModule = null },
                        onSaveNote = { viewModel.saveSpiritualNote(it) },
                        onDeleteNote = { viewModel.deleteSpiritualNote(it) }
                    )

                    SubModule.STATS -> StatsScreen(
                        state = state,
                        onBack = { activeModule = null }
                    )

                    SubModule.REMINDERS -> RemindersScreen(
                        state = state,
                        onBack = { activeModule = null },
                        onApplyReminders = { enabled, profile -> viewModel.applyReminders(context, enabled, profile) }
                    )
                }
            } else {
                when (currentTab) {
                    MainTab.HOME -> HomeScreen(
                        state = state,
                        onToggleTheme = { viewModel.toggleTheme() },
                        onOpenTab = { currentTab = it },
                        onOpenModule = { activeModule = it },
                        onToggleHabit = { id, done -> viewModel.toggleHabit(id, state.today, done) },
                        onToggleActivity = { id, done ->
                            state.plannerActivities.firstOrNull { it.id == id }?.let {
                                viewModel.updateActivity(it.copy(isCompleted = done))
                            }
                        }
                    )

                    MainTab.GOALS -> GoalsScreen(
                        state = state,
                        onSaveGoal = { viewModel.saveGoal(it) },
                        onUpdateGoal = { viewModel.updateGoal(it) },
                        onDeleteGoal = { viewModel.deleteGoal(it) },
                        onAddTask = { gId, title -> viewModel.addGoalTask(gId, title) },
                        onToggleTask = { viewModel.toggleGoalTask(it) },
                        onDeleteTask = { viewModel.deleteGoalTask(it) }
                    )

                    MainTab.HABITS -> HabitsScreen(
                        state = state,
                        onAddHabit = { t, c, f, d -> viewModel.saveHabit(t, c, f, d) },
                        onDeleteHabit = { viewModel.deleteHabit(it) },
                        onToggleHabit = { id, day, done -> viewModel.toggleHabit(id, day, done) }
                    )

                    MainTab.JOURNAL -> JournalScreen(
                        state = state,
                        onSaveEntry = { viewModel.saveJournal(it) },
                        onDeleteEntry = { viewModel.deleteJournal(it) }
                    )

                    MainTab.PROFILE -> ProfileScreen(
                        state = state,
                        onSaveProfile = { updated -> viewModel.updateProfile({ updated }, "Profil enregistré") },
                        onToggleTheme = { viewModel.toggleTheme() },
                        onOpenModule = { activeModule = it },
                        onReopenCover = { viewModel.reopenCover() },
                        onExportJson = { uri -> viewModel.exportJsonToUri(context, uri) },
                        onImportJson = { uri -> viewModel.importJsonFromUri(context, uri) },
                        onResetAllData = { viewModel.resetAllData() }
                    )
                }
            }
        }
    }
}
