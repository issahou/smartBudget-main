package com.example.smartbudget

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartbudget.data.model.Expense
import com.example.smartbudget.data.repository.expenseRepository
import com.example.smartbudget.ui.screens.expenses.AddEditExpenseSheet
import com.example.smartbudget.ui.screens.expenses.ExpensesScreen
import com.example.smartbudget.ui.screens.settings.SettingsScreen
import com.example.smartbudget.ui.screens.stats.StatsScreen
import com.example.smartbudget.ui.theme.SmartBudgetTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        expenseRepository.initialize(applicationContext)
        enableEdgeToEdge()
        setContent {
            SmartBudgetTheme {
                SmartBudgetApp()
            }
        }
    }
}

private enum class SmartBudgetTab(val label: String, val emoji: String) {
    Expenses("Dépenses", "🧾"),
    Stats("Stats", "📊"),
    AddExpense("Ajouter", "➕"),
    Settings("Paramètres", "⚙️")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartBudgetApp() {
    var currentTab by remember { mutableStateOf(SmartBudgetTab.Expenses) }
    var showAddSheet by remember { mutableStateOf(false) }
    var preselectedCategoryId by remember { mutableStateOf<Long?>(null) }
    var selectedExpense by remember { mutableStateOf<Expense?>(null) }
    var refreshKey by remember { mutableIntStateOf(0) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                SmartBudgetTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = currentTab == tab,
                        onClick = {
                            if (tab == SmartBudgetTab.AddExpense) {
                                preselectedCategoryId = null
                                showAddSheet = true
                            } else {
                                currentTab = tab
                            }
                        },
                        icon = { Text(text = tab.emoji) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        when (currentTab) {
            SmartBudgetTab.Expenses -> ExpensesScreen(
                modifier = Modifier.padding(innerPadding),
                refreshKey = refreshKey,
                onAddExpense = {
                    selectedExpense = null
                    preselectedCategoryId = null
                    showAddSheet = true
                },
                onAddExpenseForCategory = { categoryId ->
                    selectedExpense = null
                    preselectedCategoryId = categoryId
                    showAddSheet = true
                },
                onEditExpense = { expense ->
                    selectedExpense = expense
                    showAddSheet = true
                },
                onDeleteExpense = { expense ->
                    expenseRepository.deleteExpense(expense.id)
                    refreshKey += 1
                }
            )

            SmartBudgetTab.Stats -> StatsScreen(
                modifier = Modifier.padding(innerPadding),
                refreshKey = refreshKey
            )

            SmartBudgetTab.Settings -> SettingsScreen(
                modifier = Modifier.padding(innerPadding),
                onCategoriesChanged = { refreshKey += 1 }
            )

            SmartBudgetTab.AddExpense -> ExpensesScreen(
                modifier = Modifier.padding(innerPadding),
                refreshKey = refreshKey,
                onAddExpense = {
                    selectedExpense = null
                    preselectedCategoryId = null
                    showAddSheet = true
                },
                onAddExpenseForCategory = { categoryId ->
                    selectedExpense = null
                    preselectedCategoryId = categoryId
                    showAddSheet = true
                },
                onEditExpense = { expense ->
                    selectedExpense = expense
                    showAddSheet = true
                },
                onDeleteExpense = { expense ->
                    expenseRepository.deleteExpense(expense.id)
                    refreshKey += 1
                }
            )
        }
    }

    if (showAddSheet) {
        ModalBottomSheet(onDismissRequest = { showAddSheet = false; selectedExpense = null }) {
            AddEditExpenseSheet(
                expense = selectedExpense,
                initialCategoryId = if (selectedExpense == null) preselectedCategoryId else null,
                onDismiss = { showAddSheet = false; selectedExpense = null },
                onSave = { expense: Expense ->
                    if (expense.id != 0L) {
                        expenseRepository.updateExpense(expense)
                    } else {
                        expenseRepository.addExpense(expense)
                    }
                    refreshKey += 1
                    showAddSheet = false
                    selectedExpense = null
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SmartBudgetAppPreview() {
    SmartBudgetTheme {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("SmartBudget", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Preview", fontSize = 12.sp)
            }
            HorizontalDivider()
            SmartBudgetApp()
        }
    }
}
