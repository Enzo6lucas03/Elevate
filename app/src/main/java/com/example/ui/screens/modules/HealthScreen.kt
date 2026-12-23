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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.db.WorkoutEntity
import com.example.data.repository.ElevateCatalogs
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.ElevateCard
import com.example.ui.components.ModuleTopBar
import com.example.ui.components.StatBadge
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevatePurple
import com.example.ui.theme.ElevateThemeExtras
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.ElevateUiState
import com.example.util.DateUtilsFr

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HealthScreen(
    state: ElevateUiState,
    onBack: () -> Unit,
    onUpdateWater: (Int) -> Unit,
    onUpdateSleep: (Double) -> Unit,
    onSaveWorkout: (WorkoutEntity) -> Unit,
    onDeleteWorkout: (WorkoutEntity) -> Unit
) {
    val extra = ElevateThemeExtras.colors
    var showAddWorkout by remember { mutableStateOf(false) }
    var sleepText by remember(state.todayHealth.sleepHours) {
        mutableStateOf(if (state.todayHealth.sleepHours > 0) state.todayHealth.sleepHours.toString() else "")
    }
    var workoutToDelete by remember { mutableStateOf<WorkoutEntity?>(null) }
    val last7 = DateUtilsFr.lastDays(7, state.today)
    val weekMinutes = state.workouts.filter { it.epochDay in last7 }.sumOf { it.durationMinutes }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddWorkout = true },
                containerColor = SuccessGreen,
                contentColor = PureWhite
            ) { Icon(Icons.Rounded.Add, contentDescription = "Ajouter une séance") }
        }
    ) { inner ->
        Column(modifier = Modifier.fillMaxSize().padding(inner)) {
            ModuleTopBar(title = "Santé & Sport", subtitle = "Énergie, hydratation et sommeil", onBack = onBack)
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    ElevateCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = ElectricBlue)
                            Spacer(Modifier.width(8.dp))
                            Text("Hydratation du jour", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                            Text("${state.todayHealth.waterGlasses}/${state.todayHealth.waterTarget} verres", style = MaterialTheme.typography.titleMedium, color = ElectricBlue)
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { (state.todayHealth.waterGlasses.toFloat() / state.todayHealth.waterTarget.coerceAtLeast(1)).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(7.dp),
                            color = ElectricBlue
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onUpdateWater(-1) }) { Icon(Icons.Rounded.Remove, contentDescription = "Retirer un verre") }
                            Text("${state.todayHealth.waterGlasses} × 250 ml", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            IconButton(onClick = { onUpdateWater(1) }) { Icon(Icons.Rounded.Add, contentDescription = "Ajouter un verre") }
                        }
                    }
                }

                item {
                    ElevateCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = ElevatePurple)
                            Spacer(Modifier.width(8.dp))
                            Text("Sommeil (saisie manuelle)", style = MaterialTheme.typography.titleLarge)
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = sleepText,
                                onValueChange = { sleepText = it.replace(",", ".") },
                                label = { Text("Heures dormies") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { sleepText.toDoubleOrNull()?.let(onUpdateSleep) }) {
                                Text("Enregistrer", fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(
                            text = "Activité sur 7 jours : $weekMinutes minutes enregistrées",
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.subtleText,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }

                item {
                    Text("Bibliothèque débutant", style = MaterialTheme.typography.titleLarge)
                }
                items(ElevateCatalogs.beginnerExercises) { ex ->
                    ElevateCard(contentPadding = 12.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ex.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                Text("${ex.setsReps} • ${ex.tip}", style = MaterialTheme.typography.bodyMedium, color = extra.subtleText)
                            }
                            StatBadge(ex.category, SuccessGreen)
                        }
                    }
                }

                item {
                    Text("Historique des séances", style = MaterialTheme.typography.titleLarge)
                }
                if (state.workouts.isEmpty()) {
                    item {
                        ElevateCard {
                            Text("Aucune séance enregistrée. Touchez + pour ajouter une marche, course ou séance de sport.", color = extra.subtleText)
                        }
                    }
                } else {
                    items(state.workouts, key = { it.id }) { w ->
                        ElevateCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = SuccessGreen)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(w.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                    val dist = if (w.distanceKm > 0) " • ${w.distanceKm} km" else ""
                                    Text("${w.type} • ${w.durationMinutes} min$dist • ${DateUtilsFr.formatShortDate(w.epochDay)}", style = MaterialTheme.typography.labelSmall, color = extra.subtleText)
                                }
                                IconButton(onClick = { workoutToDelete = w }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Supprimer", tint = extra.subtleText, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Information : ce module propose un suivi de bien-être général. Il ne fournit aucun diagnostic ni avis médical.",
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.subtleText
                    )
                }
            }
        }
    }

    if (showAddWorkout) {
        var title by remember { mutableStateOf("") }
        var type by remember { mutableStateOf("Musculation") }
        var minutes by remember { mutableStateOf("30") }
        var distance by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddWorkout = false },
            title = { Text("Enregistrer une séance") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Titre *") }, placeholder = { Text("Ex. : Footing matinal") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ElevateCatalogs.workoutTypes.forEach { t ->
                            FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = minutes, onValueChange = { minutes = it.filter(Char::isDigit) }, label = { Text("Durée (min)") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = distance, onValueChange = { distance = it.replace(",", ".") }, label = { Text("Distance (km)") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = title.isNotBlank(),
                    onClick = {
                        onSaveWorkout(
                            WorkoutEntity(
                                title = title.trim(),
                                type = type,
                                durationMinutes = minutes.toIntOrNull() ?: 30,
                                distanceKm = distance.toDoubleOrNull() ?: 0.0,
                                epochDay = state.today
                            )
                        )
                        showAddWorkout = false
                    }
                ) { Text("Ajouter") }
            },
            dismissButton = { TextButton(onClick = { showAddWorkout = false }) { Text("Annuler") } }
        )
    }

    workoutToDelete?.let { w ->
        ConfirmDeleteDialog(
            title = "Supprimer la séance ?",
            message = "« ${w.title} » sera retirée de votre historique.",
            onConfirm = { onDeleteWorkout(w); workoutToDelete = null },
            onDismiss = { workoutToDelete = null }
        )
    }
}
