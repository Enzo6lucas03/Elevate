package com.example.ui.screens.modules

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.db.PlannerActivityEntity
import com.example.data.repository.ElevateCatalogs
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.ElevateCard
import com.example.ui.components.ElevateEmptyState
import com.example.ui.components.ModuleTopBar
import com.example.ui.components.StatBadge
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevatePurple
import com.example.ui.theme.ElevateThemeExtras
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.ElevateUiState
import com.example.util.DateUtilsFr

@Composable
fun PlannerScreen(
    state: ElevateUiState,
    onBack: () -> Unit,
    onSaveActivity: (PlannerActivityEntity) -> Unit,
    onUpdateActivity: (PlannerActivityEntity) -> Unit,
    onDeleteActivity: (PlannerActivityEntity) -> Unit
) {
    val extra = ElevateThemeExtras.colors
    var selectedDay by remember { mutableLongStateOf(state.today) }
    var weekMode by remember { mutableStateOf(false) }
    var showAdd by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<PlannerActivityEntity?>(null) }

    val weekDays = (0..6).map { state.today + it }
    val activities = if (weekMode) {
        state.plannerActivities.filter { it.epochDay in weekDays }.sortedWith(compareBy({ it.epochDay }, { it.startMinute }))
    } else {
        state.plannerActivities.filter { it.epochDay == selectedDay }.sortedBy { it.startMinute }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAdd = true },
                containerColor = ElectricBlue,
                contentColor = PureWhite
            ) { Icon(Icons.Rounded.Add, contentDescription = "Planifier une activité") }
        }
    ) { inner ->
        Column(modifier = Modifier.fillMaxSize().padding(inner)) {
            ModuleTopBar(title = "Planificateur", subtitle = "Routines matin, après-midi et soir", onBack = onBack)

            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = !weekMode, onClick = { weekMode = false }, label = { Text("Vue Jour") })
                        FilterChip(selected = weekMode, onClick = { weekMode = true }, label = { Text("Vue 7 jours") })
                    }
                    if (!weekMode) {
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            weekDays.take(5).forEach { day ->
                                FilterChip(
                                    selected = selectedDay == day,
                                    onClick = { selectedDay = day },
                                    label = { Text(DateUtilsFr.formatDayInitial(day) + " " + DateUtilsFr.formatDayNumber(day)) }
                                )
                            }
                        }
                    }
                }

                if (activities.isEmpty()) {
                    item {
                        ElevateEmptyState(
                            icon = Icons.Rounded.CalendarMonth,
                            title = "Aucune activité planifiée",
                            description = "Ajoutez vos blocs horaires et organisez votre routine matin, après-midi et soir.",
                            actionLabel = "Ajouter une activité",
                            onAction = { showAdd = true }
                        )
                    }
                } else {
                    items(activities, key = { it.id }) { act ->
                        val pColor = when (act.priority) {
                            "Haute" -> MaterialTheme.colorScheme.error
                            "Moyenne" -> WarningAmber
                            else -> SuccessGreen
                        }
                        ElevateCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = act.isCompleted,
                                    onCheckedChange = { onUpdateActivity(act.copy(isCompleted = it)) }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = act.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        textDecoration = if (act.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    Text(
                                        text = "${if (weekMode) DateUtilsFr.formatShortDate(act.epochDay) + " • " else ""}${DateUtilsFr.formatMinutesAsTime(act.startMinute)} - ${DateUtilsFr.formatMinutesAsTime(act.endMinute)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = extra.subtleText
                                    )
                                }
                                IconButton(onClick = { onUpdateActivity(act.copy(epochDay = act.epochDay + 1)) }) {
                                    Icon(Icons.Rounded.Schedule, contentDescription = "Reporter à demain", tint = ElectricBlue, modifier = Modifier.size(20.dp))
                                }
                                IconButton(onClick = { toDelete = act }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Supprimer", tint = extra.subtleText, modifier = Modifier.size(20.dp))
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatBadge(act.routine, ElevatePurple)
                                StatBadge(act.priority, pColor)
                            }
                            if (act.description.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(act.description, style = MaterialTheme.typography.bodyMedium, color = extra.subtleText)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        AddActivityDialog(
            defaultDay = selectedDay,
            onDismiss = { showAdd = false },
            onSave = {
                onSaveActivity(it)
                showAdd = false
            }
        )
    }

    toDelete?.let { a ->
        ConfirmDeleteDialog(
            title = "Supprimer l'activité ?",
            message = "« ${a.title} » sera retirée du planificateur.",
            onConfirm = { onDeleteActivity(a); toDelete = null },
            onDismiss = { toDelete = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddActivityDialog(
    defaultDay: Long,
    onDismiss: () -> Unit,
    onSave: (PlannerActivityEntity) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var startText by remember { mutableStateOf("08:00") }
    var endText by remember { mutableStateOf("09:00") }
    var routine by remember { mutableStateOf("Matin") }
    var priority by remember { mutableStateOf("Moyenne") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Planifier une activité") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Activité *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Détails") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = startText, onValueChange = { startText = it }, label = { Text("Début") }, placeholder = { Text("08:00") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = endText, onValueChange = { endText = it }, label = { Text("Fin") }, placeholder = { Text("09:00") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ElevateCatalogs.routines.forEach { r ->
                        FilterChip(selected = routine == r, onClick = { routine = r }, label = { Text(r) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ElevateCatalogs.priorities.forEach { p ->
                        FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p) })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank(),
                onClick = {
                    val startMin = DateUtilsFr.parseTimeToMinutes(startText) ?: 480
                    val endMin = (DateUtilsFr.parseTimeToMinutes(endText) ?: (startMin + 60)).coerceAtLeast(startMin + 15)
                    onSave(
                        PlannerActivityEntity(
                            title = title.trim(),
                            description = description.trim(),
                            epochDay = defaultDay,
                            startMinute = startMin,
                            endMinute = endMin,
                            routine = routine,
                            priority = priority
                        )
                    )
                }
            ) { Text("Ajouter") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }
    )
}
