package com.nestor.app.presentation.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nestor.app.domain.model.Expense
import com.nestor.app.domain.model.ExpenseCategory
import com.nestor.app.domain.repository.ExpenseRepository
import com.nestor.app.domain.usecase.AddExpenseUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

data class AddExpenseForm(
    val amount: String = "",
    val description: String = "",
    val category: ExpenseCategory = ExpenseCategory.OTHER,
    val date: LocalDate = LocalDate.now(),
    val visible: Boolean = false,
)

data class BudgetUiState(
    val expenses: List<Expense> = emptyList(),
    val monthlyTotal: Double = 0.0,
    val currentMonth: YearMonth = YearMonth.now(),
    val addForm: AddExpenseForm = AddExpenseForm(),
    val error: String? = null,
)

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val addExpenseUseCase: AddExpenseUseCase,
) : ViewModel() {

    private val _currentMonth = MutableStateFlow(YearMonth.now())
    private val _addForm = MutableStateFlow(AddExpenseForm())
    private val _error = MutableStateFlow<String?>(null)

    val uiState: StateFlow<BudgetUiState> = combine(
        _currentMonth,
        _addForm,
        _error,
    ) { month, form, error ->
        Triple(month, form, error)
    }.combine(
        expenseRepository.getAllExpenses(),
    ) { (month, form, error), allExpenses ->
        val filtered = allExpenses.filter {
            it.date.year == month.year && it.date.monthValue == month.monthValue
        }
        BudgetUiState(
            expenses = filtered,
            monthlyTotal = filtered.sumOf { it.amount },
            currentMonth = month,
            addForm = form,
            error = error,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BudgetUiState())

    fun showAddExpense() = _addForm.update { it.copy(visible = true) }
    fun hideAddExpense() = _addForm.update { AddExpenseForm() }
    fun onAmountChanged(v: String) = _addForm.update { it.copy(amount = v) }
    fun onDescriptionChanged(v: String) = _addForm.update { it.copy(description = v) }
    fun onCategoryChanged(c: ExpenseCategory) = _addForm.update { it.copy(category = c) }

    fun addExpense() {
        val form = _addForm.value
        val amount = form.amount.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            _error.update { "Please enter a valid amount" }
            return
        }
        viewModelScope.launch {
            addExpenseUseCase(
                Expense(
                    amount = amount,
                    category = form.category,
                    description = form.description.ifBlank { form.category.label },
                    date = form.date,
                )
            )
            _addForm.update { AddExpenseForm() }
        }
    }

    fun deleteExpense(id: Long) = viewModelScope.launch { expenseRepository.deleteExpense(id) }
    fun dismissError() = _error.update { null }
}
