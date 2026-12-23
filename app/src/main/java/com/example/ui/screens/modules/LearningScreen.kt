package com.example.ui.screens.modules

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.db.StudySessionEntity
import com.example.data.db.StudySubjectEntity
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.ElevateCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.MetricPill
import com.example.ui.components.ModuleTopBar
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevatePurple
import com.example.ui.theme.ElevateThemeExtras
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.ElevateUiState
import com.example.util.DateUtilsFr
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun LearningScreen(
    state: ElevateUiState,
    onBack: () -> Unit,
    onSaveSubject: (StudySubjectEntity) -> Unit,
    onUpdateSubject: (StudySubjectEntity) -> Unit,
    onDeleteSubject: (StudySubjectEntity) -> Unit,
    onSaveSession: (StudySessionEntity) -> Unit,
    onDeleteSession: (StudySessionEntity) -> Unit
) {
    val extra = ElevateThemeExtras.colors
    var timerSeconds by remember { mutableIntStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }
    var showAddSubject by remember { mutableStateOf(false) }
    var showAddSession by remember { mutableStateOf(false) }
    var subjectToDelete by remember { mutableStateOf<StudySubjectEntity?>(null) }

    LaunchedEffect(running) {
        while (running && timerSeconds > 0) {
            delay(1000)
            timerSeconds--
        }
        if (timerSeconds == 0) running = false
    }

    val totalStudyMinutes = state.studySessions.sumOf { it.durationMinutes }
    val totalPages = state.studySessions.sumOf { it.pagesRead }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddSession = true },
                containerColor = ElectricBlue,
                contentColor = PureWhite
            ) { Icon(Icons.Rounded.Add, contentDescription = "Ajouter une session d'étude") }
        }
    ) { inner ->
        Column(modifier = Modifier.fillMaxSize().padding(inner)) {
            ModuleTopBar(title = "Éducation & Étude", subtitle = "Lecture, compétences et concentration", onBack = onBack)
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().height(128.dp).clip(RoundedCornerShape(20.dp))) {
                        Image(
                            painter = painterResource(id = R.drawable.img_focus_growth),
                            contentDescription = "Concentration et apprentissage",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        MetricPill("Total étude", "${totalStudyMinutes / 60} h ${totalStudyMinutes % 60} m", ElectricBlue, Modifier.weight(1f))
                        MetricPill("Pages lues", "$totalPages", ElevatePurple, Modifier.weight(1f))
                        MetricPill("Matières", "${state.studySubjects.size}", SuccessGreen, Modifier.weight(1f))
                    }
                }

                item {
                    val mm = timerSeconds / 60
                    val ss = timerSeconds % 60
                    ElevateCard {
                        Text("Minuteur de concentration", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = String.format(Locale.FRANCE, "%02d:%02d", mm, ss),
                            style = MaterialTheme.typography.displayMedium,
                            color = ElectricBlue,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            GradientPrimaryButton(
                                text = if (running) "Pause" else "Démarrer",
                                icon = if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                onClick = { running = !running },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = {
                                    running = false
                                    timerSeconds = 25 * 60
                                },
                                modifier = Modifier.height(54.dp)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Réinitialiser")
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        TextButton(
                            onClick = {
                                val elapsedMin = ((25 * 60 - timerSeconds) / 60).coerceAtLeast(1)
                                onSaveSession(
                                    StudySessionEntity(
                                        title = "Session Pomodoro",
                                        durationMinutes = elapsedMin,
                                        epochDay = state.today
                                    )
                                )
                                running = false
                                timerSeconds = 25 * 60
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) { Text("Sauvegarder la session") }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Mes matières & cours", style = MaterialTheme.typography.titleLarge)
                        TextButton(onClick = { showAddSubject = true }) { Text("+ Matière") }
                    }
                }
                if (state.studySubjects.isEmpty()) {
                    item {
                        ElevateCard { Text("Ajoutez vos sujets d'étude pour suivre leçons et progression.", color = extra.subtleText) }
                    }
                } else {
                    items(state.studySubjects, key = { it.id }) { s ->
                        val frac = if (s.totalLessons <= 0) 0f else (s.completedLessons.toFloat() / s.totalLessons.toFloat()).coerceIn(0f, 1f)
                        ElevateCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(s.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                    Text("${s.completedLessons}/${s.totalLessons} leçons • Objectif ${s.targetHours} h", style = MaterialTheme.typography.labelSmall, color = extra.subtleText)
                                }
                                TextButton(onClick = {
                                    if (s.completedLessons < s.totalLessons) onUpdateSubject(s.copy(completedLessons = s.completedLessons + 1))
                                }) { Text("+1") }
                                IconButton(onClick = { subjectToDelete = s }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Supprimer", tint = extra.subtleText, modifier = Modifier.size(20.dp))
                                }
                            }
                            LinearProgressIndicator(progress = { frac }, modifier = Modifier.fillMaxWidth().height(6.dp), color = ElectricBlue)
                        }
                    }
                }

                item { Text("Sessions récentes", style = MaterialTheme.typography.titleLarge) }
                items(state.studySessions, key = { it.id }) { sess ->
                    ElevateCard(contentPadding = 12.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = ElevatePurple)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sess.title, style = MaterialTheme.typography.titleMedium)
                                val pages = if (sess.pagesRead > 0) " • ${sess.pagesRead} pages" else ""
                                Text("${sess.durationMinutes} min$pages • ${DateUtilsFr.formatShortDate(sess.epochDay)}", style = MaterialTheme.typography.labelSmall, color = extra.subtleText)
                            }
                            IconButton(onClick = { onDeleteSession(sess) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Supprimer", tint = extra.subtleText, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddSubject) {
        var name by remember { mutableStateOf("") }
        var lessons by remember { mutableStateOf("10") }
        var hours by remember { mutableStateOf("12") }
        AlertDialog(
            onDismissRequest = { showAddSubject = false },
            title = { Text("Nouvelle matière") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nom *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = lessons, onValueChange = { lessons = it.filter(Char::isDigit) }, label = { Text("Nb leçons") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = hours, onValueChange = { hours = it.replace(",", ".") }, label = { Text("Heures cibles") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = name.isNotBlank(), onClick = {
                    onSaveSubject(StudySubjectEntity(name = name.trim(), totalLessons = lessons.toIntOrNull() ?: 10, targetHours = hours.toDoubleOrNull() ?: 10.0))
                    showAddSubject = false
                }) { Text("Ajouter") }
            },
            dismissButton = { TextButton(onClick = { showAddSubject = false }) { Text("Annuler") } }
        )
    }

    if (showAddSession) {
        var title by remember { mutableStateOf("") }
        var minutes by remember { mutableStateOf("30") }
        var pages by remember { mutableStateOf("0") }
        AlertDialog(
            onDismissRequest = { showAddSession = false },
            title = { Text("Enregistrer une session") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Sujet ou livre *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = minutes, onValueChange = { minutes = it.filter(Char::isDigit) }, label = { Text("Minutes") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = pages, onValueChange = { pages = it.filter(Char::isDigit) }, label = { Text("Pages lues") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = title.isNotBlank(), onClick = {
                    onSaveSession(StudySessionEntity(title = title.trim(), durationMinutes = minutes.toIntOrNull() ?: 30, pagesRead = pages.toIntOrNull() ?: 0, epochDay = state.today))
                    showAddSession = false
                }) { Text("Ajouter") }
            },
            dismissButton = { TextButton(onClick = { showAddSession = false }) { Text("Annuler") } }
        )
    }

    subjectToDelete?.let { s ->
        ConfirmDeleteDialog(
            title = "Supprimer la matière ?",
            message = "« ${s.name} » sera supprimée.",
            onConfirm = { onDeleteSubject(s); subjectToDelete = null },
            onDismiss = { subjectToDelete = null }
        )
    }
}
