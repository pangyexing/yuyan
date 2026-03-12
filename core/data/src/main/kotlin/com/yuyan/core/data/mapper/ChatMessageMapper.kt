package com.yuyan.core.data.mapper

import com.yuyan.core.database.entity.ChatMessageEntity
import com.yuyan.core.model.ChatMessage
import com.yuyan.core.model.MessageRole

fun ChatMessageEntity.toDomain(): ChatMessage = ChatMessage(
    id = id,
    sessionId = sessionId,
    role = MessageRole.valueOf(role),
    content = content,
    timestamp = timestamp,
    referencedPageIds = referencedPageIds
        ?.split(",")
        ?.filter { it.isNotBlank() }
        ?.map { it.toLong() }
        ?: emptyList(),
)

fun ChatMessage.toEntity(): ChatMessageEntity = ChatMessageEntity(
    id = id,
    sessionId = sessionId,
    role = role.name,
    content = content,
    timestamp = timestamp,
    referencedPageIds = referencedPageIds.takeIf { it.isNotEmpty() }?.joinToString(","),
)
