package com.sharukh.jarvis.ai

import com.sharukh.jarvis.data.ChatMessage
import com.sharukh.jarvis.data.AssistantLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

class AiClient {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .callTimeout(70, TimeUnit.SECONDS)
        .build()

    suspend fun reply(
        endpoint: String,
        model: String,
        conversation: List<ChatMessage>,
        language: AssistantLanguage
    ): String = withContext(Dispatchers.IO) {
        val url = endpoint.trim()
        if (url.isEmpty()) {
            throw IOException("Configure your HTTPS AI backend endpoint in Settings first.")
        }
        if (model.isBlank()) {
            throw IOException("Enter the model name provided by your AI backend in Settings.")
        }
        val parsedUrl = url.toHttpUrlOrNull()
        if (parsedUrl == null || parsedUrl.isHttps.not() ||
            parsedUrl.username.isNotEmpty() || parsedUrl.password.isNotEmpty() ||
            parsedUrl.query != null || parsedUrl.fragment != null
        ) {
            throw IOException("Use a valid HTTPS backend URL without credentials or query parameters.")
        }

        val messages = JSONArray().put(
            JSONObject()
                .put("role", "system")
                .put(
                    "content",
                    "You are JARVIS, a polite, confident, friendly and professional personal " +
                        "assistant for SHARUKH. Speak naturally and explain difficult things simply. " +
                        "Respond in ${language.displayName}, unless the user asks for another language."
                )
        )
        conversation.forEach { message ->
            messages.put(
                JSONObject()
                    .put("role", message.role)
                    .put("content", message.text)
            )
        }

        val payload = JSONObject()
            .put("model", model.trim())
            .put("messages", messages)
            .toString()
        val request = Request.Builder()
            .url(parsedUrl)
            .header("Accept", "application/json")
            .post(payload.toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        httpClient.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw IOException("AI backend returned HTTP ${response.code}. Check its status and configuration.")
            }
            val content = runCatching {
                JSONObject(body)
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content")
                    .trim()
            }.getOrElse {
                throw IOException("The AI backend response was not in the expected chat-completions format.")
            }
            if (content.isBlank()) {
                throw IOException("The AI backend returned an empty response.")
            }
            content
        }
    }
}
