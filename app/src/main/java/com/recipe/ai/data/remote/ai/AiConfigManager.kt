package com.recipe.ai.data.remote.ai

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

data class ModelListResponse(
    val `data`: List<ModelItem>? = null
)

data class ModelItem(
    val id: String
)

@Singleton
class AiConfigManager @Inject constructor(
    private val client: OkHttpClient,
    private val gson: Gson
) {
    fun getVendors(): List<VendorPreset> = VendorPreset.all()

    suspend fun fetchModels(baseUrl: String, apiKey: String): Result<List<String>> {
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
            val body = response.body?.string() ?: ""

            if (!response.isSuccessful) {
                val errorMsg = when (response.code) {
                    401 -> "API Key 无效"
                    404 -> "该厂商不支持模型列表接口"
                    else -> "获取模型列表失败 (${response.code})"
                }
                return Result.failure(Exception(errorMsg))
            }

            val modelResponse = gson.fromJson(body, ModelListResponse::class.java)
            val models = modelResponse.data?.map { it.id } ?: emptyList()

            if (models.isEmpty()) {
                return Result.failure(Exception("该厂商无可用模型"))
            }
            Result.success(models)
        } catch (e: java.net.SocketTimeoutException) {
            Result.failure(Exception("获取模型列表超时，请检查网络"))
        } catch (e: Exception) {
            if (e.message?.contains("API Key") == true || e.message?.contains("不支持") == true) {
                Result.failure(e)
            } else {
                Result.failure(Exception("模型列表解析失败"))
            }
        }
    }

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
