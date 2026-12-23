package com.example.ui.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.db.GoalEntity
import com.example.data.db.GoalTaskEntity
import com.example.data.repository.ElevateCatalogs
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.ElevateCard
import com.example.ui.components.ElevateEmptyState
import com.example.ui.components.StatBadge
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevatePurple
import com.example.ui.theme.ElevateThemeExtras
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.ElevateUiState
import com.example.util.DateUtilsFr

@Composable
fun GoalsScreen(
    state: ElevateUiState,
    onSaveGoal: (GoalEntity) -> Unit,
    onUpdateGoal: (GoalEntity) -> Unit,
    onDeleteGoal: (GoalEntity) -> Unit,
    onAddTask: (Long, String) -> Unit,
    onToggleTask: (GoalTaskEntity) -> Unit,
    onDeleteTask: (GoalTaskEntity) -> Unit
) {
    val extra = ElevateThemeExtras.colors
    var selectedFilter by remember { mutableStateOf("Tous") }
    var editingGoal by remember { mutableStateOf<GoalEntity?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var goalToDelete by remember { mutableStateOf<GoalEntity?>(null) }
    var addTaskGoalId by remember { mutableStateOf<Long?>(null) }
    var newTaskTitle by remember { mutableStateOf("") }

    val filters = listOf("Tous", "Actifs", "Terminés") + ElevateCatalogs.goalHorizons
    val filteredGoals = state.goals.filter { goal ->
        when (selectedFilter) {
            "Tous" -> true
            "Actifs" -> !goal.isCompleted
            "Terminés" -> goal.isCompleted
            else -> goal.horizon == selectedFilter
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = ElectricBlue,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("goals_add_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Nouvel objectif")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Mes Objectifs",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Découpez vos ambitions en étapes concrètes et mesurables.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extra.subtleText
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filters) { f ->
                        FilterChip(
                            selected = selectedFilter == f,
                            onClick = { selectedFilter = f },
                            label = { Text(f) }
                        )
                    }
                }
            }

            if (filteredGoals.isEmpty()) {
                item {
                    ElevateEmptyState(
                        icon = Icons.Rounded.Flag,
                        title = "Aucun objectif ici",
                        description = "Créez un objectif personnel, académique, financier ou physique pour suivre votre avancée.",
                        actionLabel = "Créer un objectif",
                        onAction = { showCreateDialog = true }
                    )
                }
            } else {
                items(filteredGoals, key = { it.id }) { goal ->
                    val tasks = state.goalTasks.filter { it.goalId == goal.id }
                    val progress = when {
                        goal.isCompleted -> 1f
                        tasks.isEmpty() -> 0f
                        else -> tasks.count { it.isDone }.toFloat() / tasks.size.toFloat()
                    }
                    val priorityColor = when (goal.priority) {
                        "Haute" -> MaterialTheme.colorScheme.error
                        "Moyenne" -> WarningAmber
                        else -> SuccessGreen
                    }
                    ElevateCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { onUpdateGoal(goal.copy(isCompleted = !goal.isCompleted)) },
                                modifier = Modifier.testTag("goal_toggle_${goal.id}")
                            ) {
                                Icon(
                                    imageVector = if (goal.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = "Marquer terminé",
                                    tint = if (goal.isCompleted) SuccessGreen else extra.subtleText
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = goal.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    textDecoration = if (goal.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                )
                                if (goal.description.isNotBlank()) {
                                    Text(
                                        text = goal.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = extra.subtleText
                                    )
                                }
                            }
                            IconButton(onClick = { editingGoal = goal }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Modifier", tint = extra.subtleText, modifier = Modifier.size(20.dp))
                            }
                            IconButton(onClick = { goalToDelete = goal }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Supprimer", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            StatBadge(goal.category, ElectricBlue)
                            StatBadge(goal.horizon, ElevatePurple)
                            StatBadge(goal.priority, priorityColor)
                        }
                        if (goal.deadlineEpochDay != null) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Échéance : ${DateUtilsFr.formatShortDate(goal.deadlineEpochDay)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.subtleText
                            )
                        }

                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Progression", style = MaterialTheme.typography.labelSmall, color = extra.subtleText)
                            Text("${(progress * 100).toInt()} %", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onBackground)
                        }
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
                            color = if (progress >= 1f) SuccessGreen else ElectricBlue,
                            trackColor = extra.cardBorder.copy(alpha = 0.5f)
                        )

                        if (tasks.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            tasks.forEach { task ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onToggleTask(task) }
                                        .padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = task.isDone,
                                        onCheckedChange = { onToggleTask(task) }
                                    )
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (task.isDone) extra.subtleText else MaterialTheme.colorScheme.onBackground,
                                        textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { onDeleteTask(task) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Retirer la tâche", tint = extra.subtleText, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }

                        TextButton(
                            onClick = {
                                addTaskGoalId = goal.id
                                newTaskTitle = ""
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Ajouter une sous-tâche")
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog || editingGoal != null) {
        GoalEditorDialog(
            initial = editingGoal,
            onDismiss = {
                showCreateDialog = false
                editingGoal = null
            },
            onSave = { goal ->
                if (editingGoal == null) onSaveGoal(goal) else onUpdateGoal(goal)
                showCreateDialog = false
                editingGoal = null
            }
        )
    }

    if (addTaskGoalId != null) {
        AlertDialog(
            onDismissRequest = { addTaskGoalId = null },
            title = { Text("Nouvelle étape") },
            text = {
                OutlinedTextField(
                    value = newTaskTitle,
                    onValueChange = { newTaskTitle = it },
                    label = { Text("Action concrète") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        addTaskGoalId?.let { onAddTask(it, newTaskTitle) }
                        addTaskGoalId = null
                    },
                    enabled = newTaskTitle.isNotBlank()
                ) { Text("Ajouter") }
            },
            dismissButton = {
                TextButton(onClick = { addTaskGoalId = null }) { Text("Annuler") }
            }
        )
    }

    goalToDelete?.let { g ->
        ConfirmDeleteDialog(
            title = "Supprimer l'objectif ?",
            message = "« ${g.title} » et toutes ses sous-tâches seront supprimés définitivement.",
            onConfirm = {
                onDeleteGoal(g)
                goalToDelete = null
            },
            onDismiss = { goalToDelete = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GoalEditorDialog(
    initial: GoalEntity?,
    onDismiss: () -> Unit,
    onSave: (GoalEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "Personnel") }
    var horizon by remember { mutableStateOf(initial?.horizon ?: "Mensuel") }
    var priority by remember { mutableStateOf(initial?.priority ?: "Moyenne") }
    var deadlineDaysFromNow by remember { mutableStateOf("30") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Créer un objectif" else "Modifier l'objectif") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Titre *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Catégorie", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ElevateCatalogs.goalCategories.forEach { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                    }
                }
                Text("Horizon", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ElevateCatalogs.goalHorizons.forEach { h ->
                        FilterChip(selected = horizon == h, onClick = { horizon = h }, label = { Text(h) })
                    }
                }
                Text("Priorité", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ElevateCatalogs.priorities.forEach { p ->
                        FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p) })
                    }
                }
                if (initial == null) {
                    OutlinedTextField(
                        value = deadlineDaysFromNow,
                        onValueChange = { deadlineDaysFromNow = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Échéance dans (jours)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank(),
                onClick = {
                    val days = deadlineDaysFromNow.toLongOrNull()
                    val deadline = initial?.deadlineEpochDay ?: days?.let { DateUtilsFr.todayEpochDay() + it }
                    onSave(
                        (initial ?: GoalEntity(title = title.trim())).copy(
                            title = title.trim(),
                            description = description.trim(),
                            category = category,
                            horizon = horizon,
                            priority = priority,
                            deadlineEpochDay = deadline
                        )
                    )
                }
            ) { Text("Enregistrer") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}
