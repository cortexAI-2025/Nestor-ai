package com.nestor.app.domain.model

import java.time.LocalDate

data class Expense(
    val id: Long = 0,
    val amount: Double,
    val category: ExpenseCategory,
    val description: String,
    val date: LocalDate = LocalDate.now(),
)

enum class ExpenseCategory(val label: String, val emoji: String) {
    HOUSING("Housing", "🏠"),
    FOOD("Food", "🍽️"),
    TRANSPORT("Transport", "🚗"),
    HEALTH("Health", "💊"),
    ENTERTAINMENT("Entertainment", "🎭"),
    SHOPPING("Shopping", "🛍️"),
    UTILITIES("Utilities", "⚡"),
    OTHER("Other", "📦"),
}
