package com.nestor.app.data.repository

import com.nestor.app.data.local.dao.ExpenseDao
import com.nestor.app.data.local.entity.toEntity
import com.nestor.app.domain.model.Expense
import com.nestor.app.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExpenseRepositoryImpl @Inject constructor(
    private val expenseDao: ExpenseDao,
) : ExpenseRepository {

    override fun getAllExpenses(): Flow<List<Expense>> =
        expenseDao.getAllExpenses().map { list -> list.map { it.toDomain() } }

    override fun getExpensesForMonth(year: Int, month: Int): Flow<List<Expense>> {
        val yearMonth = String.format("%04d-%02d", year, month)
        return expenseDao.getExpensesForMonth(yearMonth).map { list -> list.map { it.toDomain() } }
    }

    override fun getMonthlyTotal(year: Int, month: Int): Flow<Double> {
        val yearMonth = String.format("%04d-%02d", year, month)
        return expenseDao.getMonthlyTotal(yearMonth)
    }

    override suspend fun addExpense(expense: Expense) =
        expenseDao.insertExpense(expense.toEntity())

    override suspend fun deleteExpense(id: Long) =
        expenseDao.deleteExpense(id)
}
