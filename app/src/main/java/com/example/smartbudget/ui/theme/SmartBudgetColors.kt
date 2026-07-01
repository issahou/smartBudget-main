package com.example.smartbudget.ui.theme

import androidx.compose.ui.graphics.Color

// Couleurs principales de SmartBudget
val SmartBudgetPrimary = Color(0xFF4CAF50) // Vert - évoque l'argent et la croissance
val SmartBudgetSecondary = Color(0xFFFF9800) // Orange - pour les alertes et accents
val SmartBudgetBackground = Color(0xFFF5F5F5) // Gris très clair
val SmartBudgetSurface = Color(0xFFFFFFFF) // Blanc
val SmartBudgetTextPrimary = Color(0xFF212121) // Gris foncé
val SmartBudgetTextSecondary = Color(0xFF757575) // Gris moyen
val SmartBudgetDivider = Color(0xFFE0E0E0) // Gris clair pour les séparateurs

// Couleurs par catégorie
val CategoryColorFood = Color(0xFF4CAF50) // Vert - Alimentation
val CategoryColorTransport = Color(0xFF2196F3) // Bleu - Transport
val CategoryColorHousing = Color(0xFF9C27B0) // Violet - Logement
val CategoryColorEntertainment = Color(0xFFFF9800) // Orange - Loisirs
val CategoryColorEducation = Color(0xFF03A9F4) // Cyan - Études
val CategoryColorHealth = Color(0xFFF44336) // Rouge - Santé
val CategoryColorOther = Color(0xFF9E9E9E) // Gris - Autre

// Couleurs d'état
val SuccessGreen = Color(0xFF4CAF50)
val ErrorRed = Color(0xFFF44336)
val WarningOrange = Color(0xFFFF9800)
val InfoBlue = Color(0xFF2196F3)

// Couleurs pour les graphiques
val ChartColors = listOf(
    CategoryColorFood,
    CategoryColorTransport,
    CategoryColorHousing,
    CategoryColorEntertainment,
    CategoryColorEducation,
    CategoryColorHealth,
    CategoryColorOther
)