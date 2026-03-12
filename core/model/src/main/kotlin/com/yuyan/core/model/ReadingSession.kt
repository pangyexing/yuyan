package com.yuyan.core.model

data class ReadingSession(
    val id: Long = 0,
    val bookId: Long,
    val startTime: Long = System.currentTimeMillis(),
    val endTime: Long? = null,
    val status: SessionStatus = SessionStatus.ACTIVE,
    val currentPage: Int? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

enum class SessionStatus {
    ACTIVE, PAUSED, COMPLETED
}
