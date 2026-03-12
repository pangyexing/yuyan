package com.yuyan.core.ai

import kotlinx.coroutines.flow.Flow

interface LlmProvider {
    val providerId: String
    val displayName: String

    suspend fun sendMessage(
        messages: List<LlmMessage>,
        config: LlmConfig = LlmConfig.Default,
    ): Result<LlmResponse>

    fun streamMessage(
        messages: List<LlmMessage>,
        config: LlmConfig = LlmConfig.Default,
    ): Flow<LlmStreamEvent>

    suspend fun isAvailable(): Boolean
}

data class LlmMessage(
    val role: LlmRole,
    val content: String,
)

enum class LlmRole { SYSTEM, USER, ASSISTANT }

data class LlmConfig(
    val model: String = "",
    val temperature: Float = 0.7f,
    val maxTokens: Int = 2048,
    val systemPrompt: String? = null,
) {
    companion object {
        val Default = LlmConfig()
    }
}

data class LlmResponse(
    val content: String,
    val tokensUsed: Int? = null,
    val model: String? = null,
)

sealed class LlmStreamEvent {
    data class Delta(val text: String) : LlmStreamEvent()
    data class Error(val throwable: Throwable) : LlmStreamEvent()
    data object Complete : LlmStreamEvent()
}
