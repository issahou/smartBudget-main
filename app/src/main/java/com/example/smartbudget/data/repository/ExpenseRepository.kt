package com.example.smartbudget.data.repository

import android.content.Context
import com.example.smartbudget.data.model.Category
import com.example.smartbudget.data.model.Expense
import com.example.smartbudget.data.model.PaymentMethod
import com.example.smartbudget.data.model.CategoryPresets
import java.util.Calendar
import java.util.Date

/**
 * Repository pour la gestion des dépenses (simulation en mémoire)
 * Sera remplacé par une implémentation Room dans une version future
 */
class ExpenseRepository {
    
    private val expenses = mutableListOf<Expense>()
    private val categories = CategoryPresets.ALL.toMutableList()
    private var nextExpenseId = 1L
    private var dbHelper: SmartBudgetDbHelper? = null
    
    // Devise sélectionnée par l'utilisateur
    var selectedCurrency: String = "MAD"
        private set
    
    // Taux de conversion (1 MAD = X devise)
    private val exchangeRates = mapOf(
        "MAD" to 1.0,
        "EUR" to 0.092,  // 1 MAD ≈ 0.092 EUR
        "USD" to 0.10    // 1 MAD ≈ 0.10 USD
    )
    
    init {
        // Données de test pour la démonstration
        generateTestData()
    }

    /**
     * Initialise le repository avec SQLite.
     */
    fun initialize(context: Context) {
        dbHelper = SmartBudgetDbHelper(context.applicationContext)
        syncFromDatabase()
        bootstrapExpensesIfNeeded()
    }

    private fun bootstrapExpensesIfNeeded() {
        val helper = dbHelper ?: return
        if (expenses.isNotEmpty()) return

        // Si la DB est vide (premier lancement), on insère les données de démonstration
        // déjà générées en mémoire dans init{}.
        generateTestData()
        expenses.forEach { helper.insertExpense(it) }
        syncFromDatabase()
    }

    private fun syncFromDatabase() {
        val helper = dbHelper ?: return
        val dbCategories = helper.loadAllCategories()
        val dbExpenses = helper.loadAllExpenses()

        categories.clear()
        categories.addAll(dbCategories)

        expenses.clear()
        expenses.addAll(dbExpenses)

        nextExpenseId = (expenses.maxOfOrNull { it.id } ?: 0L) + 1L
    }
    
    /**
     * Génère des données de test pour la démonstration
     */
    private fun generateTestData() {
        val categories = categories
        
        // Dépenses pour mars 2026
        expenses.addAll(listOf(
            Expense(1, 450.0, "MAD", createDate(2026, 2, 1), categories[0].id, "Courses de la semaine", PaymentMethod.CARD),
            Expense(2, 120.0, "MAD", createDate(2026, 2, 2), categories[1].id, "Abonnement tram", PaymentMethod.TRANSFER),
            Expense(3, 80.0, "MAD", createDate(2026, 2, 3), categories[3].id, "Cinéma", PaymentMethod.CASH),
            Expense(4, 35.5, "MAD", createDate(2026, 2, 4), categories[0].id, "Pain et pâtisseries", PaymentMethod.CASH),
            Expense(5, 200.0, "MAD", createDate(2026, 2, 5), categories[2].id, "Électricité", PaymentMethod.TRANSFER),
            Expense(6, 15.0, "MAD", createDate(2026, 2, 6), categories[4].id, "Photocopies", PaymentMethod.CASH),
            Expense(7, 50.0, "MAD", createDate(2026, 2, 7), categories[5].id, "Pharmacie", PaymentMethod.CARD),
            Expense(8, 120.0, "MAD", createDate(2026, 2, 8), categories[0].id, "Courses", PaymentMethod.CARD),
            Expense(9, 30.0, "MAD", createDate(2026, 2, 9), categories[1].id, "Taxi", PaymentMethod.CASH),
            Expense(10, 60.0, "MAD", createDate(2026, 2, 10), categories[3].id, "Restaurant", PaymentMethod.CARD),
            Expense(11, 25.0, "MAD", createDate(2026, 2, 11), categories[0].id, "Fruits", PaymentMethod.CASH),
            Expense(12, 100.0, "MAD", createDate(2026, 2, 12), categories[6].id, "Divers", PaymentMethod.CASH),
            Expense(13, 45.0, "MAD", createDate(2026, 2, 13), categories[1].id, "Essence", PaymentMethod.CARD),
            Expense(14, 80.0, "MAD", createDate(2026, 2, 14), categories[3].id, "Concert", PaymentMethod.CARD),
            Expense(15, 200.0, "MAD", createDate(2026, 2, 15), categories[2].id, "Eau", PaymentMethod.TRANSFER)
        ))
        
        // Dépenses pour avril 2026
        expenses.addAll(listOf(
            Expense(16, 380.0, "MAD", createDate(2026, 3, 1), categories[0].id, "Courses du mois", PaymentMethod.CARD),
            Expense(17, 120.0, "MAD", createDate(2026, 3, 2), categories[1].id, "Abonnement tram", PaymentMethod.TRANSFER),
            Expense(18, 45.0, "MAD", createDate(2026, 3, 3), categories[3].id, "Théâtre", PaymentMethod.CARD),
            Expense(19, 28.5, "MAD", createDate(2026, 3, 4), categories[0].id, "Boulangerie", PaymentMethod.CASH),
            Expense(20, 180.0, "MAD", createDate(2026, 3, 5), categories[2].id, "Internet", PaymentMethod.TRANSFER),
            Expense(21, 35.0, "MAD", createDate(2026, 3, 6), categories[4].id, "Livres", PaymentMethod.CARD),
            Expense(22, 75.0, "MAD", createDate(2026, 3, 7), categories[5].id, "Médecin", PaymentMethod.CARD),
            Expense(23, 95.0, "MAD", createDate(2026, 3, 8), categories[0].id, "Courses", PaymentMethod.CARD),
            Expense(24, 25.0, "MAD", createDate(2026, 3, 9), categories[1].id, "Bus", PaymentMethod.CASH),
            Expense(25, 55.0, "MAD", createDate(2026, 3, 10), categories[3].id, "Café", PaymentMethod.CASH),
            Expense(26, 18.0, "MAD", createDate(2026, 3, 11), categories[0].id, "Légumes", PaymentMethod.CASH),
            Expense(27, 150.0, "MAD", createDate(2026, 3, 12), categories[6].id, "Cadeau", PaymentMethod.CARD),
            Expense(28, 40.0, "MAD", createDate(2026, 3, 13), categories[1].id, "Parking", PaymentMethod.CARD),
            Expense(29, 90.0, "MAD", createDate(2026, 3, 14), categories[3].id, "Bowling", PaymentMethod.CARD),
            Expense(30, 220.0, "MAD", createDate(2026, 3, 15), categories[2].id, "Gaz", PaymentMethod.TRANSFER)
        ))
        
        nextExpenseId = 31L
    }
    
