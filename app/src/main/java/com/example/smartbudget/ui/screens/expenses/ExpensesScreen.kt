package com.example.smartbudget.ui.screens.expenses

import android.app.DatePickerDialog
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartbudget.data.model.CategoryPresets
import com.example.smartbudget.data.model.Expense
import com.example.smartbudget.data.model.PaymentMethod
import com.example.smartbudget.data.model.getLabel
import com.example.smartbudget.data.repository.expenseRepository
import com.example.smartbudget.ui.theme.SmartBudgetPrimary
import com.example.smartbudget.ui.theme.SmartBudgetSurface
import java.util.Calendar
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpensesScreen(
    modifier: Modifier = Modifier,
    refreshKey: Int = 0,
    onAddExpense: () -> Unit = {},
    onAddExpenseForCategory: (Long) -> Unit = {},
    onEditExpense: (Expense) -> Unit = {},
    onDeleteExpense: (Expense) -> Unit = {}
) {
    val now = remember { Calendar.getInstance() }
    var currentYear by remember { mutableStateOf(now.get(Calendar.YEAR)) }
    var currentMonth by remember { mutableStateOf(now.get(Calendar.MONTH) + 1) }
    var selectedCategory by remember { mutableStateOf<Long?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var expenseToDelete by remember { mutableStateOf<Expense?>(null) }
    
    val expenses by remember(currentYear, currentMonth, selectedCategory, refreshKey) {
        derivedStateOf {
            val monthExpenses = expenseRepository.getExpensesByMonth(currentYear, currentMonth)
            if (selectedCategory != null) {
                monthExpenses.filter { it.categoryId == selectedCategory }
            } else {
                monthExpenses
            }
        }
    }
    
    val totalAmount by remember(expenses) {
        derivedStateOf { expenses.sumOf { it.amount } }
    }
    
    val categories = expenseRepository.getActiveCategories()
    
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddExpense,
                containerColor = SmartBudgetPrimary,
                contentColor = Color.White
            ) {
                Text("+", fontSize = 24.sp)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(modifier)
                .padding(paddingValues)
                .background(Color(0xFFF5F5F5))
        ) {
            // En-tête avec navigation mois
            MonthHeader(
                currentYear = currentYear,
                currentMonth = currentMonth,
                onPreviousMonth = {
                    val previous = shiftMonth(currentYear, currentMonth, -1)
                    currentYear = previous.first
                    currentMonth = previous.second
                },
                onNextMonth = {
                    val next = shiftMonth(currentYear, currentMonth, 1)
                    currentYear = next.first
                    currentMonth = next.second
                }
            )
            
            // Carte du total
            TotalCard(totalAmount = totalAmount)
            
            // Filtres par catégorie
            CategoryFilters(
                categories = categories,
                selectedCategory = selectedCategory,
                onCategorySelected = { selectedCategory = it },
                onAddForCategory = { categoryId -> onAddExpenseForCategory(categoryId) }
            )
            
            // Liste des dépenses
            if (expenses.isEmpty()) {
                EmptyState()
            } else {
                ExpensesList(
                    expenses = expenses,
                    onEditExpense = onEditExpense,
                    onDeleteExpense = { expense ->
                        expenseToDelete = expense
                        showDeleteDialog = true
                    }
                )
            }
        }
    }
    
    // Dialog de confirmation de suppression
    if (showDeleteDialog && expenseToDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Supprimer la dépense") },
            text = { Text("Êtes-vous sûr de vouloir supprimer cette dépense ?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        expenseToDelete?.let { onDeleteExpense(it) }
                        showDeleteDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color.Red
                    )
                ) {
                    Text("Supprimer")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}

@Composable
private fun MonthHeader(
    currentYear: Int,
    currentMonth: Int,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onPreviousMonth) { Text("◀") }
        
        Text(
            text = "${getMonthName(currentMonth)} $currentYear",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        
        TextButton(onClick = onNextMonth) { Text("▶") }
    }
}

