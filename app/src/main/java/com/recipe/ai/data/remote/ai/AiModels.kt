package com.recipe.ai.data.remote.ai

import com.google.gson.annotations.SerializedName

data class ChatRequest(
    val model: String,
    val messages: List<ChatMessage>,
    val temperature: Double = 0.9,
    @SerializedName("max_tokens") val maxTokens: Int = 2000
)

data class ChatMessage(
    val role: String,
    val content: Any
)

data class ContentPart(
    val type: String,
    @SerializedName("image_url") val imageUrl: ImageUrl? = null,
    val text: String? = null
)

data class ImageUrl(val url: String)

data class ChatResponse(val choices: List<Choice>)
data class Choice(val message: ResponseMessage)
data class ResponseMessage(val content: String)