    /**
     * Crée une date à partir d'une année, mois et jour
     * Note: Le mois est 0-indexé (0 = Janvier)
     */
    private fun createDate(year: Int, month: Int, day: Int): Date {
        val calendar = Calendar.getInstance()
        calendar.set(year, month, day, 0, 0, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.time
    }
    
    /**
     * Récupère toutes les dépenses
     */
    fun getAllExpenses(): List<Expense> {
        return expenses.toList()
    }
    
    /**
     * Récupère les dépenses d'un mois spécifique
     */
    fun getExpensesByMonth(year: Int, month: Int): List<Expense> {
        return expenses.filter { expense ->
            val cal = Calendar.getInstance()
            cal.time = expense.date
            cal.get(Calendar.YEAR) == year &&
                (cal.get(Calendar.MONTH) + 1) == month &&
                (getCategoryById(expense.categoryId)?.isActive == true)
        }.sortedByDescending { it.date }
    }
    
    /**
     * Récupère une dépense par son ID
     */
    fun getExpenseById(id: Long): Expense? {
        return expenses.find { it.id == id }
    }
    
    /**
     * Ajoute une nouvelle dépense
     */
    fun addExpense(expense: Expense): Expense {
        val newExpense = expense.copy(id = nextExpenseId++)
        expenses.add(newExpense)
        dbHelper?.insertExpense(newExpense)
        return newExpense
    }
    
    /**
     * Met à jour une dépense existante
     */
    fun updateExpense(expense: Expense): Boolean {
        val index = expenses.indexOfFirst { it.id == expense.id }
        if (index != -1) {
            val updated = expense.copy(updatedAt = Date())
            expenses[index] = updated
            dbHelper?.updateExpense(updated)
            return true
        }
        return false
    }
    
    /**
     * Supprime une dépense
     */
    fun deleteExpense(id: Long): Boolean {
        val removed = expenses.removeIf { it.id == id }
        if (removed) {
            dbHelper?.deleteExpense(id)
        }
        return removed
    }
    
    /**
     * Récupère le total des dépenses d'un mois
     */
    fun getTotalByMonth(year: Int, month: Int): Double {
        return getExpensesByMonth(year, month).sumOf { it.amount }
    }
    
    /**
     * Récupère le total par catégorie pour un mois
     */
    fun getTotalByCategory(year: Int, month: Int): Map<Long, Double> {
        return getExpensesByMonth(year, month)
            .groupingBy { it.categoryId }
            .fold(0.0) { acc, expense -> acc + expense.amount }
    }
    
    /**
     * Récupère les catégories les plus dépensées pour un mois
     */
    fun getTopCategories(year: Int, month: Int, limit: Int = 5): List<Pair<Long, Double>> {
        return getTotalByCategory(year, month)
            .entries
            .sortedByDescending { it.value }
            .take(limit)
            .map { it.key to it.value }
    }
    
    /**
     * Récupère toutes les catégories actives
     */
    fun getActiveCategories(): List<Category> {
        return categories.filter { it.isActive }
    }

    /**
     * Récupère toutes les catégories (actives et inactives)
     */
    fun getAllCategories(): List<Category> {
        return categories.toList()
    }

    /**
     * Active/désactive une catégorie
     */
    fun setCategoryActive(categoryId: Long, isActive: Boolean): Boolean {
        val helper = dbHelper ?: return false
        val updated = helper.updateCategoryActive(categoryId, isActive) > 0
        if (updated) {
            syncFromDatabase()
        }
        return updated
    }
    
    /**
     * Définit la devise sélectionnée par l'utilisateur
     */
    fun setCurrency(currency: String) {
        if (currency in listOf("MAD", "EUR", "USD")) {
            selectedCurrency = currency
        }
    }
    
    /**
     * Convertit un montant en MAD vers la devise sélectionnée
     */
    fun convertToSelectedCurrency(amountInMad: Double): Double {
        val rate = exchangeRates[selectedCurrency] ?: 1.0
        return amountInMad * rate
    }
    
    /**
     * Formate un montant avec la devise sélectionnée
     */
    fun formatAmount(amountInMad: Double): String {
        val converted = convertToSelectedCurrency(selectedCurrency, amountInMad)
        return when (selectedCurrency) {
            "MAD" -> String.format("%.2f MAD", converted)
            "EUR" -> String.format("%.2f €", converted)
            "USD" -> String.format("%.2f $", converted)
            else -> String.format("%.2f", converted)
        }
    }
    
    private fun convertToSelectedCurrency(currency: String, amountInMad: Double): Double {
        val rate = exchangeRates[currency] ?: 1.0
        return amountInMad * rate
    }

    /**
     * Ajoute une nouvelle catégorie
     */
    fun addCategory(name: String, icon: String): Category {
        val helper = dbHelper
        val insertedId = helper?.insertCategory(name.trim(), icon.trim().ifBlank { "💼" })
        val category = Category(
            id = insertedId?.takeIf { it > 0 } ?: ((categories.maxOfOrNull { it.id } ?: 0L) + 1L),
            name = name.trim(),
            icon = icon.trim().ifBlank { "💼" },
            color = CategoryPresets.OTHER.color,
            isActive = true
        )
        if (insertedId != null && insertedId > 0) {
            syncFromDatabase()
        } else {
            categories.add(category)
        }
        return category
    }

    /**
     * Supprime une catégorie et les dépenses associées
     */
    fun deleteCategory(categoryId: Long): Boolean {
        val helper = dbHelper ?: return false
        val deleted = helper.deleteCategory(categoryId) > 0
        if (deleted) {
            syncFromDatabase()
        }
        return deleted
    }
    
    /**
     * Récupère une catégorie par son ID
     */
    fun getCategoryById(id: Long): Category? {
        return categories.find { it.id == id }
    }

    /**
     * Exporte toutes les dépenses au format CSV
     */
    fun exportToCsv(): String {
        return dbHelper?.exportExpensesToCsv() ?: ""
    }

    /**
     * Importe des dépenses depuis un CSV
     * Retourne le nombre d'entrées importées
     */
    fun importFromCsv(csvContent: String): Int {
        val imported = dbHelper?.importExpensesFromCsv(csvContent) ?: 0
        if (imported > 0) {
            syncFromDatabase()
        }
        return imported
    }

    // Budgets mensuels par catégorie
    private val monthlyBudgets = mutableMapOf<Long, MutableMap<String, Double>>() // categoryId -> "YYYY-MM" -> budget

    fun setMonthlyBudget(categoryId: Long, year: Int, month: Int, budget: Double) {
        val key = "$year-${month.toString().padStart(2, '0')}"
        val categoryBudgets = monthlyBudgets.getOrPut(categoryId) { mutableMapOf() }
        categoryBudgets[key] = budget
    }

    fun getMonthlyBudget(categoryId: Long, year: Int, month: Int): Double {
        val key = "$year-${month.toString().padStart(2, '0')}"
        return monthlyBudgets[categoryId]?.get(key) ?: 0.0
    }

    fun getAllMonthlyBudgets(): Map<Long, Map<String, Double>> {
        return monthlyBudgets.mapValues { it.value.toMap() }
    }
}

/**
 * Instance singleton du repository
 */
val expenseRepository = ExpenseRepository()
