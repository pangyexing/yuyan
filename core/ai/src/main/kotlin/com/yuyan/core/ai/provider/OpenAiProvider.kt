package com.yuyan.core.ai.provider

import com.yuyan.core.ai.LlmConfig
import com.yuyan.core.ai.LlmMessage
import com.yuyan.core.ai.LlmProvider
import com.yuyan.core.ai.LlmResponse
import com.yuyan.core.ai.LlmRole
import com.yuyan.core.ai.LlmStreamEvent
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.sse.EventSource
import okhttp3.sse.EventSourceListener
import okhttp3.sse.EventSources
import org.json.JSONArray
import org.json.JSONObject
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OpenAiProvider @Inject constructor(
    private val client: OkHttpClient,
) : LlmProvider {
    override val providerId: String = "openai"
    override val displayName: String = "OpenAI"

    private var apiKey: String = ""
    private var baseUrl: String = "https://api.openai.com/v1"

    fun configure(apiKey: String, baseUrl: String = "https://api.openai.com/v1") {
        this.apiKey = apiKey
        this.baseUrl = baseUrl.trimEnd('/')
    }

    override suspend fun sendMessage(
        messages: List<LlmMessage>,
        config: LlmConfig,
    ): Result<LlmResponse> = runCatching {
        val body = buildRequestBody(messages, config, stream = false)
        val request = buildRequest(body)
        val response = client.newCall(request).execute()
        parseResponse(response)
    }

    override fun streamMessage(
        messages: List<LlmMessage>,
        config: LlmConfig,
    ): Flow<LlmStreamEvent> = callbackFlow {
        val body = buildRequestBody(messages, config, stream = true)
        val request = buildRequest(body)

        Timber.d("LLM request URL: ${request.url}")
        Timber.d("LLM request body: $body")

        val listener = object : EventSourceListener() {
            override fun onOpen(eventSource: EventSource, response: Response) {
                Timber.d("SSE opened: ${response.code}")
            }

            override fun onEvent(eventSource: EventSource, id: String?, type: String?, data: String) {
                if (data == "[DONE]") {
                    trySend(LlmStreamEvent.Complete)
                    close()
                    return
                }
                try {
                    val json = JSONObject(data)
                    val choices = json.optJSONArray("choices") ?: return
                    val delta = choices.optJSONObject(0)?.optJSONObject("delta") ?: return
                    val content = delta.optString("content", "")
                    if (content.isNotEmpty()) {
                        trySend(LlmStreamEvent.Delta(content))
                    }
                } catch (e: Exception) {
                    Timber.w(e, "Failed to parse SSE data")
                }
            }

            override fun onFailure(eventSource: EventSource, t: Throwable?, response: Response?) {
                val responseBody = try { response?.body?.string() } catch (_: Exception) { null }
                Timber.e("SSE failed: code=${response?.code}, body=$responseBody, error=${t?.message}")
                val errorMsg = responseBody ?: "SSE connection failed: ${response?.code}"
                trySend(LlmStreamEvent.Error(Exception(errorMsg)))
                close()
            }

            override fun onClosed(eventSource: EventSource) {
                close()
            }
        }

        val factory = EventSources.createFactory(client)
        val eventSource = factory.newEventSource(request, listener)

        awaitClose {
            eventSource.cancel()
        }
    }

    override suspend fun isAvailable(): Boolean = apiKey.isNotBlank()

    private fun buildRequestBody(
        messages: List<LlmMessage>,
        config: LlmConfig,
        stream: Boolean,
    ): String {
        val messagesArray = JSONArray()

        config.systemPrompt?.let { prompt ->
            messagesArray.put(JSONObject().apply {
                put("role", "system")
                put("content", prompt)
            })
        }

        messages.forEach { msg ->
            messagesArray.put(JSONObject().apply {
                put("role", when (msg.role) {
                    LlmRole.SYSTEM -> "system"
                    LlmRole.USER -> "user"
                    LlmRole.ASSISTANT -> "assistant"
                })
                put("content", msg.content)
            })
        }

        val model = config.model.ifBlank { "gpt-4o-mini" }

        return JSONObject().apply {
            put("model", model)
            put("messages", messagesArray)
            put("stream", stream)
        }.toString()
    }

    private fun buildRequest(body: String): Request {
        return Request.Builder()
            .url("$baseUrl/chat/completions")
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .addHeader("Accept", "text/event-stream")
            .post(body.toRequestBody("application/json".toMediaType()))
            .build()
    }

    private fun parseResponse(response: Response): LlmResponse {
        val responseBody = response.body?.string()
            ?: throw Exception("Empty response body")

        if (!response.isSuccessful) {
            throw Exception("API error ${response.code}: $responseBody")
        }

        val json = JSONObject(responseBody)
        val choices = json.getJSONArray("choices")
        val content = choices.getJSONObject(0)
            .getJSONObject("message")
            .getString("content")

        val usage = json.optJSONObject("usage")
        val tokensUsed = usage?.optInt("total_tokens")

        return LlmResponse(
            content = content,
            tokensUsed = tokensUsed,
            model = json.optString("model"),
        )
    }
}
