package com.yuyan.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.yuyan.core.database.dao.BookDao
import com.yuyan.core.database.dao.ChatMessageDao
import com.yuyan.core.database.dao.DailySummaryDao
import com.yuyan.core.database.dao.PageCaptureDao
import com.yuyan.core.database.dao.ReadingSessionDao
import com.yuyan.core.database.entity.BookEntity
import com.yuyan.core.database.entity.ChatMessageEntity
import com.yuyan.core.database.entity.DailySummaryEntity
import com.yuyan.core.database.entity.PageCaptureEntity
import com.yuyan.core.database.entity.ReadingSessionEntity

@Database(
    entities = [
        BookEntity::class,
        ReadingSessionEntity::class,
        PageCaptureEntity::class,
        ChatMessageEntity::class,
        DailySummaryEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class YuyanDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun readingSessionDao(): ReadingSessionDao
    abstract fun pageCaptureDao(): PageCaptureDao
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun dailySummaryDao(): DailySummaryDao
}
