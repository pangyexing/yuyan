package com.yuyan.core.model

data class DailySummary(
    val id: Long = 0,
    val sessionId: Long,
    val date: String,
    val content: String,
    val pagesRead: Int = 0,
    val questionsCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
)
