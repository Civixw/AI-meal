package com.recipe.ai.data.remote.ai

import com.google.gson.Gson
import com.recipe.ai.data.local.datastore.SecurePreferences
import com.recipe.ai.data.local.datastore.UserPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

enum class AiTask { RECOMMEND, VISION }

@Singleton
class AiService @Inject constructor(
    private val client: OkHttpClient,
    private val gson: Gson,
    private val userPreferences: UserPreferences,
    private val securePreferences: SecurePreferences
) {
    private suspend fun resolveModel(task: AiTask): String {
        val vendorName = userPreferences.selectedVendorName.first()
        val vendor = VendorPreset.all().find { it.name == vendorName } ?: VendorPreset.all().first()
        return when (task) {
            AiTask.RECOMMEND -> vendor.textModel
            AiTask.VISION -> vendor.visionModel
        }
    }

    suspend fun chat(messages: List<ChatMessage>, task: AiTask = AiTask.RECOMMEND): String {
        val vendorName = userPreferences.selectedVendorName.first()
        val vendor = VendorPreset.all().find { it.name == vendorName } ?: VendorPreset.all().first()
        val baseUrl = vendor.baseUrl
        val apiKey = securePreferences.apiKey.first()
        val model = resolveModel(task)

        val request = ChatRequest(model = model, messages = messages)
        val json = gson.toJson(request)

        return withContext(Dispatchers.IO) {
            val httpRequest = Request.Builder()
                .url("$baseUrl/chat/completions")
                .addHeader("Authorization", "Bearer $apiKey")
                .addHeader("Content-Type", "application/json")
                .post(json.toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(httpRequest).execute()
            val body = response.body?.string() ?: throw Exception("Empty response")
            if (!response.isSuccessful) throw Exception("API error ${response.code}: $body")

            gson.fromJson(body, ChatResponse::class.java)
                .choices.firstOrNull()?.message?.content ?: throw Exception("No content")
        }
    }
}
