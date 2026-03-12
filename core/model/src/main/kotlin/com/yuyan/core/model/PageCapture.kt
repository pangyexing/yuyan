package com.yuyan.core.model

data class PageCapture(
    val id: Long = 0,
    val sessionId: Long,
    val pageNumber: Int? = null,
    val imageUri: String,
    val ocrText: String? = null,
    val capturedAt: Long = System.currentTimeMillis(),
    val ocrConfidence: Float? = null,
)
