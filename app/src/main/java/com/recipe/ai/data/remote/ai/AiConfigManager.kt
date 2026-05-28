package com.recipe.ai.data.remote.ai

import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiConfigManager @Inject constructor(
    private val client: OkHttpClient
) {
    fun getVendors(): List<VendorPreset> = VendorPreset.all()

    suspend fun testConnection(baseUrl: String, apiKey: String): Result<Boolean> {
        return try {
            val url = baseUrl.trimEnd('/') + "/models"
            val request = Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer $apiKey")
                .get()
                .build()

            val timeoutClient = client.newBuilder()
                .callTimeout(10, TimeUnit.SECONDS)
                .build()

            val response = timeoutClient.newCall(request).execute()
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                val body = response.body?.string() ?: ""
                Result.failure(Exception("连接失败 (${response.code}): $body"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("连接失败: ${e.message}"))
        }
    }
}
