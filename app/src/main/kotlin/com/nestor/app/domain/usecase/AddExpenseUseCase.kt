package com.nestor.app.domain.usecase

import com.nestor.app.domain.model.Expense
import com.nestor.app.domain.repository.ExpenseRepository
import javax.inject.Inject

class AddExpenseUseCase @Inject constructor(
    private val expenseRepository: ExpenseRepository,
) {
    suspend operator fun invoke(expense: Expense) = expenseRepository.addExpense(expense)
}
