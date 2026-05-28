package com.recipe.ai.data.remote.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiConfigManager @Inject constructor(
    private val client: OkHttpClient
) {
    fun getVendors(): List<VendorPreset> = VendorPreset.all()

    suspend fun testConnection(baseUrl: String, apiKey: String, model: String): Result<Boolean> =
        withContext(Dispatchers.IO) {
            try {
                val url = baseUrl.trimEnd('/') + "/chat/completions"
                val body = """{"model":"$model","messages":[{"role":"user","content":"hi"}],"max_tokens":1}"""
                val request = Request.Builder()
                    .url(url)
                    .addHeader("Authorization", "Bearer $apiKey")
                    .addHeader("Content-Type", "application/json")
                    .post(body.toRequestBody("application/json".toMediaType()))
                    .build()

                val timeoutClient = client.newBuilder()
                    .callTimeout(15, TimeUnit.SECONDS)
                    .build()

                val response = timeoutClient.newCall(request).execute()
                if (response.isSuccessful) {
                    Result.success(true)
                } else {
                    val errorBody = response.body?.string() ?: ""
                    val msg = when (response.code) {
                        401, 403 -> "API Key 无效"
                        404 -> "接口不存在，请检查 Base URL"
                        429 -> "请求过于频繁，请稍后再试"
                        else -> "服务器返回错误 (${response.code})"
                    }
                    Result.failure(Exception(msg))
                }
            } catch (e: UnknownHostException) {
                Result.failure(Exception("无法解析服务器地址，请检查网络"))
            } catch (e: SocketTimeoutException) {
                Result.failure(Exception("连接超时，请检查网络"))
            } catch (e: ConnectException) {
                Result.failure(Exception("无法连接服务器，请检查网络"))
            } catch (e: Exception) {
                Result.failure(Exception("${e.javaClass.simpleName}: ${e.message}"))
            }
        }
}
