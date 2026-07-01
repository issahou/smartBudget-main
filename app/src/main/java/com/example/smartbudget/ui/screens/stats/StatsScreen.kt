package com.example.smartbudget.ui.screens.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartbudget.data.repository.expenseRepository
import com.example.smartbudget.ui.theme.SmartBudgetPrimary
import com.example.smartbudget.ui.theme.SmartBudgetSurface
import java.util.Calendar

@Composable
fun StatsScreen(
    modifier: Modifier = Modifier,
    refreshKey: Int = 0
) {
    val now = remember { Calendar.getInstance() }
    var currentYear by remember { mutableStateOf(now.get(Calendar.YEAR)) }
    var currentMonth by remember { mutableStateOf(now.get(Calendar.MONTH) + 1) }
    val totalsByCategory by remember(currentYear, currentMonth, refreshKey) {
        derivedStateOf {
            expenseRepository.getTotalByCategory(currentYear, currentMonth)
        }
    }
    val total by remember(totalsByCategory) { derivedStateOf { totalsByCategory.values.sum() } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(16.dp)
    ) {
        StatsMonthHeader(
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

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SmartBudgetSurface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Total : ${expenseRepository.formatAmount(total)}", fontWeight = FontWeight.Bold, fontSize = 22.sp)
                Text("Répartition par catégorie", color = Color.Gray)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (totalsByCategory.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Aucune donnée pour ce mois", color = Color.Gray)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                totalsByCategory.entries.sortedByDescending { it.value }.forEach { (categoryId, amount) ->
                    val ratio = if (total == 0.0) 0f else (amount / total).toFloat()
                    Card(colors = CardDefaults.cardColors(containerColor = SmartBudgetSurface)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                val category = expenseRepository.getCategoryById(categoryId)
                                Text("${category?.icon ?: "💼"} ${category?.name ?: "Autre"}", fontWeight = FontWeight.SemiBold)
                                Text("${(ratio * 100).toInt()}%", color = SmartBudgetPrimary)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp),
                                color = SmartBudgetPrimary,
                                trackColor = Color(0xFFE5E5E5)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(expenseRepository.formatAmount(amount), color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatsMonthHeader(
    currentYear: Int,
    currentMonth: Int,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onPreviousMonth) {
            Text("◀")
        }

        Text(
            text = "${monthName(currentMonth)} $currentYear",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        TextButton(onClick = onNextMonth) {
            Text("▶")
        }
    }
}

private fun monthName(month: Int): String = when (month) {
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

