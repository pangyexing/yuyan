package com.yuyan.core.ocr.engine

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import com.yuyan.core.ocr.OcrEngine
import com.yuyan.core.ocr.OcrResult
import com.yuyan.core.ocr.TextBlock
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@Singleton
class MlKitOcrEngine @Inject constructor(
    @ApplicationContext private val context: Context,
) : OcrEngine {

    private val recognizer = TextRecognition.getClient(ChineseTextRecognizerOptions.Builder().build())

    override suspend fun recognizeText(imageUri: Uri): Result<OcrResult> = runCatching {
        val image = InputImage.fromFilePath(context, imageUri)
        processImage(image)
    }

    override suspend fun recognizeText(bitmap: Bitmap): Result<OcrResult> = runCatching {
        val image = InputImage.fromBitmap(bitmap, 0)
        processImage(image)
    }

    private suspend fun processImage(image: InputImage): OcrResult =
        suspendCancellableCoroutine { cont ->
            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    val blocks = visionText.textBlocks.map { block ->
                        TextBlock(
                            text = block.text,
                            boundingBox = block.boundingBox,
                        )
                    }
                    cont.resume(
                        OcrResult(
                            fullText = visionText.text,
                            blocks = blocks,
                        )
                    )
                }
                .addOnFailureListener { e ->
                    cont.resumeWithException(e)
                }
        }
}
