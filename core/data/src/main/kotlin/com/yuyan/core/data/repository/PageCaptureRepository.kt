package com.yuyan.core.data.repository

import com.yuyan.core.data.mapper.toDomain
import com.yuyan.core.data.mapper.toEntity
import com.yuyan.core.database.dao.PageCaptureDao
import com.yuyan.core.model.PageCapture
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PageCaptureRepository @Inject constructor(
    private val pageCaptureDao: PageCaptureDao,
) {
    fun getPagesForSession(sessionId: Long): Flow<List<PageCapture>> =
        pageCaptureDao.getPagesForSession(sessionId).map { list -> list.map { it.toDomain() } }

    suspend fun addPage(page: PageCapture): Long =
        pageCaptureDao.insertPage(page.toEntity())

    suspend fun updatePage(page: PageCapture) =
        pageCaptureDao.updatePage(page.toEntity())

    suspend fun getOcrTextsForSession(sessionId: Long): List<String> =
        pageCaptureDao.getOcrTextsForSession(sessionId)
}
