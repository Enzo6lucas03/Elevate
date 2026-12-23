package com.example.ui.screens.modules

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.ElevateCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.ModuleTopBar
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevatePurple
import com.example.ui.theme.ElevateThemeExtras
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.ElevateUiState
import kotlinx.coroutines.delay

@Composable
fun MentalWellnessScreen(
    state: ElevateUiState,
    onBack: () -> Unit,
    onSaveMood: (moodScore: Int, stressLevel: Int, note: String) -> Unit
) {
    val extra = ElevateThemeExtras.colors
    var mood by remember(state.todayMood?.moodScore) { mutableIntStateOf(state.todayMood?.moodScore ?: 3) }
    var stress by remember(state.todayMood?.stressLevel) { mutableIntStateOf(state.todayMood?.stressLevel ?: 3) }
    var note by remember(state.todayMood?.note) { mutableStateOf(state.todayMood?.note ?: "") }

    var breathingActive by remember { mutableStateOf(false) }
    var phaseIndex by remember { mutableIntStateOf(0) }
    val phases = listOf("Inspirez (4s)" to 1.25f, "Retenez (4s)" to 1.25f, "Expirez (4s)" to 0.78f, "Pause (4s)" to 0.78f)

    LaunchedEffect(breathingActive) {
        while (breathingActive) {
            delay(4000)
            phaseIndex = (phaseIndex + 1) % phases.size
        }
    }

    val targetScale = if (breathingActive) phases[phaseIndex].second else 0.92f
    val circleScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = if (breathingActive) 3800 else 600),
        label = "breath_scale"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        ModuleTopBar(title = "Bien-être mental", subtitle = "Calme, respiration et clarté", onBack = onBack)
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Box(modifier = Modifier.fillMaxWidth().height(130.dp).clip(RoundedCornerShape(20.dp))) {
                    Image(
                        painter = painterResource(id = R.drawable.img_wellness_calm),
                        contentDescription = "Lac de montagne apaisant au crépuscule",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            item {
                ElevateCard {
                    Text("Exercice de respiration carrée (4-4-4-4)", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(14.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(116.dp)
                                .scale(circleScale)
                                .background(
                                    Brush.radialGradient(listOf(ElectricBlue.copy(alpha = 0.85f), ElevatePurple.copy(alpha = 0.45f))),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (breathingActive) phases[phaseIndex].first else "Prêt",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    GradientPrimaryButton(
                        text = if (breathingActive) "Arrêter l'exercice" else "Commencer à respirer",
                        onClick = {
                            breathingActive = !breathingActive
                            if (breathingActive) phaseIndex = 0
                        }
                    )
                }
            }

            item {
                ElevateCard {
                    Text("Bilan humeur & stress du jour", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(10.dp))
                    Text("Humeur : $mood / 5", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        (1..5).forEach { s ->
                            FilterChip(selected = mood == s, onClick = { mood = s }, label = { Text("$s") })
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Niveau de stress : $stress / 5", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        (1..5).forEach { s ->
                            FilterChip(selected = stress == s, onClick = { stress = s }, label = { Text("$s") })
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Ce que je ressens maintenant") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    GradientPrimaryButton(
                        text = "Enregistrer mon état",
                        onClick = { onSaveMood(mood, stress, note) }
                    )
                }
            }

            item {
                ElevateCard {
                    Text("Réflexion guidée anti-stress", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "1. Nommez ce qui vous préoccupe en une phrase.\n2. Distinguez ce qui dépend de vous aujourd'hui.\n3. Choisissez une petite action apaisante pour les 15 prochaines minutes.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extra.subtleText
                    )
                }
            }

            item {
                Text(
                    text = "Avertissement : ce module est dédié au bien-être général et ne remplace en aucun cas un suivi médical ou psychologique professionnel.",
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.subtleText
                )
            }
        }
    }
}
