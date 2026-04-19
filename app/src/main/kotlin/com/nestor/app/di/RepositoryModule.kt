package com.nestor.app.di

import com.nestor.app.data.repository.ChatRepositoryImpl
import com.nestor.app.data.repository.DocumentRepositoryImpl
import com.nestor.app.data.repository.ExpenseRepositoryImpl
import com.nestor.app.domain.repository.ChatRepository
import com.nestor.app.domain.repository.DocumentRepository
import com.nestor.app.domain.repository.ExpenseRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindChatRepository(impl: ChatRepositoryImpl): ChatRepository

    @Binds
    @Singleton
    abstract fun bindExpenseRepository(impl: ExpenseRepositoryImpl): ExpenseRepository

    @Binds
    @Singleton
    abstract fun bindDocumentRepository(impl: DocumentRepositoryImpl): DocumentRepository
}
