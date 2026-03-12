package com.yuyan.core.data.mapper

import com.yuyan.core.database.entity.PageCaptureEntity
import com.yuyan.core.model.PageCapture

fun PageCaptureEntity.toDomain(): PageCapture = PageCapture(
    id = id,
    sessionId = sessionId,
    pageNumber = pageNumber,
    imageUri = imageUri,
    ocrText = ocrText,
    capturedAt = capturedAt,
    ocrConfidence = ocrConfidence,
)

fun PageCapture.toEntity(): PageCaptureEntity = PageCaptureEntity(
    id = id,
    sessionId = sessionId,
    pageNumber = pageNumber,
    imageUri = imageUri,
    ocrText = ocrText,
    capturedAt = capturedAt,
    ocrConfidence = ocrConfidence,
)
