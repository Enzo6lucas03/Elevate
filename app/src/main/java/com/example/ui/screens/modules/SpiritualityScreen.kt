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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.db.SpiritualNoteEntity
import com.example.data.repository.ElevateCatalogs
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.ElevateCard
import com.example.ui.components.ElevateEmptyState
import com.example.ui.components.ModuleTopBar
import com.example.ui.components.StatBadge
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevateThemeExtras
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.ElevateUiState
import com.example.util.DateUtilsFr

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpiritualityScreen(
    state: ElevateUiState,
    onBack: () -> Unit,
    onSaveNote: (SpiritualNoteEntity) -> Unit,
    onDeleteNote: (SpiritualNoteEntity) -> Unit
) {
    val extra = ElevateThemeExtras.colors
    var showAdd by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<SpiritualNoteEntity?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAdd = true },
                containerColor = ElectricBlue,
                contentColor = PureWhite
            ) { Icon(Icons.Rounded.Add, contentDescription = "Ajouter une réflexion") }
        }
    ) { inner ->
        Column(modifier = Modifier.fillMaxSize().padding(inner)) {
            ModuleTopBar(
                title = "Spiritualité & Valeurs",
                subtitle = "Espace libre, ouvert et personnel",
                onBack = onBack
            )
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    ElevateCard {
                        Text(
                            text = "Un espace respectueux de vos convictions",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Notez librement vos principes de vie, vos prières, vos méditations ou vos gratitudes. Vous pouvez masquer ce module à tout moment depuis votre profil.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = extra.subtleText
                        )
                    }
                }

                if (state.spiritualNotes.isEmpty()) {
                    item {
                        ElevateEmptyState(
                            icon = Icons.Rounded.AutoAwesome,
                            title = "Aucune note pour l'instant",
                            description = "Ajoutez une valeur personnelle, un principe directeur ou une gratitude.",
                            actionLabel = "Ajouter une note",
                            onAction = { showAdd = true }
                        )
                    }
                } else {
                    items(state.spiritualNotes, key = { it.id }) { n ->
                        ElevateCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        StatBadge(n.category, ElectricBlue)
                                        Text(DateUtilsFr.formatShortDate(n.epochDay), style = MaterialTheme.typography.labelSmall, color = extra.subtleText)
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(n.title, style = MaterialTheme.typography.titleLarge)
                                }
                                IconButton(onClick = { toDelete = n }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Supprimer", tint = extra.subtleText, modifier = Modifier.size(20.dp))
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(n.content, style = MaterialTheme.typography.bodyMedium, color = extra.subtleText)
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var title by remember { mutableStateOf("") }
        var content by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Réflexion") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Nouvelle note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ElevateCatalogs.spiritualCategories.forEach { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Titre *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Contenu *") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(enabled = title.isNotBlank() && content.isNotBlank(), onClick = {
                    onSaveNote(SpiritualNoteEntity(epochDay = state.today, category = category, title = title.trim(), content = content.trim()))
                    showAdd = false
                }) { Text("Enregistrer") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Annuler") } }
        )
    }

    toDelete?.let { n ->
        ConfirmDeleteDialog(
            title = "Supprimer la note ?",
            message = "« ${n.title} » sera retirée.",
            onConfirm = { onDeleteNote(n); toDelete = null },
            onDismiss = { toDelete = null }
        )
    }
}
