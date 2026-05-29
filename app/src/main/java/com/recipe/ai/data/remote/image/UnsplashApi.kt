package com.recipe.ai.data.remote.image

import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UnsplashApi @Inject constructor(
    private val client: OkHttpClient,
    private val gson: Gson
) {
    companion object {
        private const val ACCESS_KEY = "9TQ-6mg6FoSxrxLWhdfbjUsMRXXgwsqJjEV_cl4sIY0"
        private const val BASE_URL = "https://api.unsplash.com/search/photos"
    }

    suspend fun searchFoodPhoto(dishName: String): String? = withContext(Dispatchers.IO) {
        try {
            val query = URLEncoder.encode("$dishName food", "UTF-8")
            val url = "$BASE_URL?query=$query&per_page=1&orientation=squarish"
            val request = Request.Builder()
                .url(url)
                .addHeader("Authorization", "Client-ID $ACCESS_KEY")
                .addHeader("User-Agent", "AiRecipe/1.0")
                .get()
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) return@withContext null
            val body = response.body?.string() ?: return@withContext null
            val result = gson.fromJson(body, UnsplashResponse::class.java)
            result.results.firstOrNull()?.urls?.small
        } catch (e: Exception) {
            null
        }
    }
}

data class UnsplashResponse(
    val results: List<UnsplashPhoto>
)

data class UnsplashPhoto(
    val urls: UnsplashUrls
)

data class UnsplashUrls(
    val small: String
)
