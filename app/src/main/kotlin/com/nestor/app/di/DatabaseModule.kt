package com.nestor.app.di

import android.content.Context
import androidx.room.Room
import com.nestor.app.data.local.NestorDatabase
import com.nestor.app.data.local.dao.DocumentDao
import com.nestor.app.data.local.dao.ExpenseDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): NestorDatabase =
        Room.databaseBuilder(context, NestorDatabase::class.java, "nestor_db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideExpenseDao(db: NestorDatabase): ExpenseDao = db.expenseDao()

    @Provides
    fun provideDocumentDao(db: NestorDatabase): DocumentDao = db.documentDao()
}
