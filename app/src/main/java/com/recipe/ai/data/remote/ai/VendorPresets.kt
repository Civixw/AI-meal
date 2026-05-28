package com.recipe.ai.data.remote.ai

data class VendorPreset(
    val name: String,
    val baseUrl: String,
    val visionModel: String,
    val textModel: String
) {
    companion object {
        fun all(): List<VendorPreset> = listOf(
            VendorPreset(
                name = "OpenAI",
                baseUrl = "https://api.openai.com/v1",
                visionModel = "gpt-4o-mini",
                textModel = "gpt-4.1-mini"
            ),
            VendorPreset(
                name = "阿里云 (DashScope)",
                baseUrl = "https://dashscope.aliyuncs.com/compatible-mode/v1",
                visionModel = "qwen-vl-max",
                textModel = "qwen-turbo"
            ),
            VendorPreset(
                name = "智谱 GLM",
                baseUrl = "https://open.bigmodel.cn/api/paas/v4",
                visionModel = "glm-4v-flash",
                textModel = "glm-4-plus"
            )
        )
    }

    val displayName: String get() = "$name (支持识图 + 智能推荐)"
}
