package com.example.ui.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.db.HabitEntity
import com.example.data.repository.ElevateCatalogs
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.ElevateCard
import com.example.ui.components.ElevateEmptyState
import com.example.ui.components.MetricPill
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevatePurple
import com.example.ui.theme.ElevateThemeExtras
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.ElevateUiState
import com.example.util.DateUtilsFr

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HabitsScreen(
    state: ElevateUiState,
    onAddHabit: (title: String, category: String, frequency: String, targetDays: Int) -> Unit,
    onDeleteHabit: (HabitEntity) -> Unit,
    onToggleHabit: (habitId: Long, epochDay: Long, done: Boolean) -> Unit
) {
    val extra = ElevateThemeExtras.colors
    val today = state.today
    val weekDays = DateUtilsFr.lastDays(7, today)
    var showAddDialog by remember { mutableStateOf(false) }
    var habitToDelete by remember { mutableStateOf<HabitEntity?>(null) }

    val totalPossibleWeek = (state.habits.size * 7).coerceAtLeast(1)
    val doneWeek = state.habits.sumOf { h -> weekDays.count { day -> state.isHabitDoneOn(h.id, day) } }
    val weeklyRate = if (state.habits.isEmpty()) 0 else ((doneWeek * 100f) / totalPossibleWeek).toInt()
    val missedToday = (state.habits.size - state.todayHabitsDone).coerceAtLeast(0)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = ElectricBlue,
                contentColor = PureWhite,
                modifier = Modifier.testTag("habits_add_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Nouvelle habitude")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Suivi des Habitudes",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Calendrier hebdomadaire, séries consécutives et régularité.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extra.subtleText
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricPill("Aujourd'hui", "${state.todayHabitsDone}/${state.habits.size}", SuccessGreen, Modifier.weight(1f))
                    MetricPill("Taux 7 j", "$weeklyRate %", ElectricBlue, Modifier.weight(1f))
                    MetricPill("Restantes", "$missedToday", WarningAmber, Modifier.weight(1f))
                }
            }

            if (state.habits.isEmpty()) {
                item {
                    ElevateEmptyState(
                        icon = Icons.Rounded.Repeat,
                        title = "Aucune habitude créée",
                        description = "Ajoutez une habitude personnalisée ou choisissez une suggestion rapide ci-dessous.",
                        actionLabel = "Créer une habitude",
                        onAction = { showAddDialog = true }
                    )
                }
                item {
                    ElevateCard {
                        Text("Suggestions rapides", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            ElevateCatalogs.suggestedHabits.forEach { (title, cat) ->
                                AssistChip(
                                    onClick = { onAddHabit(title, cat, "Quotidien", 7) },
                                    label = { Text("+ $title") }
                                )
                            }
                        }
                    }
                }
            } else {
                // Weekly header row
                item {
                    ElevateCard(contentPadding = 12.dp) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "7 derniers jours",
                                style = MaterialTheme.typography.labelMedium,
                                color = extra.subtleText,
                                modifier = Modifier.weight(1f)
                            )
                            weekDays.forEach { day ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(34.dp)) {
                                    Text(
                                        text = DateUtilsFr.formatDayInitial(day),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (day == today) ElectricBlue else extra.subtleText,
                                        fontWeight = if (day == today) FontWeight.Bold else FontWeight.Normal
                                    )
                                    Text(
                                        text = DateUtilsFr.formatDayNumber(day),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (day == today) ElectricBlue else extra.subtleText
                                    )
                                }
                            }
                        }
                    }
                }

                items(state.habits, key = { it.id }) { habit ->
                    val streak = state.habitStreak(habit.id)
                    val weekDone = weekDays.count { state.isHabitDoneOn(habit.id, it) }
                    ElevateCard(contentPadding = 14.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = habit.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "${habit.category} • ${habit.frequency} ($weekDone/${habit.targetDaysPerWeek})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = extra.subtleText
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(14.dp))
                                        Text(
                                            text = "$streak j",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = WarningAmber
                                        )
                                    }
                                }
                            }
                            IconButton(onClick = { habitToDelete = habit }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Supprimer", tint = extra.subtleText, modifier = Modifier.size(20.dp))
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            weekDays.forEach { day ->
                                val done = state.isHabitDoneOn(habit.id, day)
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                done -> SuccessGreen
                                                day == today -> ElectricBlue.copy(alpha = 0.22f)
                                                else -> extra.cardBorder.copy(alpha = 0.4f)
                                            }
                                        )
                                        .clickable { onToggleHabit(habit.id, day, !done) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (done) {
                                        Icon(Icons.Rounded.Check, contentDescription = "Terminé", tint = PureWhite, modifier = Modifier.size(18.dp))
                                    } else {
                                        Text(
                                            text = DateUtilsFr.formatDayInitial(day),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (day == today) ElectricBlue else extra.subtleText,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Discipline") }
        var frequency by remember { mutableStateOf("Quotidien") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Nouvelle habitude") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Ex. : Lire 20 minutes") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Discipline", "Santé", "Éducation", "Calme", "Productivité").forEach { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Quotidien", "Hebdomadaire").forEach { f ->
                            FilterChip(selected = frequency == f, onClick = { frequency = f }, label = { Text(f) })
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = title.isNotBlank(),
                    onClick = {
                        onAddHabit(title, category, frequency, if (frequency == "Quotidien") 7 else 3)
                        showAddDialog = false
                    }
                ) { Text("Créer") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Annuler") }
            }
        )
    }

    habitToDelete?.let { h ->
        ConfirmDeleteDialog(
            title = "Supprimer l'habitude ?",
            message = "« ${h.title} » et son historique seront retirés.",
            onConfirm = {
                onDeleteHabit(h)
                habitToDelete = null
            },
            onDismiss = { habitToDelete = null }
        )
    }
}
