package com.yuyan.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "page_captures",
    foreignKeys = [ForeignKey(
        entity = ReadingSessionEntity::class,
        parentColumns = ["id"],
        childColumns = ["sessionId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("sessionId")]
)
data class PageCaptureEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val pageNumber: Int?,
    val imageUri: String,
    val ocrText: String?,
    val capturedAt: Long = System.currentTimeMillis(),
    val ocrConfidence: Float?,
)
