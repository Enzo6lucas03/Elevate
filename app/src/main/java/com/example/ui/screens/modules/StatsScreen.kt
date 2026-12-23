package com.example.ui.screens.modules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.ElevateCard
import com.example.ui.components.MetricPill
import com.example.ui.components.ModuleTopBar
import com.example.ui.components.SimpleBarChart
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevatePurple
import com.example.ui.theme.ElevateThemeExtras
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.ElevateUiState
import com.example.util.DateUtilsFr

@Composable
fun StatsScreen(
    state: ElevateUiState,
    onBack: () -> Unit
) {
    val extra = ElevateThemeExtras.colors
    val last7 = DateUtilsFr.lastDays(7, state.today)
    val last30 = DateUtilsFr.lastDays(30, state.today)

    val habitRate7 = if (state.habits.isEmpty()) 0f else {
        val done = state.habits.sumOf { h -> last7.count { d -> state.isHabitDoneOn(h.id, d) } }
        done.toFloat() / (state.habits.size * 7).toFloat()
    }
    val habitRate30 = if (state.habits.isEmpty()) 0f else {
        val done = state.habits.sumOf { h -> last30.count { d -> state.isHabitDoneOn(h.id, d) } }
        done.toFloat() / (state.habits.size * 30).toFloat()
    }

    val goalsCompleted = state.goals.count { it.isCompleted }
    val studyMinutes7 = state.studySessions.filter { it.epochDay in last7 }.sumOf { it.durationMinutes }
    val workoutMinutes7 = state.workouts.filter { it.epochDay in last7 }.sumOf { it.durationMinutes }
    val totalSavingsCurrent = state.savingsGoals.sumOf { it.currentAmount }
    val totalSavingsTarget = state.savingsGoals.sumOf { it.targetAmount }

    val dailyHabitSeries = last7.map { day ->
        if (state.habits.isEmpty()) 0f
        else state.habits.count { state.isHabitDoneOn(it.id, day) }.toFloat() / state.habits.size.toFloat() * 100f
    }
    val dailyStudySeries = last7.map { day ->
        state.studySessions.filter { it.epochDay == day }.sumOf { it.durationMinutes }.toFloat()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ModuleTopBar(title = "Statistiques & Progrès", subtitle = "Données réelles uniquement", onBack = onBack)
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                ElevateCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        CircularProgressRing(progress = state.dailyProgressFraction, size = 90.dp, subLabel = "Jour")
                        CircularProgressRing(progress = habitRate7, size = 90.dp, subLabel = "7 jours")
                        CircularProgressRing(progress = habitRate30, size = 90.dp, subLabel = "30 jours")
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricPill("Objectifs atteints", "$goalsCompleted/${state.goals.size}", SuccessGreen, Modifier.weight(1f))
                    MetricPill("Étude (7 j)", "${studyMinutes7 / 60} h ${studyMinutes7 % 60} m", ElectricBlue, Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricPill("Sport (7 j)", "$workoutMinutes7 min", ElevatePurple, Modifier.weight(1f))
                    MetricPill("Journal", "${state.journalEntries.size} entrées", ElectricBlue, Modifier.weight(1f))
                }
            }

            item {
                ElevateCard {
                    Text("Régularité des habitudes (7 jours)", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(10.dp))
                    if (state.habits.isEmpty()) {
                        Text("Aucune habitude enregistrée pour le moment.", color = extra.subtleText)
                    } else {
                        SimpleBarChart(
                            labels = last7.map { DateUtilsFr.formatDayInitial(it) },
                            values = dailyHabitSeries,
                            height = 135.dp
                        )
                    }
                }
            }

            item {
                ElevateCard {
                    Text("Minutes d'étude (7 jours)", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(10.dp))
                    if (studyMinutes7 == 0) {
                        Text("Aucune session d'étude enregistrée cette semaine.", color = extra.subtleText)
                    } else {
                        SimpleBarChart(
                            labels = last7.map { DateUtilsFr.formatDayInitial(it) },
                            values = dailyStudySeries,
                            barColor = ElevatePurple,
                            secondaryColor = ElectricBlue,
                            height = 135.dp
                        )
                    }
                }
            }

            item {
                ElevateCard {
                    Text("Progression globale de l'épargne", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(6.dp))
                    if (totalSavingsTarget <= 0) {
                        Text("Aucun objectif d'épargne défini dans le module Finances.", color = extra.subtleText)
                    } else {
                        val frac = (totalSavingsCurrent / totalSavingsTarget).toFloat().coerceIn(0f, 1f)
                        Text(
                            "${DateUtilsFr.formatCurrency(totalSavingsCurrent)} / ${DateUtilsFr.formatCurrency(totalSavingsTarget)} (${(frac * 100).toInt()} %)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = extra.subtleText
                        )
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(progress = { frac }, modifier = Modifier.fillMaxWidth().height(8.dp), color = SuccessGreen)
                    }
                }
            }
        }
    }
}
