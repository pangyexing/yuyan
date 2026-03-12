package com.yuyan.core.database.di

import android.content.Context
import androidx.room.Room
import com.yuyan.core.database.YuyanDatabase
import com.yuyan.core.database.dao.BookDao
import com.yuyan.core.database.dao.ChatMessageDao
import com.yuyan.core.database.dao.DailySummaryDao
import com.yuyan.core.database.dao.PageCaptureDao
import com.yuyan.core.database.dao.ReadingSessionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): YuyanDatabase {
        return Room.databaseBuilder(
            context,
            YuyanDatabase::class.java,
            "yuyan.db"
        ).build()
    }

    @Provides
    fun provideBookDao(database: YuyanDatabase): BookDao = database.bookDao()

    @Provides
    fun provideReadingSessionDao(database: YuyanDatabase): ReadingSessionDao = database.readingSessionDao()

    @Provides
    fun providePageCaptureDao(database: YuyanDatabase): PageCaptureDao = database.pageCaptureDao()

    @Provides
    fun provideChatMessageDao(database: YuyanDatabase): ChatMessageDao = database.chatMessageDao()

    @Provides
    fun provideDailySummaryDao(database: YuyanDatabase): DailySummaryDao = database.dailySummaryDao()
}
