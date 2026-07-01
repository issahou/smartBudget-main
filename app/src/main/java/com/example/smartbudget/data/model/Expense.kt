package com.example.smartbudget.data.model

import java.util.Calendar
import java.util.Date

/**
 * Modèle de données pour une dépense
 */
data class Expense(
    val id: Long,
    val amount: Double,
    val currency: String = "MAD",
    val date: Date,
    val categoryId: Long,
    val note: String = "",
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
)

/**
 * Méthodes de paiement possibles
 */
enum class PaymentMethod {
    CASH,     // Espèces
    CARD,     // Carte
    TRANSFER  // Virement
}

/**
 * Extension pour obtenir le libellé de la méthode de paiement
 */
fun PaymentMethod.getLabel(): String {
    return when (this) {
        PaymentMethod.CASH -> "Espèces"
        PaymentMethod.CARD -> "Carte"
        PaymentMethod.TRANSFER -> "Virement"
    }
}

/**
 * Extension pour obtenir l'icône de la méthode de paiement
 */
fun PaymentMethod.getIcon(): String {
    return when (this) {
        PaymentMethod.CASH -> "💵"
        PaymentMethod.CARD -> "💳"
        PaymentMethod.TRANSFER -> "🏦"
    }
}

/**
 * Extension pour formater le montant avec la devise
 */
fun Expense.formatAmount(): String {
    return String.format("%.2f %s", amount, currency)
}

/**
 * Extension pour obtenir le nom du mois de la dépense
 */
fun Expense.getMonthName(): String {
    val calendar = Calendar.getInstance()
    calendar.time = date
    return when (calendar.get(Calendar.MONTH)) {
        0 -> "Janvier"
        1 -> "Février"
        2 -> "Mars"
        3 -> "Avril"
        4 -> "Mai"
        5 -> "Juin"
        6 -> "Juillet"
        7 -> "Août"
        8 -> "Septembre"
        9 -> "Octobre"
        10 -> "Novembre"
        11 -> "Décembre"
        else -> "Inconnu"
    }
}

/**
 * Extension pour obtenir l'année de la dépense
 */
fun Expense.getYear(): Int {
    val calendar = Calendar.getInstance()
    calendar.time = date
    return calendar.get(Calendar.YEAR)
}

/**
 * Extension pour obtenir le mois et l'année au format AAAA-MM
 */
fun Expense.getMonthYear(): String {
    val calendar = Calendar.getInstance()
    calendar.time = date
    return String.format("%d-%02d", calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1)
}