@Composable
private fun TotalCard(totalAmount: Double) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = SmartBudgetSurface
        ),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Total du mois",
                fontSize = 14.sp,
                color = Color.Gray
            )
            Text(
                text = expenseRepository.formatAmount(totalAmount),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = SmartBudgetPrimary
            )
        }
    }
}

@Composable
private fun CategoryFilters(
    categories: List<com.example.smartbudget.data.model.Category>,
    selectedCategory: Long?,
    onCategorySelected: (Long?) -> Unit,
    onAddForCategory: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.padding(vertical = 8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { onCategorySelected(null) },
                    label = { Text("Toutes") },
                    modifier = Modifier.height(36.dp)
                )
                
                categories.forEach { category ->
                    FilterChip(
                        selected = selectedCategory == category.id,
                        onClick = { onCategorySelected(category.id) },
                        label = { Text("${category.icon} ${category.name}") },
                        modifier = Modifier.height(36.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = category.color.copy(alpha = 0.2f)
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpensesList(
    expenses: List<Expense>,
    onEditExpense: (Expense) -> Unit,
    onDeleteExpense: (Expense) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(expenses, key = { it.id }) { expense ->
            ExpenseItem(
                expense = expense,
                onEdit = { onEditExpense(expense) },
                onDelete = { onDeleteExpense(expense) }
            )
        }
    }
}

@Composable
private fun ExpenseItem(
    expense: Expense,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showActions by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { showActions = !showActions },
        colors = CardDefaults.cardColors(
            containerColor = SmartBudgetSurface
        ),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Icône de catégorie
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                (expenseRepository.getCategoryById(expense.categoryId)?.color ?: Color(0xFF9E9E9E))
                                    .copy(alpha = 0.2f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = expenseRepository.getCategoryById(expense.categoryId)?.icon ?: "💼",
                            fontSize = 20.sp
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Column {
                        Text(
                            text = expenseRepository.getCategoryById(expense.categoryId)?.name ?: "Autre",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (expense.note.isNotEmpty()) {
                            Text(
                                text = expense.note,
                                fontSize = 12.sp,
                                color = Color.Gray,
                                maxLines = 1
                            )
                        }
                    }
                }
                
                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = expenseRepository.formatAmount(expense.amount),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = SmartBudgetPrimary
                    )
                    Text(
                        text = expenseDateLabel(expense.date),
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
            
            // Actions (modifier/supprimer)
            if (showActions) {
                Divider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = {
                        onEdit()
                        showActions = false
                    }) {
                        Text("✏️ Modifier")
                    }
                    
                    TextButton(
                        onClick = {
                            onDelete()
                            showActions = false
                        },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = Color.Red
                        )
                    ) {
                        Text("🗑 Supprimer")
                    }
                }
            }
        }
    }
}

private fun expenseDateLabel(date: Date): String {
    val calendar = Calendar.getInstance().apply { time = date }
    return "${calendar.get(Calendar.DAY_OF_MONTH)} ${getMonthName(calendar.get(Calendar.MONTH) + 1)}"
}

@Composable
private fun EmptyState() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "📭",
                fontSize = 64.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Aucune dépense ce mois-ci",
                fontSize = 18.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Appuyez sur + pour ajouter une dépense",
                fontSize = 14.sp,
                color = Color.Gray
            )
        }
    }
}

private fun getMonthName(month: Int): String {
    return when (month) {
        1 -> "Janvier"
        2 -> "Février"
        3 -> "Mars"
        4 -> "Avril"
        5 -> "Mai"
        6 -> "Juin"
        7 -> "Juillet"
        8 -> "Août"
        9 -> "Septembre"
        10 -> "Octobre"
        11 -> "Novembre"
        12 -> "Décembre"
        else -> ""
    }
}

