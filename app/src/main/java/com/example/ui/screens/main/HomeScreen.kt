package com.example.ui.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.repository.ElevateCatalogs
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.ElevateCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.MetricPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.SimpleBarChart
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevatePurple
import com.example.ui.theme.ElevateThemeExtras
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.ElevateUiState
import com.example.ui.viewmodel.MainTab
import com.example.ui.viewmodel.SubModule
import com.example.util.DateUtilsFr

private data class QuickModuleTile(
    val module: SubModule,
    val label: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
fun HomeScreen(
    state: ElevateUiState,
    onToggleTheme: () -> Unit,
    onOpenTab: (MainTab) -> Unit,
    onOpenModule: (SubModule) -> Unit,
    onToggleHabit: (Long, Boolean) -> Unit,
    onToggleActivity: (Long, Boolean) -> Unit
) {
    val extra = ElevateThemeExtras.colors
    val today = state.today
    val greeting = DateUtilsFr.greetingByHour()
    val name = state.profile.name.ifBlank { "Champion" }
    val dailyQuote = ElevateCatalogs.dailyQuotes[(today % ElevateCatalogs.dailyQuotes.size).toInt().let { if (it < 0) -it else it }]
    val last7 = DateUtilsFr.lastDays(7, today)

    val weekCompletionValues = last7.map { day ->
        if (state.habits.isEmpty()) 0f
        else {
            val done = state.habits.count { state.isHabitDoneOn(it.id, day) }
            (done.toFloat() / state.habits.size.toFloat()) * 100f
        }
    }

    val quickModules = buildList {
        add(QuickModuleTile(SubModule.DEVELOPMENT, "Croissance", Icons.Rounded.Psychology, ElectricBlue))
        add(QuickModuleTile(SubModule.PLANNER, "Agenda", Icons.Rounded.CalendarMonth, ElevatePurple))
        add(QuickModuleTile(SubModule.HEALTH, "Santé", Icons.Rounded.FitnessCenter, SuccessGreen))
        add(QuickModuleTile(SubModule.LEARNING, "Étude", Icons.Rounded.MenuBook, ElectricBlue))
        add(QuickModuleTile(SubModule.FINANCE, "Finances", Icons.Rounded.AccountBalanceWallet, SuccessGreen))
        add(QuickModuleTile(SubModule.WELLNESS, "Mental", Icons.Rounded.SelfImprovement, ElevatePurple))
        if (state.profile.spiritualityEnabled) {
            add(QuickModuleTile(SubModule.SPIRITUALITY, "Valeurs", Icons.Rounded.AutoAwesome, ElectricBlue))
        }
        add(QuickModuleTile(SubModule.STATS, "Stats", Icons.Rounded.Analytics, ElevatePurple))
        add(QuickModuleTile(SubModule.REMINDERS, "Rappels", Icons.Rounded.NotificationsActive, ElectricBlue))
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$greeting, $name",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = DateUtilsFr.formatFullDate(today),
                        style = MaterialTheme.typography.bodyMedium,
                        color = extra.subtleText
                    )
                    Text(
                        text = "Enzo vous souhaite la bienvenue.",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = ElectricBlue
                    )
                }
                Row {
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.testTag("home_theme_toggle")
                    ) {
                        Icon(
                            imageVector = if (extra.isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "Changer le thème",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    IconButton(
                        onClick = { onOpenModule(SubModule.MORE) },
                        modifier = Modifier.testTag("home_more_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GridView,
                            contentDescription = "Tous les modules",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }
        }

        // Hero Progress Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.Transparent,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    ElectricBlue.copy(alpha = if (extra.isDark) 0.24f else 0.14f),
                                    ElevatePurple.copy(alpha = if (extra.isDark) 0.22f else 0.12f)
                                )
                            ),
                            RoundedCornerShape(24.dp)
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CircularProgressRing(
                                progress = state.dailyProgressFraction,
                                size = 94.dp,
                                strokeWidth = 10.dp,
                                subLabel = "Aujourd'hui"
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (state.profile.mainGoal.isNotBlank()) state.profile.mainGoal else "Cap sur votre progression",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "« $dailyQuote »",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = extra.subtleText,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        GradientPrimaryButton(
                            text = "Démarrer ma journée",
                            onClick = { onOpenModule(SubModule.PLANNER) },
                            icon = Icons.Rounded.PlayArrow,
                            testTag = "home_start_day_button"
                        )
                    }
                }
            }
        }

        // KPI Pills
        item {
            val pendingTasks = (state.todayActivities.size - state.todayTasksDone).coerceAtLeast(0)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricPill(
                    label = "Terminées",
                    value = "${state.todayTasksDone}",
                    accent = SuccessGreen,
                    modifier = Modifier.weight(1f)
                )
                MetricPill(
                    label = "En attente",
                    value = "$pendingTasks",
                    accent = ElevatePurple,
                    modifier = Modifier.weight(1f)
                )
                MetricPill(
                    label = "Objectifs",
                    value = "${state.activeGoalsCount}",
                    accent = ElectricBlue,
                    modifier = Modifier.weight(1f)
                )
                MetricPill(
                    label = "Habitudes",
                    value = "${state.todayHabitsDone}/${state.habits.size}",
                    accent = SuccessGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Quick Module Access
        item {
            SectionHeader(
                title = "Modules ELEVATE",
                actionLabel = "Tout voir",
                onAction = { onOpenModule(SubModule.MORE) }
            )
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(quickModules) { tile ->
                    ElevateCard(
                        onClick = { onOpenModule(tile.module) },
                        contentPadding = 12.dp,
                        modifier = Modifier.width(96.dp).testTag("quick_module_${tile.module.name.lowercase()}")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(tile.accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = tile.icon,
                                    contentDescription = tile.label,
                                    tint = tile.accent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = tile.label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Today's Habits preview
        item {
            SectionHeader(
                title = "Habitudes du jour",
                actionLabel = "Gérer",
                onAction = { onOpenTab(MainTab.HABITS) }
            )
            Spacer(Modifier.height(4.dp))
            if (state.habits.isEmpty()) {
                ElevateCard(onClick = { onOpenTab(MainTab.HABITS) }) {
                    Text(
                        text = "Aucune habitude configurée. Touchez ici pour créer votre première routine quotidienne.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extra.subtleText
                    )
                }
            } else {
                ElevateCard(contentPadding = 10.dp) {
                    state.habits.take(4).forEach { habit ->
                        val done = state.isHabitDoneOn(habit.id, today)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onToggleHabit(habit.id, !done) }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = done,
                                onCheckedChange = { onToggleHabit(habit.id, it) },
                                colors = CheckboxDefaults.colors(checkedColor = SuccessGreen)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = habit.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (done) extra.subtleText else MaterialTheme.colorScheme.onBackground,
                                    textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Série : ${state.habitStreak(habit.id)} jour(s)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extra.subtleText
                                )
                            }
                            if (done) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Validée", tint = SuccessGreen, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }

        // Daily Schedule preview
        item {
            SectionHeader(
                title = "Programme du jour",
                actionLabel = "Planifier",
                onAction = { onOpenModule(SubModule.PLANNER) }
            )
            Spacer(Modifier.height(4.dp))
            if (state.todayActivities.isEmpty()) {
                ElevateCard(onClick = { onOpenModule(SubModule.PLANNER) }) {
                    Text(
                        text = "Votre journée est libre. Ajoutez vos blocs matin, après-midi ou soir dans le planificateur.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extra.subtleText
                    )
                }
            } else {
                ElevateCard(contentPadding = 12.dp) {
                    state.todayActivities.take(4).forEach { act ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onToggleActivity(act.id, !act.isCompleted) }
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = act.isCompleted,
                                onCheckedChange = { onToggleActivity(act.id, it) }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = act.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    textDecoration = if (act.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                )
                                Text(
                                    text = "${DateUtilsFr.formatMinutesAsTime(act.startMinute)} - ${DateUtilsFr.formatMinutesAsTime(act.endMinute)} • ${act.routine}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extra.subtleText
                                )
                            }
                        }
                    }
                }
            }
        }

        // Weekly Progress Summary (strictly real habit data)
        item {
            SectionHeader(
                title = "Résumé de la semaine",
                actionLabel = "Détails",
                onAction = { onOpenModule(SubModule.STATS) }
            )
            Spacer(Modifier.height(4.dp))
            ElevateCard {
                if (state.habits.isEmpty()) {
                    Text(
                        text = "Les statistiques hebdomadaires apparaîtront dès que vous enregistrerez vos habitudes.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extra.subtleText
                    )
                } else {
                    Text(
                        text = "Taux de complétion des habitudes sur 7 jours",
                        style = MaterialTheme.typography.labelMedium,
                        color = extra.subtleText
                    )
                    Spacer(Modifier.height(12.dp))
                    SimpleBarChart(
                        labels = last7.map { DateUtilsFr.formatDayInitial(it) },
                        values = weekCompletionValues,
                        height = 120.dp
                    )
                }
            }
        }
    }
}
