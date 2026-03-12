package com.yuyan.core.ocr

import android.graphics.Bitmap
import android.graphics.Rect
import android.net.Uri

interface OcrEngine {
    suspend fun recognizeText(imageUri: Uri): Result<OcrResult>
    suspend fun recognizeText(bitmap: Bitmap): Result<OcrResult>
}

data class OcrResult(
    val fullText: String,
    val blocks: List<TextBlock> = emptyList(),
    val confidence: Float? = null,
)

data class TextBlock(
    val text: String,
    val boundingBox: Rect? = null,
    val confidence: Float? = null,
)
