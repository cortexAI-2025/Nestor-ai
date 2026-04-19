package com.nestor.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.nestor.app.data.local.dao.DocumentDao
import com.nestor.app.data.local.dao.ExpenseDao
import com.nestor.app.data.local.entity.DocumentEntity
import com.nestor.app.data.local.entity.ExpenseEntity

@Database(
    entities = [ExpenseEntity::class, DocumentEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class NestorDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun documentDao(): DocumentDao
}
