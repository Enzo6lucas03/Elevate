package com.example.ui.screens.main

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.db.JournalEntryEntity
import com.example.data.repository.ElevateCatalogs
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.ElevateCard
import com.example.ui.components.ElevateEmptyState
import com.example.ui.components.StatBadge
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevatePurple
import com.example.ui.theme.ElevateThemeExtras
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.ElevateUiState
import com.example.util.DateUtilsFr

@Composable
fun JournalScreen(
    state: ElevateUiState,
    onSaveEntry: (JournalEntryEntity) -> Unit,
    onDeleteEntry: (JournalEntryEntity) -> Unit
) {
    val extra = ElevateThemeExtras.colors
    var selectedType by remember { mutableStateOf("Tous") }
    var editingEntry by remember { mutableStateOf<JournalEntryEntity?>(null) }
    var showCreate by remember { mutableStateOf(false) }
    var entryToDelete by remember { mutableStateOf<JournalEntryEntity?>(null) }

    val filters = listOf("Tous") + ElevateCatalogs.journalTypes
    val entries = state.journalEntries.filter { selectedType == "Tous" || it.type == selectedType }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreate = true },
                containerColor = ElevatePurple,
                contentColor = PureWhite,
                modifier = Modifier.testTag("journal_add_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Nouvelle page de journal")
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
                    text = "Journal Privé",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Stocké uniquement sur cet appareil. Aucun serveur externe.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extra.subtleText
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filters) { f ->
                        FilterChip(
                            selected = selectedType == f,
                            onClick = { selectedType = f },
                            label = { Text(f) }
                        )
                    }
                }
            }

            if (entries.isEmpty()) {
                item {
                    ElevateEmptyState(
                        icon = Icons.Rounded.Book,
                        title = "Votre journal attend vos pensées",
                        description = "Notez vos gratitudes, leçons apprises, bilans émotionnels et priorités pour demain.",
                        actionLabel = "Écrire maintenant",
                        onAction = { showCreate = true }
                    )
                }
            } else {
                items(entries, key = { it.id }) { entry ->
                    ElevateCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    StatBadge(entry.type, ElevatePurple)
                                    Text(
                                        text = DateUtilsFr.formatShortDate(entry.epochDay),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = extra.subtleText
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = entry.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            IconButton(onClick = { editingEntry = entry }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Modifier", tint = extra.subtleText, modifier = Modifier.size(20.dp))
                            }
                            IconButton(onClick = { entryToDelete = entry }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Supprimer", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                            }
                        }

                        if (entry.content.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(entry.content, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground)
                        }
                        if (entry.learnedToday.isNotBlank()) {
                            ReflectionLine("Ce que j'ai appris", entry.learnedToday)
                        }
                        if (entry.doBetter.isNotBlank()) {
                            ReflectionLine("À améliorer demain", entry.doBetter)
                        }
                        if (entry.gratefulFor.isNotBlank()) {
                            ReflectionLine("Gratitude", entry.gratefulFor)
                        }
                        if (entry.priorityTomorrow.isNotBlank()) {
                            ReflectionLine("Priorité de demain", entry.priorityTomorrow)
                        }
                    }
                }
            }
        }
    }

    if (showCreate || editingEntry != null) {
        JournalEditorDialog(
            initial = editingEntry,
            onDismiss = {
                showCreate = false
                editingEntry = null
            },
            onSave = { entry ->
                onSaveEntry(entry)
                showCreate = false
                editingEntry = null
            }
        )
    }

    entryToDelete?.let { e ->
        ConfirmDeleteDialog(
            title = "Supprimer cette entrée ?",
            message = "« ${e.title} » sera supprimée définitivement de votre appareil.",
            onConfirm = {
                onDeleteEntry(e)
                entryToDelete = null
            },
            onDismiss = { entryToDelete = null }
        )
    }
}

@Composable
private fun ReflectionLine(label: String, value: String) {
    Column(modifier = Modifier.padding(top = 8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = ElectricBlue
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun JournalEditorDialog(
    initial: JournalEntryEntity?,
    onDismiss: () -> Unit,
    onSave: (JournalEntryEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var type by remember { mutableStateOf(initial?.type ?: "Journal") }
    var mood by remember { mutableIntStateOf(initial?.mood ?: 3) }
    var content by remember { mutableStateOf(initial?.content ?: "") }
    var learned by remember { mutableStateOf(initial?.learnedToday ?: "") }
    var better by remember { mutableStateOf(initial?.doBetter ?: "") }
    var grateful by remember { mutableStateOf(initial?.gratefulFor ?: "") }
    var priority by remember { mutableStateOf(initial?.priorityTomorrow ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nouvelle réflexion" else "Modifier l'entrée") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Titre *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ElevateCatalogs.journalTypes.forEach { t ->
                        FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t) })
                    }
                }
                Text("Humeur : $mood / 5", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..5).forEach { score ->
                        FilterChip(selected = mood == score, onClick = { mood = score }, label = { Text("$score") })
                    }
                }
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Notes libres") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = learned,
                    onValueChange = { learned = it },
                    label = { Text("Qu'ai-je appris aujourd'hui ?") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = better,
                    onValueChange = { better = it },
                    label = { Text("Qu'aurais-je pu mieux faire ?") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = grateful,
                    onValueChange = { grateful = it },
                    label = { Text("De quoi suis-je reconnaissant ?") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = priority,
                    onValueChange = { priority = it },
                    label = { Text("Ma plus grande priorité demain ?") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank(),
                onClick = {
                    onSave(
                        (initial ?: JournalEntryEntity(epochDay = DateUtilsFr.todayEpochDay(), title = title.trim())).copy(
                            title = title.trim(),
                            type = type,
                            mood = mood,
                            content = content.trim(),
                            learnedToday = learned.trim(),
                            doBetter = better.trim(),
                            gratefulFor = grateful.trim(),
                            priorityTomorrow = priority.trim()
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
