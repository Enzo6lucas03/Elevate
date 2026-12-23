package com.example.ui.screens.main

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.db.UserProfileEntity
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.ElevateCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevateThemeExtras
import com.example.ui.viewmodel.ElevateUiState
import com.example.ui.viewmodel.SubModule

@Composable
fun ProfileScreen(
    state: ElevateUiState,
    onSaveProfile: (UserProfileEntity) -> Unit,
    onToggleTheme: () -> Unit,
    onOpenModule: (SubModule) -> Unit,
    onReopenCover: () -> Unit,
    onExportJson: (android.net.Uri) -> Unit,
    onImportJson: (android.net.Uri) -> Unit,
    onResetAllData: () -> Unit
) {
    val extra = ElevateThemeExtras.colors
    var name by remember(state.profile.name) { mutableStateOf(state.profile.name) }
    var mainGoal by remember(state.profile.mainGoal) { mutableStateOf(state.profile.mainGoal) }
    var motivation by remember(state.profile.motivation) { mutableStateOf(state.profile.motivation) }
    var confirmReset by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let(onExportJson) }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let(onImportJson) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Profil & Paramètres",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Personnalisez votre expérience et gérez vos sauvegardes locales.",
                style = MaterialTheme.typography.bodyMedium,
                color = extra.subtleText
            )
        }

        item {
            ElevateCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = ElectricBlue)
                    Spacer(Modifier.width(8.dp))
                    Text("Informations personnelles", style = MaterialTheme.typography.titleLarge)
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Prénom") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = mainGoal,
                    onValueChange = { mainGoal = it },
                    label = { Text("Objectif principal") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = motivation,
                    onValueChange = { motivation = it },
                    label = { Text("Ma motivation") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                GradientPrimaryButton(
                    text = "Enregistrer le profil",
                    onClick = {
                        onSaveProfile(
                            state.profile.copy(
                                name = name.trim(),
                                mainGoal = mainGoal.trim(),
                                motivation = motivation.trim()
                            )
                        )
                    },
                    testTag = "profile_save_button"
                )
            }
        }

        item {
            ElevateCard {
                Text("Préférences", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = ElectricBlue)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Mode sombre", style = MaterialTheme.typography.titleMedium)
                            Text("Thème bleu nuit et violet", style = MaterialTheme.typography.labelSmall, color = extra.subtleText)
                        }
                    }
                    Switch(checked = state.profile.darkTheme, onCheckedChange = { onToggleTheme() })
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ElectricBlue)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Module Spiritualité & Valeurs", style = MaterialTheme.typography.titleMedium)
                            Text("Afficher sur le tableau de bord", style = MaterialTheme.typography.labelSmall, color = extra.subtleText)
                        }
                    }
                    Switch(
                        checked = state.profile.spiritualityEnabled,
                        onCheckedChange = { onSaveProfile(state.profile.copy(spiritualityEnabled = it)) }
                    )
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { onOpenModule(SubModule.REMINDERS) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Configurer les rappels quotidiens")
                }
            }
        }

        item {
            ElevateCard {
                Text("Sauvegarde & Restauration (JSON)", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Exportez toutes vos données en un fichier JSON pour les conserver ou les restaurer sur un autre appareil.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extra.subtleText
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { exportLauncher.launch("elevate_sauvegarde.json") },
                        modifier = Modifier.weight(1f).testTag("profile_export_button")
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Exporter")
                    }
                    OutlinedButton(
                        onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                        modifier = Modifier.weight(1f).testTag("profile_import_button")
                    ) {
                        Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Importer")
                    }
                }
            }
        }

        item {
            ElevateCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = ElectricBlue)
                    Spacer(Modifier.width(8.dp))
                    Text("Confidentialité & hors ligne", style = MaterialTheme.typography.titleLarge)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Toutes vos notes, finances, objectifs et habitudes sont stockés exclusivement en local dans une base SQLite sur votre appareil. Aucune donnée n'est envoyée vers un serveur ou une API payante.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extra.subtleText
                )
                Spacer(Modifier.height(10.dp))
                TextButton(onClick = onReopenCover) {
                    Text("Revoir l'écran de bienvenue")
                }
            }
        }

        item {
            OutlinedButton(
                onClick = { confirmReset = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth().testTag("profile_reset_button")
            ) {
                Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Réinitialiser toutes les données", fontWeight = FontWeight.SemiBold)
            }
        }
    }

    if (confirmReset) {
        ConfirmDeleteDialog(
            title = "Tout réinitialiser ?",
            message = "Cette action effacera définitivement tous vos objectifs, habitudes, entrées de journal, séances et finances. Pensez à exporter une sauvegarde JSON avant.",
            confirmLabel = "Tout effacer",
            onConfirm = {
                onResetAllData()
                confirmReset = false
            },
            onDismiss = { confirmReset = false }
        )
    }
}
