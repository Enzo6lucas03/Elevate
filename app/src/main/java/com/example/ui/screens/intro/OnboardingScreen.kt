package com.example.ui.screens.intro

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.repository.ElevateCatalogs
import com.example.ui.components.ElevateCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevateThemeExtras

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    onComplete: (
        name: String,
        mainGoal: String,
        focusAreas: List<String>,
        wakeTime: String,
        sleepTime: String,
        dailyMinutes: Int,
        motivation: String
    ) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    var mainGoal by remember { mutableStateOf("") }
    val selectedAreas = remember { mutableStateListOf("Discipline", "Productivité") }
    var wakeTime by remember { mutableStateOf("07:00") }
    var sleepTime by remember { mutableStateOf("23:00") }
    var dailyMinutes by remember { mutableIntStateOf(30) }
    var motivation by remember { mutableStateOf("") }

    val totalSteps = 3
    val extra = ElevateThemeExtras.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Étape ${step + 1} sur $totalSteps",
                style = MaterialTheme.typography.labelLarge,
                color = extra.subtleText
            )
            TextButton(
                onClick = {
                    onComplete(name, mainGoal, selectedAreas.toList(), wakeTime, sleepTime, dailyMinutes, motivation)
                },
                modifier = Modifier.testTag("onboarding_skip_button")
            ) {
                Text("Passer", color = MaterialTheme.colorScheme.primary)
            }
        }

        LinearProgressIndicator(
            progress = { (step + 1).toFloat() / totalSteps.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = ElectricBlue,
            trackColor = extra.cardBorder.copy(alpha = 0.5f)
        )

        Spacer(Modifier.height(20.dp))

        Box(modifier = Modifier.weight(1f)) {
            AnimatedContent(targetState = step, label = "onboarding_step") { currentStep ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    when (currentStep) {
                        0 -> {
                            Text(
                                text = "Personnalisons votre espace",
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Ces réponses restent strictement sur votre téléphone. Aucune création de compte n'est requise.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = extra.subtleText
                            )
                            ElevateCard {
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = { Text("Votre prénom (optionnel)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("onboarding_name_input")
                                )
                                Spacer(Modifier.height(14.dp))
                                OutlinedTextField(
                                    value = mainGoal,
                                    onValueChange = { mainGoal = it },
                                    label = { Text("Quel est votre objectif principal ?") },
                                    placeholder = { Text("Ex. : Devenir plus constant et reprendre le sport") },
                                    minLines = 2,
                                    maxLines = 4,
                                    modifier = Modifier.fillMaxWidth().testTag("onboarding_goal_input")
                                )
                            }
                        }
                        1 -> {
                            Text(
                                text = "Quels domaines voulez-vous élever ?",
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Sélectionnez les piliers qui guideront votre tableau de bord.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = extra.subtleText
                            )
                            ElevateCard {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ElevateCatalogs.lifeAreas.forEach { area ->
                                        val isSelected = area in selectedAreas
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = {
                                                if (isSelected) selectedAreas.remove(area)
                                                else selectedAreas.add(area)
                                            },
                                            label = { Text(area) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = ElectricBlue.copy(alpha = 0.22f),
                                                selectedLabelColor = MaterialTheme.colorScheme.onBackground
                                            )
                                        )
                                    }
                                }
                            }
                            ElevateCard {
                                Text(
                                    text = "Temps disponible par jour : $dailyMinutes min",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Slider(
                                    value = dailyMinutes.toFloat(),
                                    onValueChange = { dailyMinutes = (it / 5).toInt() * 5 },
                                    valueRange = 10f..180f
                                )
                                Text(
                                    text = "Commencez modestement pour ancrer une vraie régularité.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = extra.subtleText
                                )
                            }
                        }
                        else -> {
                            Text(
                                text = "Votre rythme et votre pourquoi",
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Définissez vos horaires habituels et ce qui vous pousse à avancer.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = extra.subtleText
                            )
                            ElevateCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    OutlinedTextField(
                                        value = wakeTime,
                                        onValueChange = { wakeTime = it },
                                        label = { Text("Réveil") },
                                        placeholder = { Text("07:00") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = sleepTime,
                                        onValueChange = { sleepTime = it },
                                        label = { Text("Coucher") },
                                        placeholder = { Text("23:00") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Spacer(Modifier.height(14.dp))
                                OutlinedTextField(
                                    value = motivation,
                                    onValueChange = { motivation = it },
                                    label = { Text("Qu'est-ce qui vous motive ? (optionnel)") },
                                    placeholder = { Text("Ex. : Être fier de mes progrès et bâtir mon avenir") },
                                    minLines = 3,
                                    modifier = Modifier.fillMaxWidth().testTag("onboarding_motivation_input")
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (step > 0) {
                OutlinedButton(
                    onClick = { step-- },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(0.42f).height(54.dp)
                ) {
                    Text("Retour", fontWeight = FontWeight.SemiBold)
                }
            }
            GradientPrimaryButton(
                text = if (step < totalSteps - 1) "Continuer" else "Accéder au tableau de bord",
                onClick = {
                    if (step < totalSteps - 1) step++
                    else onComplete(name, mainGoal, selectedAreas.toList(), wakeTime, sleepTime, dailyMinutes, motivation)
                },
                modifier = Modifier.weight(if (step > 0) 0.58f else 1f),
                testTag = "onboarding_next_button"
            )
        }
    }
}
