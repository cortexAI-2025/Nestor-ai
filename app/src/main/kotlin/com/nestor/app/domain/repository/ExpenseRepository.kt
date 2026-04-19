package com.nestor.app.domain.repository

import com.nestor.app.domain.model.Expense
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface ExpenseRepository {
    fun getAllExpenses(): Flow<List<Expense>>
    fun getExpensesForMonth(year: Int, month: Int): Flow<List<Expense>>
    suspend fun addExpense(expense: Expense)
    suspend fun deleteExpense(id: Long)
    fun getMonthlyTotal(year: Int, month: Int): Flow<Double>
}
