package com.yuyan.core.data.repository

import com.yuyan.core.data.mapper.toDomain
import com.yuyan.core.data.mapper.toEntity
import com.yuyan.core.database.dao.ChatMessageDao
import com.yuyan.core.model.ChatMessage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepository @Inject constructor(
    private val chatMessageDao: ChatMessageDao,
) {
    fun getMessagesForSession(sessionId: Long): Flow<List<ChatMessage>> =
        chatMessageDao.getMessagesForSession(sessionId).map { list -> list.map { it.toDomain() } }

    suspend fun addMessage(message: ChatMessage): Long =
        chatMessageDao.insertMessage(message.toEntity())

    fun searchMessages(query: String): Flow<List<ChatMessage>> =
        chatMessageDao.searchMessages(query).map { list -> list.map { it.toDomain() } }
}