private fun shiftMonth(year: Int, month: Int, delta: Int): Pair<Int, Int> {
    var newYear = year
    var newMonth = month + delta

    while (newMonth < 1) {
        newMonth += 12
        newYear -= 1
    }
    while (newMonth > 12) {
        newMonth -= 12
        newYear += 1
    }

    return newYear to newMonth
}

@androidx.compose.ui.tooling.preview.Preview
@Composable
private fun ExpensesScreenPreview() {
    ExpensesScreen()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditExpenseSheet(
    expense: Expense?,
    initialCategoryId: Long? = null,
    onDismiss: () -> Unit,
    onSave: (Expense) -> Unit
) {
    val activeCategories = expenseRepository.getActiveCategories()
    val defaultCategoryId = activeCategories.firstOrNull()?.id ?: CategoryPresets.FOOD.id
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    var amount by remember { mutableStateOf(expense?.amount?.toString() ?: "") }
    var note by remember { mutableStateOf(expense?.note ?: "") }
    var selectedCategoryId by remember {
        mutableStateOf(expense?.categoryId ?: initialCategoryId ?: defaultCategoryId)
    }
    var selectedPaymentMethod by remember { mutableStateOf(expense?.paymentMethod ?: PaymentMethod.CASH) }
    var selectedDate by remember { mutableStateOf(expense?.date ?: Date()) }

    var amountError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                })
            },
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (expense == null) "Ajouter une dépense" else "Modifier la dépense",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onDismiss) { Text("Fermer") }
        }

        OutlinedTextField(
            value = amount,
            onValueChange = {
                amount = it
                amountError = null
            },
            label = { Text("Montant *") },
            suffix = { Text("MAD") },
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Decimal),
            isError = amountError != null,
            modifier = Modifier.fillMaxWidth()
        )
        if (amountError != null) {
            Text(text = amountError ?: "", color = Color.Red, fontSize = 12.sp)
        }

        Text("Catégorie *", fontWeight = FontWeight.SemiBold)
        LazyColumn(
            modifier = Modifier.heightIn(max = 150.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(activeCategories, key = { it.id }) { category ->
                FilterChip(
                    selected = selectedCategoryId == category.id,
                    onClick = { selectedCategoryId = category.id },
                    label = { Text("${category.icon} ${category.name}") }
                )
            }
        }

        Text("Méthode de paiement", fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PaymentMethod.entries.forEach { method ->
                FilterChip(
                    selected = selectedPaymentMethod == method,
                    onClick = { selectedPaymentMethod = method },
                    label = { Text(method.getLabel()) }
                )
            }
        }

        Text("Date", fontWeight = FontWeight.SemiBold)
        OutlinedButton(
            onClick = {
                val calendar = Calendar.getInstance().apply { time = selectedDate }
                DatePickerDialog(
                    context,
                    { _, year, month, dayOfMonth ->
                        val picked = Calendar.getInstance().apply {
                            set(year, month, dayOfMonth, 0, 0, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        selectedDate = picked.time
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                ).show()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(expenseDateLabel(selectedDate))
        }

        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("Note (optionnel)") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )

        Button(
            onClick = {
                val parsedAmount = amount.replace(',', '.').toDoubleOrNull()
                if (parsedAmount == null || parsedAmount <= 0.0) {
                    amountError = "Le montant doit être supérieur à 0"
                    return@Button
                }

                val now = Date()
                val newExpense = Expense(
                    id = expense?.id ?: 0L,
                    amount = parsedAmount,
                    currency = "MAD",
                    date = selectedDate,
                    categoryId = selectedCategoryId,
                    note = note,
                    paymentMethod = selectedPaymentMethod,
                    createdAt = expense?.createdAt ?: now,
                    updatedAt = now
                )
                onSave(newExpense)
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = SmartBudgetPrimary)
        ) {
            Text(if (expense == null) "Ajouter" else "Enregistrer")
        }
    }
}
