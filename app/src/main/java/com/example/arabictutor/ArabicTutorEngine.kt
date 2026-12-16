package com.example.arabictutor

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

sealed class TutorResult {
    data class OfflineAnswer(val title: String, val answer: String) : TutorResult()
    data class ChatGptApiAnswer(val answer: String) : TutorResult()
    data class ChatGptWebWithGmail(val chatGptUrl: String, val googleBackupUrl: String) : TutorResult()
    data class GoogleFallback(val googleUrl: String, val notice: String) : TutorResult()
}

class ArabicTutorEngine {

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    private val simplePromptPrefix =
        "به زبان فارسی و بی‌نهایت ساده، قدم‌به‌قدم و با مثال کوتاه (مناسب مبتدی) به این سوال عربی جواب بده: "

    suspend fun askQuestion(question: String, openAiApiKey: String): TutorResult =
        withContext(Dispatchers.IO) {

            val localRule = LocalArabicKnowledgeBase.findAnswer(question)
            if (localRule != null) {
                return@withContext TutorResult.OfflineAnswer(
                    title = localRule.title,
                    answer = localRule.simpleExplanation
                )
            }

            val encodedGoogleQuery = URLEncoder.encode("آموزش ساده عربی $question", "UTF-8")
            val googleSearchUrl = "https://www.google.com/search?q=$encodedGoogleQuery"

            if (openAiApiKey.isBlank()) {
                val fullPrompt = URLEncoder.encode(simplePromptPrefix + question, "UTF-8")
                val chatGptWebUrl = "https://chatgpt.com/?q=$fullPrompt"
                return@withContext TutorResult.ChatGptWebWithGmail(
                    chatGptUrl = chatGptWebUrl,
                    googleBackupUrl = googleSearchUrl
                )
            }

            try {
                val aiResponse = callOpenAiApi(question, openAiApiKey)
                if (!aiResponse.isNullOrBlank()) {
                    return@withContext TutorResult.ChatGptApiAnswer(aiResponse)
                }
            } catch (_: Exception) {
            }

            return@withContext TutorResult.GoogleFallback(
                googleUrl = googleSearchUrl,
                notice = "اتصال به ChatGPT برقرار نشد؛ جواب به صورت خودکار از گوگل پیدا شد:"
            )
        }

    private fun callOpenAiApi(question: String, apiKey: String): String? {
        val messages = JSONArray().apply {
            put(JSONObject().apply {
                put("role", "system")
                put(
                    "content",
                    "تو یک معلم صبور عربی فصحی هستی. هر سوال را به زبان فارسی، بی‌نهایت ساده، مرحله‌به‌مرحله، بدون اصطلاحات پیچیده و همراه با یک مثال اعراب‌گذاری‌شده توضیح بده."
                )
            })
            put(JSONObject().apply {
                put("role", "user")
                put("content", question)
            })
        }

        val payload = JSONObject().apply {
            put("model", "gpt-4o-mini")
            put("messages", messages)
            put("temperature", 0.3)
        }

        val requestBody = payload.toString()
            .toRequestBody("application/json; charset=utf-8".toMediaType())

        val request = Request.Builder()
            .url("https://api.openai.com/v1/chat/completions")
            .addHeader("Authorization", "Bearer $apiKey")
            .post(requestBody)
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            val rawJson = response.body?.string() ?: return null
            val root = JSONObject(rawJson)
            return root
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")
                .trim()
        }
    }
}
