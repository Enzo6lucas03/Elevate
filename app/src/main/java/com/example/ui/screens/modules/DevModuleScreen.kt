package com.example.ui.screens.modules

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.repository.DevTopic
import com.example.data.repository.ElevateCatalogs
import com.example.ui.components.ElevateCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.ModuleTopBar
import com.example.ui.components.StatBadge
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevateThemeExtras
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.ElevateUiState

@Composable
fun DevModuleScreen(
    state: ElevateUiState,
    onBack: () -> Unit,
    onToggleLesson: (topicId: String, lessonId: String) -> Unit,
    onMarkExerciseDone: (topicId: String) -> Unit,
    onSaveReflection: (topicId: String, note: String) -> Unit
) {
    var selectedTopic by remember { mutableStateOf<DevTopic?>(null) }

    BackHandler(enabled = selectedTopic != null) { selectedTopic = null }

    val topic = selectedTopic
    if (topic == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            ModuleTopBar(title = "Développement personnel", subtitle = "10 piliers essentiels à maîtriser", onBack = onBack)
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(ElevateCatalogs.devTopics, key = { it.id }) { item ->
                    val prog = state.devProgress.firstOrNull { it.topicId == item.id }
                    val completedIds = prog?.completedLessonsCsv?.split(",")?.filter { it.isNotBlank() }?.toSet().orEmpty()
                    val fraction = if (item.lessons.isEmpty()) 0f else completedIds.size.toFloat() / item.lessons.size.toFloat()
                    val doneToday = prog?.lastExerciseEpochDay == state.today

                    ElevateCard(onClick = { selectedTopic = item }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(item.title, style = MaterialTheme.typography.titleLarge)
                                    if (doneToday) StatBadge("Fait aujourd'hui", SuccessGreen)
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(item.subtitle, style = MaterialTheme.typography.bodyMedium, color = ElevateThemeExtras.colors.subtleText)
                            }
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = ElevateThemeExtras.colors.subtleText)
                        }
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { fraction },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                            color = if (fraction >= 1f) SuccessGreen else ElectricBlue,
                            trackColor = ElevateThemeExtras.colors.cardBorder.copy(alpha = 0.5f)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${completedIds.size}/${item.lessons.size} leçons terminées",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElevateThemeExtras.colors.subtleText
                        )
                    }
                }
            }
        }
    } else {
        val prog = state.devProgress.firstOrNull { it.topicId == topic.id }
        val completedIds = prog?.completedLessonsCsv?.split(",")?.filter { it.isNotBlank() }?.toSet().orEmpty()
        val doneToday = prog?.lastExerciseEpochDay == state.today
        var reflection by remember(topic.id, prog?.reflectionNote) { mutableStateOf(prog?.reflectionNote ?: "") }

        Column(modifier = Modifier.fillMaxSize()) {
            ModuleTopBar(title = topic.title, subtitle = topic.subtitle, onBack = { selectedTopic = null })
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    ElevateCard {
                        Text("Comprendre le principe", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(6.dp))
                        Text(topic.explanation, style = MaterialTheme.typography.bodyLarge, color = ElevateThemeExtras.colors.subtleText)
                    }
                }

                item {
                    Text("Leçons pratiques", style = MaterialTheme.typography.titleLarge)
                }
                items(topic.lessons, key = { it.id }) { lesson ->
                    val checked = lesson.id in completedIds
                    ElevateCard(onClick = { onToggleLesson(topic.id, lesson.id) }) {
                        Row(verticalAlignment = Alignment.Top) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { onToggleLesson(topic.id, lesson.id) }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(lesson.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                Spacer(Modifier.height(4.dp))
                                Text(lesson.content, style = MaterialTheme.typography.bodyMedium, color = ElevateThemeExtras.colors.subtleText)
                            }
                        }
                    }
                }

                item {
                    ElevateCard {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Exercice du jour", style = MaterialTheme.typography.titleLarge)
                            if (doneToday) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Validé", tint = SuccessGreen)
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(topic.dailyExercise, style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(12.dp))
                        GradientPrimaryButton(
                            text = if (doneToday) "Exercice validé aujourd'hui" else "Valider l'exercice du jour",
                            enabled = !doneToday,
                            onClick = { onMarkExerciseDone(topic.id) }
                        )
                    }
                }

                item {
                    ElevateCard {
                        Text("Question de réflexion", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(6.dp))
                        Text(topic.reflectionQuestion, style = MaterialTheme.typography.bodyMedium, color = ElectricBlue)
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = reflection,
                            onValueChange = { reflection = it },
                            label = { Text("Votre réponse personnelle") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        GradientPrimaryButton(
                            text = "Enregistrer ma réflexion",
                            onClick = { onSaveReflection(topic.id, reflection) }
                        )
                    }
                }
            }
        }
    }
}
