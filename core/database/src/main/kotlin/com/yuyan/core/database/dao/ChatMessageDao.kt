package com.yuyan.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.yuyan.core.database.entity.ChatMessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages WHERE sessionId = :sessionId ORDER BY timestamp ASC")
    fun getMessagesForSession(sessionId: Long): Flow<List<ChatMessageEntity>>

    @Insert
    suspend fun insertMessage(message: ChatMessageEntity): Long

    @Query("SELECT * FROM chat_messages WHERE content LIKE '%' || :query || '%'")
    fun searchMessages(query: String): Flow<List<ChatMessageEntity>>
}
