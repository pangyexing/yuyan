package com.yuyan.core.ai

interface LlmProviderFactory {
    fun getProvider(providerId: String): LlmProvider
    fun getAvailableProviders(): List<LlmProvider>
    fun getDefaultProvider(): LlmProvider
}
