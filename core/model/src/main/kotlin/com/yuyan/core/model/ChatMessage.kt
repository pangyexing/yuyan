package com.yuyan.core.model

data class ChatMessage(
    val id: Long = 0,
    val sessionId: Long,
    val role: MessageRole,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val referencedPageIds: List<Long> = emptyList(),
)

enum class MessageRole {
    USER, ASSISTANT, SYSTEM
}
