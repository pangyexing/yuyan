package com.yuyan.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.yuyan.core.database.entity.PageCaptureEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PageCaptureDao {
    @Query("SELECT * FROM page_captures WHERE sessionId = :sessionId ORDER BY capturedAt ASC")
    fun getPagesForSession(sessionId: Long): Flow<List<PageCaptureEntity>>

    @Insert
    suspend fun insertPage(page: PageCaptureEntity): Long

    @Update
    suspend fun updatePage(page: PageCaptureEntity)

    @Query("SELECT ocrText FROM page_captures WHERE sessionId = :sessionId AND ocrText IS NOT NULL ORDER BY capturedAt ASC")
    suspend fun getOcrTextsForSession(sessionId: Long): List<String>
}
