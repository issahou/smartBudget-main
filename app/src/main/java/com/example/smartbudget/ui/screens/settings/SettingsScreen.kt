package com.example.smartbudget.ui.screens.settings

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.smartbudget.data.repository.expenseRepository
import kotlinx.coroutines.launch
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    onCategoriesChanged: () -> Unit = {}
) {
    val context = LocalContext.current
    var selectedCurrency by remember { mutableStateOf(expenseRepository.selectedCurrency) }
    var categoriesRefreshKey by remember { mutableIntStateOf(0) }
    var expensesRefreshKey by remember { mutableIntStateOf(0) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var showAllCategories by remember { mutableStateOf(false) }
    var newCategoryName by remember { mutableStateOf("") }
    var newCategoryIcon by remember { mutableStateOf("💼") }
    var showBudgetDialog by remember { mutableStateOf(false) }
    var selectedBudgetCategory by remember { mutableStateOf<Long?>(null) }
    var budgetAmount by remember { mutableStateOf("") }
    
    // File picker pour importer des dépenses
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            try {
                context.contentResolver.openInputStream(it)?.bufferedReader()?.use { reader ->
                    val csvContent = reader.readText()
                    val importedCount = expenseRepository.importFromCsv(csvContent)
                    expensesRefreshKey += 1
                    onCategoriesChanged()
                    Toast.makeText(context, "$importedCount dépenses importées", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Erreur d'import: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    val calendar = Calendar.getInstance()
    val currentYear = calendar.get(Calendar.YEAR)
    val currentMonth = calendar.get(Calendar.MONTH) + 1
    
    categoriesRefreshKey
    
    val categories = try {
        if (showAllCategories) expenseRepository.getAllCategories() else expenseRepository.getActiveCategories()
    } catch (e: Exception) {
        emptyList()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(16.dp)
    ) {
        Text(
            text = "Paramètres",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Catégories", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !showAllCategories,
                        onClick = { showAllCategories = false },
                        label = { Text("Actives") }
                    )
                    FilterChip(
                        selected = showAllCategories,
                        onClick = { showAllCategories = true },
                        label = { Text("Voir tout") }
                    )
                }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories, key = { it.id }) { category ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${category.icon} ${category.name}")
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Switch(
                                    checked = category.isActive,
                                    onCheckedChange = { isActive ->
                                        try {
                                            expenseRepository.setCategoryActive(category.id, isActive)
                                            categoriesRefreshKey += 1
                                            onCategoriesChanged()
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Erreur: ${e.message}", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                )
                                TextButton(onClick = {
                                    try {
                                        expenseRepository.deleteCategory(category.id)
                                        categoriesRefreshKey += 1
                                        onCategoriesChanged()
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Erreur: ${e.message}", Toast.LENGTH_SHORT).show()
                                    }
                                }) {
                                    Text("Supprimer", color = Color.Red)
                                }
                            }
                        }
                    }
                }
                AssistChip(
                    onClick = { showAddCategoryDialog = true },
                    label = { Text("+ Ajouter catégorie") }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Devise", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("MAD", "EUR", "USD").forEach { currency ->
                        FilterChip(
                            selected = selectedCurrency == currency,
                            onClick = {
                                selectedCurrency = currency
                                expenseRepository.setCurrency(currency)
                            },
                            label = { Text(currency) }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Export & Import", fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = {
                            try {
                                val csv = expenseRepository.exportToCsv()
                                // Sauvegarder dans le dossier Téléchargements
                                val downloadsDir = android.os.Environment.getExternalStoragePublicDirectory(
                                    android.os.Environment.DIRECTORY_DOWNLOADS
                                )
                                val fileName = "smartbudget_export_${System.currentTimeMillis()}.csv"
                                val file = java.io.File(downloadsDir, fileName)
                                file.writeText(csv)
                                Toast.makeText(context, "Exporté dans: Downloads/$fileName", Toast.LENGTH_LONG).show()
                            } catch (e: Exception) {
                                Toast.makeText(context, "Erreur d'export: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    ) {
                        Text("📤 Exporter")
                    }
                    Button(
                        onClick = {
                            importLauncher.launch("text/csv")
                        }
                    ) {
                        Text("📥 Importer")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Budgets mensuels", fontWeight = FontWeight.SemiBold)
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(150.dp)
                ) {
                    items(categories.take(5)) { category ->
                        val budget = try {
                            expenseRepository.getMonthlyBudget(category.id, currentYear, currentMonth)
                        } catch (e: Exception) { 0.0 }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${category.icon} ${category.name}")
                            TextButton(onClick = {
                                selectedBudgetCategory = category.id
                                budgetAmount = if (budget > 0) budget.toString() else ""
                                showBudgetDialog = true
                            }) {
                                Text(if (budget > 0) "${budget.toInt()} MAD" else "Définir")
                            }
                        }
                    }
                }
                AssistChip(
                    onClick = {
                        Toast.makeText(context, "Sélectionnez une catégorie ci-dessous pour définir son budget", Toast.LENGTH_SHORT).show()
                    },
                    label = { Text("+ Définir budget") }
                )
            }
        }
    }

    if (showAddCategoryDialog) {
        AlertDialog(
            onDismissRequest = { showAddCategoryDialog = false },
            title = { Text("Ajouter une catégorie") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newCategoryName,
                        onValueChange = { newCategoryName = it },
                        label = { Text("Nom") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newCategoryIcon,
                        onValueChange = { newCategoryIcon = it },
                        label = { Text("Icône (emoji)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = newCategoryName.trim().isNotEmpty(),
                    onClick = {
                        expenseRepository.addCategory(newCategoryName, newCategoryIcon)
                        categoriesRefreshKey += 1
                        onCategoriesChanged()
                        newCategoryName = ""
                        newCategoryIcon = "💼"
                        showAddCategoryDialog = false
                    }
                ) {
                    Text("Ajouter")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddCategoryDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }

    if (showBudgetDialog && selectedBudgetCategory != null) {
        AlertDialog(
            onDismissRequest = { showBudgetDialog = false },
            title = { Text("Définir le budget") },
            text = {
                OutlinedTextField(
                    value = budgetAmount,
                    onValueChange = { budgetAmount = it },
                    label = { Text("Montant (MAD)") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        try {
                            val amount = budgetAmount.toDoubleOrNull() ?: 0.0
                            if (amount > 0 && selectedBudgetCategory != null) {
                                expenseRepository.setMonthlyBudget(selectedBudgetCategory!!, currentYear, currentMonth, amount)
                                categoriesRefreshKey += 1
                            }
                            showBudgetDialog = false
                        } catch (e: Exception) {
                            Toast.makeText(context, "Erreur: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Enregistrer")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBudgetDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}

