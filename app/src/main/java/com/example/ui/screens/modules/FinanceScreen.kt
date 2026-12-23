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
import androidx.compose.material.icons.rounded.Delete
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
import com.example.data.db.FinanceTransactionEntity
import com.example.data.db.SavingsGoalEntity
import com.example.data.repository.ElevateCatalogs
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.ElevateCard
import com.example.ui.components.MetricPill
import com.example.ui.components.ModuleTopBar
import com.example.ui.components.SimpleBarChart
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevatePurple
import com.example.ui.theme.ElevateThemeExtras
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.ElevateUiState
import com.example.util.DateUtilsFr

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FinanceScreen(
    state: ElevateUiState,
    onBack: () -> Unit,
    onSaveTransaction: (FinanceTransactionEntity) -> Unit,
    onDeleteTransaction: (FinanceTransactionEntity) -> Unit,
    onSaveBudget: (String, Double) -> Unit,
    onSaveSavingsGoal: (SavingsGoalEntity) -> Unit,
    onUpdateSavingsGoal: (SavingsGoalEntity) -> Unit,
    onDeleteSavingsGoal: (SavingsGoalEntity) -> Unit
) {
    val extra = ElevateThemeExtras.colors
    val currentMonth = DateUtilsFr.monthYearKey(state.today)
    val monthTxs = state.transactions.filter { DateUtilsFr.monthYearKey(it.epochDay) == currentMonth }
    val income = monthTxs.filter { it.isIncome }.sumOf { it.amount }
    val expenses = monthTxs.filter { !it.isIncome }.sumOf { it.amount }
    val balance = income - expenses

    val expenseByCat = monthTxs.filter { !it.isIncome }
        .groupBy { it.category }
        .mapValues { (_, list) -> list.sumOf { it.amount }.toFloat() }

    var showAddTx by remember { mutableStateOf(false) }
    var showAddBudget by remember { mutableStateOf(false) }
    var showAddSaving by remember { mutableStateOf(false) }
    var txToDelete by remember { mutableStateOf<FinanceTransactionEntity?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddTx = true },
                containerColor = SuccessGreen,
                contentColor = PureWhite
            ) { Icon(Icons.Rounded.Add, contentDescription = "Ajouter une transaction") }
        }
    ) { inner ->
        Column(modifier = Modifier.fillMaxSize().padding(inner)) {
            ModuleTopBar(title = "Finances personnelles", subtitle = "100 % local • Aucune connexion bancaire", onBack = onBack)
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        MetricPill("Revenus", DateUtilsFr.formatCurrency(income), SuccessGreen, Modifier.weight(1f))
                        MetricPill("Dépenses", DateUtilsFr.formatCurrency(expenses), ErrorRose, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                    ElevateCard {
                        Text("Solde du mois", style = MaterialTheme.typography.labelMedium, color = extra.subtleText)
                        Text(
                            text = DateUtilsFr.formatCurrency(balance),
                            style = MaterialTheme.typography.displayMedium,
                            color = if (balance >= 0) SuccessGreen else ErrorRose
                        )
                    }
                }

                if (expenseByCat.isNotEmpty()) {
                    item {
                        ElevateCard {
                            Text("Répartition des dépenses", style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.height(12.dp))
                            SimpleBarChart(
                                labels = expenseByCat.keys.map { it.take(5) },
                                values = expenseByCat.values.toList(),
                                barColor = ElectricBlue,
                                secondaryColor = ElevatePurple,
                                height = 120.dp
                            )
                        }
                    }
                }

                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Budgets mensuels", style = MaterialTheme.typography.titleLarge)
                        TextButton(onClick = { showAddBudget = true }) { Text("+ Budget") }
                    }
                }
                if (state.budgets.isEmpty()) {
                    item { ElevateCard { Text("Définissez une limite mensuelle par catégorie.", color = extra.subtleText) } }
                } else {
                    items(state.budgets, key = { it.category }) { b ->
                        val spent = expenseByCat[b.category]?.toDouble() ?: 0.0
                        val frac = if (b.monthlyLimit <= 0) 0f else (spent / b.monthlyLimit).toFloat().coerceIn(0f, 1f)
                        ElevateCard(contentPadding = 12.dp) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(b.category, style = MaterialTheme.typography.titleMedium)
                                Text("${DateUtilsFr.formatCurrency(spent)} / ${DateUtilsFr.formatCurrency(b.monthlyLimit)}", style = MaterialTheme.typography.labelSmall, color = extra.subtleText)
                            }
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { frac },
                                modifier = Modifier.fillMaxWidth().height(6.dp),
                                color = if (spent > b.monthlyLimit) ErrorRose else ElectricBlue
                            )
                        }
                    }
                }

                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Objectifs d'épargne", style = MaterialTheme.typography.titleLarge)
                        TextButton(onClick = { showAddSaving = true }) { Text("+ Épargne") }
                    }
                }
                items(state.savingsGoals, key = { it.id }) { s ->
                    val frac = if (s.targetAmount <= 0) 0f else (s.currentAmount / s.targetAmount).toFloat().coerceIn(0f, 1f)
                    ElevateCard(contentPadding = 12.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                Text("${DateUtilsFr.formatCurrency(s.currentAmount)} / ${DateUtilsFr.formatCurrency(s.targetAmount)}", style = MaterialTheme.typography.labelSmall, color = extra.subtleText)
                            }
                            TextButton(onClick = { onUpdateSavingsGoal(s.copy(currentAmount = s.currentAmount + 25.0)) }) { Text("+25 €") }
                            IconButton(onClick = { onDeleteSavingsGoal(s) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Supprimer", tint = extra.subtleText, modifier = Modifier.size(18.dp))
                            }
                        }
                        LinearProgressIndicator(progress = { frac }, modifier = Modifier.fillMaxWidth().height(6.dp), color = SuccessGreen)
                    }
                }

                item { Text("Dernières transactions", style = MaterialTheme.typography.titleLarge) }
                if (state.transactions.isEmpty()) {
                    item { ElevateCard { Text("Aucune transaction enregistrée. Touchez + pour commencer.", color = extra.subtleText) } }
                } else {
                    items(state.transactions, key = { it.id }) { tx ->
                        ElevateCard(contentPadding = 12.dp) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tx.title, style = MaterialTheme.typography.titleMedium)
                                    Text("${tx.category} • ${DateUtilsFr.formatShortDate(tx.epochDay)}", style = MaterialTheme.typography.labelSmall, color = extra.subtleText)
                                }
                                Text(
                                    text = (if (tx.isIncome) "+" else "-") + DateUtilsFr.formatCurrency(tx.amount),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (tx.isIncome) SuccessGreen else ErrorRose
                                )
                                IconButton(onClick = { txToDelete = tx }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Supprimer", tint = extra.subtleText, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddTx) {
        var title by remember { mutableStateOf("") }
        var amount by remember { mutableStateOf("") }
        var isIncome by remember { mutableStateOf(false) }
        var category by remember { mutableStateOf("Alimentation") }
        AlertDialog(
            onDismissRequest = { showAddTx = false },
            title = { Text("Nouvelle transaction") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = !isIncome, onClick = { isIncome = false }, label = { Text("Dépense") })
                        FilterChip(selected = isIncome, onClick = { isIncome = true; category = "Salaire" }, label = { Text("Revenu") })
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Libellé *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = amount, onValueChange = { amount = it.replace(",", ".") }, label = { Text("Montant (€) *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ElevateCatalogs.financeCategories.forEach { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                        }
                    }
                }
            },
            confirmButton = {
                val parsed = amount.toDoubleOrNull()
                TextButton(enabled = title.isNotBlank() && parsed != null && parsed > 0, onClick = {
                    onSaveTransaction(FinanceTransactionEntity(title = title.trim(), amount = parsed!!, isIncome = isIncome, category = category, epochDay = state.today))
                    showAddTx = false
                }) { Text("Enregistrer") }
            },
            dismissButton = { TextButton(onClick = { showAddTx = false }) { Text("Annuler") } }
        )
    }

    if (showAddBudget) {
        var category by remember { mutableStateOf("Alimentation") }
        var limit by remember { mutableStateOf("300") }
        AlertDialog(
            onDismissRequest = { showAddBudget = false },
            title = { Text("Définir un budget") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ElevateCatalogs.financeCategories.filter { it != "Salaire" }.forEach { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                        }
                    }
                    OutlinedTextField(value = limit, onValueChange = { limit = it.replace(",", ".") }, label = { Text("Plafond mensuel (€)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                val parsed = limit.toDoubleOrNull()
                TextButton(enabled = parsed != null && parsed > 0, onClick = {
                    onSaveBudget(category, parsed!!)
                    showAddBudget = false
                }) { Text("Enregistrer") }
            },
            dismissButton = { TextButton(onClick = { showAddBudget = false }) { Text("Annuler") } }
        )
    }

    if (showAddSaving) {
        var title by remember { mutableStateOf("") }
        var target by remember { mutableStateOf("1000") }
        AlertDialog(
            onDismissRequest = { showAddSaving = false },
            title = { Text("Objectif d'épargne") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Ex. : Fonds de sécurité") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = target, onValueChange = { target = it.replace(",", ".") }, label = { Text("Montant cible (€)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                val parsed = target.toDoubleOrNull()
                TextButton(enabled = title.isNotBlank() && parsed != null && parsed > 0, onClick = {
                    onSaveSavingsGoal(SavingsGoalEntity(title = title.trim(), targetAmount = parsed!!))
                    showAddSaving = false
                }) { Text("Créer") }
            },
            dismissButton = { TextButton(onClick = { showAddSaving = false }) { Text("Annuler") } }
        )
    }

    txToDelete?.let { t ->
        ConfirmDeleteDialog(
            title = "Supprimer la transaction ?",
            message = "« ${t.title} » sera supprimée.",
            onConfirm = { onDeleteTransaction(t); txToDelete = null },
            onDismiss = { txToDelete = null }
        )
    }
}
