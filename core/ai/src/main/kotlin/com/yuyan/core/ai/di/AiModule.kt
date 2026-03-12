package com.yuyan.core.ai.di

import com.yuyan.core.ai.LlmProvider
import com.yuyan.core.ai.LlmProviderFactory
import com.yuyan.core.ai.provider.OpenAiProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AiModule {

    @Provides
    @Singleton
    fun provideLlmProviderFactory(
        openAiProvider: OpenAiProvider,
    ): LlmProviderFactory = object : LlmProviderFactory {
        override fun getProvider(providerId: String): LlmProvider = openAiProvider
        override fun getAvailableProviders(): List<LlmProvider> = listOf(openAiProvider)
        override fun getDefaultProvider(): LlmProvider = openAiProvider
    }
}
