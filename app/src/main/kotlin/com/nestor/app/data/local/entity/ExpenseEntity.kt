package com.nestor.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.nestor.app.domain.model.Expense
import com.nestor.app.domain.model.ExpenseCategory
import java.time.LocalDate

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val category: String,
    val description: String,
    val date: String,
) {
    fun toDomain() = Expense(
        id = id,
        amount = amount,
        category = ExpenseCategory.valueOf(category),
        description = description,
        date = LocalDate.parse(date),
    )
}

fun Expense.toEntity() = ExpenseEntity(
    id = id,
    amount = amount,
    category = category.name,
    description = description,
    date = date.toString(),
)
