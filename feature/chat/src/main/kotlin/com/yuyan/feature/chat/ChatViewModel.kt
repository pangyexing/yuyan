package com.yuyan.feature.chat

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yuyan.core.ai.LlmConfig
import com.yuyan.core.ai.LlmMessage
import com.yuyan.core.ai.LlmProviderFactory
import com.yuyan.core.ai.LlmRole
import com.yuyan.core.ai.LlmStreamEvent
import com.yuyan.core.data.repository.ChatRepository
import com.yuyan.core.data.repository.PageCaptureRepository
import com.yuyan.core.model.ChatMessage
import com.yuyan.core.model.MessageRole
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val inputText: String = "",
    val isLoading: Boolean = false,
    val streamingText: String = "",
    val error: String? = null,
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    private val pageCaptureRepository: PageCaptureRepository,
    private val llmProviderFactory: LlmProviderFactory,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val sessionId: Long = savedStateHandle["sessionId"] ?: 0L

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    init {
        if (sessionId > 0) {
            viewModelScope.launch {
                chatRepository.getMessagesForSession(sessionId).collect { messages ->
                    _uiState.value = _uiState.value.copy(messages = messages)
                }
            }
        }
    }

    fun updateInput(text: String) {
        _uiState.value = _uiState.value.copy(inputText = text)
    }

    fun sendMessage() {
        val text = _uiState.value.inputText.trim()
        if (text.isBlank() || _uiState.value.isLoading) return

        _uiState.value = _uiState.value.copy(inputText = "", isLoading = true, error = null)

        viewModelScope.launch {
            // Save user message
            chatRepository.addMessage(
                ChatMessage(sessionId = sessionId, role = MessageRole.USER, content = text)
            )

            // Build context from OCR pages
            val ocrTexts = pageCaptureRepository.getOcrTextsForSession(sessionId)
            val bookContext = if (ocrTexts.isNotEmpty()) {
                ocrTexts.joinToString("\n\n---\n\n")
            } else ""

            val systemPrompt = buildString {
                append("你是一个阅读伴侣助手，帮助用户理解他们正在阅读的书籍内容。")
                append("请根据提供的书页内容来回答用户的问题。如果问题超出了书页内容范围，也可以结合你的知识来回答。")
                if (bookContext.isNotBlank()) {
                    append("\n\n以下是用户当前阅读的书页内容：\n\n")
                    append(bookContext)
                }
            }

            // Build conversation for LLM
            val currentMessages = _uiState.value.messages
            val llmMessages = currentMessages.map { msg ->
                LlmMessage(
                    role = when (msg.role) {
                        MessageRole.USER -> LlmRole.USER
                        MessageRole.ASSISTANT -> LlmRole.ASSISTANT
                        MessageRole.SYSTEM -> LlmRole.SYSTEM
                    },
                    content = msg.content,
                )
            }

            val provider = llmProviderFactory.getDefaultProvider()
            if (!provider.isAvailable()) {
                // Save a placeholder response when API is not configured
                val fallback = "AI 服务未配置。请在设置中配置 API Key。\n\n你的问题是：\"$text\""
                chatRepository.addMessage(
                    ChatMessage(sessionId = sessionId, role = MessageRole.ASSISTANT, content = fallback)
                )
                _uiState.value = _uiState.value.copy(isLoading = false)
                return@launch
            }

            // Stream response
            val config = LlmConfig(model = "glm-4-flash", systemPrompt = systemPrompt)
            val responseBuilder = StringBuilder()
            _uiState.value = _uiState.value.copy(streamingText = "")

            provider.streamMessage(llmMessages, config).collect { event ->
                when (event) {
                    is LlmStreamEvent.Delta -> {
                        responseBuilder.append(event.text)
                        _uiState.value = _uiState.value.copy(streamingText = responseBuilder.toString())
                    }
                    is LlmStreamEvent.Complete -> {
                        chatRepository.addMessage(
                            ChatMessage(
                                sessionId = sessionId,
                                role = MessageRole.ASSISTANT,
                                content = responseBuilder.toString(),
                            )
                        )
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            streamingText = "",
                        )
                    }
                    is LlmStreamEvent.Error -> {
                        val errorMsg = "回答出错: ${event.throwable.message}"
                        chatRepository.addMessage(
                            ChatMessage(
                                sessionId = sessionId,
                                role = MessageRole.ASSISTANT,
                                content = responseBuilder.toString().ifBlank { errorMsg },
                            )
                        )
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            streamingText = "",
                            error = errorMsg,
                        )
                    }
                }
            }
        }
    }

    fun dismissError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
