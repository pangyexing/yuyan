package com.yuyan.core.data.mapper

import com.yuyan.core.database.entity.ReadingSessionEntity
import com.yuyan.core.model.ReadingSession
import com.yuyan.core.model.SessionStatus

fun ReadingSessionEntity.toDomain(): ReadingSession = ReadingSession(
    id = id,
    bookId = bookId,
    startTime = startTime,
    endTime = endTime,
    status = SessionStatus.valueOf(status),
    currentPage = currentPage,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun ReadingSession.toEntity(): ReadingSessionEntity = ReadingSessionEntity(
    id = id,
    bookId = bookId,
    startTime = startTime,
    endTime = endTime,
    status = status.name,
    currentPage = currentPage,
    createdAt = createdAt,
    updatedAt = updatedAt,
)
