package com.example.ui.screens.modules

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.db.UserProfileEntity
import com.example.ui.components.ElevateCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.ModuleTopBar
import com.example.ui.theme.ElevateThemeExtras
import com.example.ui.viewmodel.ElevateUiState

@Composable
fun RemindersScreen(
    state: ElevateUiState,
    onBack: () -> Unit,
    onApplyReminders: (Boolean, UserProfileEntity) -> Unit
) {
    val context = LocalContext.current
    val extra = ElevateThemeExtras.colors
    var enabled by remember(state.profile.remindersEnabled) { mutableStateOf(state.profile.remindersEnabled) }
    var habitsTime by remember(state.profile.reminderHabitsTime) { mutableStateOf(state.profile.reminderHabitsTime) }
    var tasksTime by remember(state.profile.reminderTasksTime) { mutableStateOf(state.profile.reminderTasksTime) }
    var studyTime by remember(state.profile.reminderStudyTime) { mutableStateOf(state.profile.reminderStudyTime) }
    var workoutTime by remember(state.profile.reminderWorkoutTime) { mutableStateOf(state.profile.reminderWorkoutTime) }
    var journalTime by remember(state.profile.reminderJournalTime) { mutableStateOf(state.profile.reminderJournalTime) }
    var bedtimeTime by remember(state.profile.reminderBedtimeTime) { mutableStateOf(state.profile.reminderBedtimeTime) }
    var permissionInfo by remember { mutableStateOf<String?>(null) }

    val buildProfile = {
        state.profile.copy(
            reminderHabitsTime = habitsTime.trim(),
            reminderTasksTime = tasksTime.trim(),
            reminderStudyTime = studyTime.trim(),
            reminderWorkoutTime = workoutTime.trim(),
            reminderJournalTime = journalTime.trim(),
            reminderBedtimeTime = bedtimeTime.trim()
        )
    }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionInfo = null
            enabled = true
            onApplyReminders(true, buildProfile())
        } else {
            permissionInfo = "Autorisation de notification refusée : les rappels intégrés dans l'application restent disponibles."
            enabled = false
            onApplyReminders(false, buildProfile())
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ModuleTopBar(title = "Rappels & Notifications", subtitle = "Notifications locales quotidiennes", onBack = onBack)
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ElevateCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Activer les rappels quotidiens", style = MaterialTheme.typography.titleLarge)
                            Text("Alertes locales sans serveur", style = MaterialTheme.typography.bodyMedium, color = extra.subtleText)
                        }
                        Switch(
                            checked = enabled,
                            onCheckedChange = { wantEnable ->
                                if (wantEnable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                ) {
                                    permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    enabled = wantEnable
                                    onApplyReminders(wantEnable, buildProfile())
                                }
                            }
                        )
                    }
                    permissionInfo?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            item {
                ElevateCard {
                    Text("Horaires (format HH:MM)", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(10.dp))
                    ReminderTimeRow("Habitudes", habitsTime) { habitsTime = it }
                    ReminderTimeRow("Tâches prioritaires", tasksTime) { tasksTime = it }
                    ReminderTimeRow("Session d'étude", studyTime) { studyTime = it }
                    ReminderTimeRow("Séance sportive", workoutTime) { workoutTime = it }
                    ReminderTimeRow("Journal du soir", journalTime) { journalTime = it }
                    ReminderTimeRow("Heure du coucher", bedtimeTime) { bedtimeTime = it }
                    Spacer(Modifier.height(12.dp))
                    GradientPrimaryButton(
                        text = "Enregistrer les horaires",
                        onClick = { onApplyReminders(enabled, buildProfile()) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ReminderTimeRow(label: String, value: String, onValueChange: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(64.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            placeholder = { Text("08:00") },
            modifier = Modifier.fillMaxWidth(0.38f)
        )
    }
}
