package com.nestor.app.di

import com.nestor.app.data.remote.api.AiService
import com.nestor.app.data.remote.api.MockAiService
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AiModule {

    @Binds
    @Singleton
    abstract fun bindAiService(impl: MockAiService): AiService
}
