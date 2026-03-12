package com.yuyan.feature.reading

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yuyan.core.data.repository.BookRepository
import com.yuyan.core.data.repository.PageCaptureRepository
import com.yuyan.core.data.repository.ReadingSessionRepository
import com.yuyan.core.model.Book
import com.yuyan.core.model.PageCapture
import com.yuyan.core.model.ReadingSession
import com.yuyan.core.ocr.OcrEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReadingUiState(
    val book: Book? = null,
    val session: ReadingSession? = null,
    val pages: List<PageCapture> = emptyList(),
    val isProcessingOcr: Boolean = false,
    val showCamera: Boolean = false,
    val ocrError: String? = null,
)

@HiltViewModel
class ReadingViewModel @Inject constructor(
    private val bookRepository: BookRepository,
    private val sessionRepository: ReadingSessionRepository,
    private val pageCaptureRepository: PageCaptureRepository,
    private val ocrEngine: OcrEngine,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReadingUiState())
    val uiState: StateFlow<ReadingUiState> = _uiState.asStateFlow()

    fun loadBook(bookId: Long) {
        viewModelScope.launch {
            bookRepository.getBookById(bookId).collect { book ->
                _uiState.value = _uiState.value.copy(book = book)
            }
        }
    }

    fun startOrResumeSession(bookId: Long) {
        viewModelScope.launch {
            val active = sessionRepository.getActiveSession().firstOrNull()
            val sessionId = if (active != null && active.bookId == bookId) {
                active.id
            } else {
                sessionRepository.startSession(bookId)
            }

            launch {
                sessionRepository.getSessionById(sessionId).collect { session ->
                    _uiState.value = _uiState.value.copy(session = session)
                }
            }
            launch {
                pageCaptureRepository.getPagesForSession(sessionId).collect { pages ->
                    _uiState.value = _uiState.value.copy(pages = pages)
                }
            }
        }
    }

    fun showCamera() {
        _uiState.value = _uiState.value.copy(showCamera = true)
    }

    fun hideCamera() {
        _uiState.value = _uiState.value.copy(showCamera = false)
    }

    fun onPhotoCaptured(imageUri: Uri) {
        val sessionId = _uiState.value.session?.id ?: return
        _uiState.value = _uiState.value.copy(showCamera = false, isProcessingOcr = true, ocrError = null)

        viewModelScope.launch {
            val pageId = pageCaptureRepository.addPage(
                PageCapture(
                    sessionId = sessionId,
                    imageUri = imageUri.toString(),
                    pageNumber = _uiState.value.pages.size + 1,
                )
            )

            val ocrResult = ocrEngine.recognizeText(imageUri)
            ocrResult.onSuccess { result ->
                pageCaptureRepository.updatePage(
                    PageCapture(
                        id = pageId,
                        sessionId = sessionId,
                        imageUri = imageUri.toString(),
                        pageNumber = _uiState.value.pages.size,
                        ocrText = result.fullText,
                        ocrConfidence = result.confidence,
                    )
                )
                _uiState.value = _uiState.value.copy(isProcessingOcr = false)
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isProcessingOcr = false,
                    ocrError = error.message ?: "OCR 识别失败",
                )
            }
        }
    }

    fun endSession() {
        viewModelScope.launch {
            _uiState.value.session?.let { session ->
                sessionRepository.endSession(session)
                _uiState.value = _uiState.value.copy(session = null, pages = emptyList())
            }
        }
    }

    fun dismissError() {
        _uiState.value = _uiState.value.copy(ocrError = null)
    }
}
