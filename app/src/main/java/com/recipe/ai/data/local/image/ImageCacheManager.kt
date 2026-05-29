package com.recipe.ai.data.local.image

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ImageCacheManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val client: OkHttpClient
) {
    suspend fun downloadAndCache(imageUrl: String, recipeId: Long): String? = withContext(Dispatchers.IO) {
        try {
            val cacheDir = File(context.cacheDir, "recipes")
            if (!cacheDir.exists()) cacheDir.mkdirs()
            val file = File(cacheDir, "${recipeId}.jpg")

            val request = Request.Builder()
                .url(imageUrl)
                .addHeader("User-Agent", "AiRecipe/1.0")
                .get()
                .build()
            val response = client.newCall(request).execute()
            if (!response.isSuccessful) return@withContext null

            response.body?.byteStream()?.use { input ->
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            file.absolutePath
        } catch (e: Exception) {
            null
        }
    }
}
