package com.recipe.ai.data.remote.ai

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiConfigManager @Inject constructor(
    private val client: OkHttpClient
) {
    fun getVendors(): List<VendorPreset> = VendorPreset.all()

    suspend fun testConnection(baseUrl: String, apiKey: String, model: String): Result<Boolean> {
        return try {
            val url = baseUrl.trimEnd('/') + "/chat/completions"
            val body = """{"model":"$model","messages":[{"role":"user","content":"hi"}],"max_tokens":1}"""
            val request = Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer $apiKey")
                .addHeader("Content-Type", "application/json")
                .post(body.toRequestBody("application/json".toMediaType()))
                .build()

            val timeoutClient = client.newBuilder()
                .callTimeout(10, TimeUnit.SECONDS)
                .build()

            val response = timeoutClient.newCall(request).execute()
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                val errorBody = response.body?.string() ?: ""
                val msg = when (response.code) {
                    401, 403 -> "API Key 无效"
                    else -> "连接失败 (${response.code})"
                }
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("连接失败: ${e.message}"))
        }
    }
}
