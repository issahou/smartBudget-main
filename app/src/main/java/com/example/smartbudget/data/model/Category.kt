package com.example.smartbudget.data.model

import androidx.compose.ui.graphics.Color
import com.example.smartbudget.ui.theme.*

/**
 * Modèle de données pour une catégorie de dépense
 */
data class Category(
    val id: Long,
    val name: String,
    val icon: String,
    val color: Color,
    val isActive: Boolean = true
)

/**
 * Catégories prédéfinies pour SmartBudget
 */
object CategoryPresets {
    val FOOD = Category(1, "Alimentation", "🛒", CategoryColorFood)
    val TRANSPORT = Category(2, "Transport", "🚇", CategoryColorTransport)
    val HOUSING = Category(3, "Logement", "🏠", CategoryColorHousing)
    val ENTERTAINMENT = Category(4, "Loisirs", "🎬", CategoryColorEntertainment)
    val EDUCATION = Category(5, "Études", "📚", CategoryColorEducation)
    val HEALTH = Category(6, "Santé", "🏥", CategoryColorHealth)
    val OTHER = Category(7, "Autre", "💼", CategoryColorOther)

    val ALL = listOf(FOOD, TRANSPORT, HOUSING, ENTERTAINMENT, EDUCATION, HEALTH, OTHER)
}

/**
 * Obtient la couleur associée à une catégorie
 */
fun getCategoryColor(categoryId: Long): Color {
    return CategoryPresets.ALL.find { it.id == categoryId }?.color ?: CategoryColorOther
}

/**
 * Obtient l'icône associée à une catégorie
 */
fun getCategoryIcon(categoryId: Long): String {
    return CategoryPresets.ALL.find { it.id == categoryId }?.icon ?: "💼"
}

/**
 * Obtient le nom associé à une catégorie
 */
fun getCategoryName(categoryId: Long): String {
    return CategoryPresets.ALL.find { it.id == categoryId }?.name ?: "Autre"
}