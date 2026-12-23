package com.example.ui.screens.main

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.ui.components.ElevateCard
import com.example.ui.components.ModuleTopBar
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevatePurple
import com.example.ui.theme.ElevateThemeExtras
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.SubModule

private data class HubEntry(
    val module: SubModule,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
fun MoreHubScreen(
    spiritualityEnabled: Boolean,
    onBack: () -> Unit,
    onOpenModule: (SubModule) -> Unit
) {
    val entries = buildList {
        add(HubEntry(SubModule.DEVELOPMENT, "Développement personnel", "10 piliers, leçons et exercices quotidiens", Icons.Rounded.Psychology, ElectricBlue))
        add(HubEntry(SubModule.PLANNER, "Planificateur quotidien", "Routines matin, après-midi et soir", Icons.Rounded.CalendarMonth, ElevatePurple))
        add(HubEntry(SubModule.HEALTH, "Santé & Sport", "Entraînements, hydratation, sommeil et exercices", Icons.Rounded.FitnessCenter, SuccessGreen))
        add(HubEntry(SubModule.LEARNING, "Éducation & Apprentissage", "Matières, lecture, sessions et minuteur", Icons.Rounded.MenuBook, ElectricBlue))
        add(HubEntry(SubModule.FINANCE, "Finances personnelles", "Revenus, dépenses, budgets et épargne locale", Icons.Rounded.AccountBalanceWallet, SuccessGreen))
        add(HubEntry(SubModule.WELLNESS, "Bien-être mental", "Humeur, respiration guidée et relaxation", Icons.Rounded.SelfImprovement, ElevatePurple))
        if (spiritualityEnabled) {
            add(HubEntry(SubModule.SPIRITUALITY, "Spiritualité & Valeurs", "Réflexions, principes et journal de gratitude", Icons.Rounded.AutoAwesome, ElectricBlue))
        }
        add(HubEntry(SubModule.STATS, "Statistiques & Progrès", "Graphiques basés sur vos données réelles", Icons.Rounded.Analytics, ElevatePurple))
        add(HubEntry(SubModule.REMINDERS, "Rappels & Notifications", "Configurez vos alertes locales quotidiennes", Icons.Rounded.NotificationsActive, ElectricBlue))
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ModuleTopBar(title = "Tous les modules", subtitle = "Accès complet à votre écosystème ELEVATE", onBack = onBack)
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(entries) { entry ->
                ElevateCard(onClick = { onOpenModule(entry.module) }) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier.size(46.dp).clip(CircleShape).background(entry.accent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(entry.icon, contentDescription = null, tint = entry.accent, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                            Spacer(Modifier.height(2.dp))
                            Text(entry.subtitle, style = MaterialTheme.typography.bodyMedium, color = ElevateThemeExtras.colors.subtleText)
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = ElevateThemeExtras.colors.subtleText)
                    }
                }
            }
        }
    }
}
