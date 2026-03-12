package com.yuyan.core.data.repository

import com.yuyan.core.data.mapper.toDomain
import com.yuyan.core.data.mapper.toEntity
import com.yuyan.core.database.dao.ReadingSessionDao
import com.yuyan.core.model.ReadingSession
import com.yuyan.core.model.SessionStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReadingSessionRepository @Inject constructor(
    private val sessionDao: ReadingSessionDao,
) {
    fun getSessionsForBook(bookId: Long): Flow<List<ReadingSession>> =
        sessionDao.getSessionsForBook(bookId).map { list -> list.map { it.toDomain() } }

    fun getSessionById(id: Long): Flow<ReadingSession?> =
        sessionDao.getSessionById(id).map { it?.toDomain() }

    fun getActiveSession(): Flow<ReadingSession?> =
        sessionDao.getActiveSession().map { it?.toDomain() }

    suspend fun startSession(bookId: Long): Long {
        val session = ReadingSession(bookId = bookId, status = SessionStatus.ACTIVE)
        return sessionDao.insertSession(session.toEntity())
    }

    suspend fun endSession(session: ReadingSession) {
        sessionDao.updateSession(
            session.copy(
                status = SessionStatus.COMPLETED,
                endTime = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis(),
            ).toEntity()
        )
    }

    suspend fun updateSession(session: ReadingSession) {
        sessionDao.updateSession(session.toEntity())
    }
}
