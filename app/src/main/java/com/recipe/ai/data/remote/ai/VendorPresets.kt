package com.recipe.ai.data.remote.ai

data class VendorPreset(
    val name: String,
    val baseUrl: String,
    val isCustom: Boolean = false
) {
    companion object {
        fun all(): List<VendorPreset> = listOf(
            VendorPreset("OpenAI", "https://api.openai.com/v1"),
            VendorPreset("阿里云 (DashScope)", "https://dashscope.aliyuncs.com/compatible-mode/v1"),
            VendorPreset("DeepSeek", "https://api.deepseek.com/v1"),
            VendorPreset("智谱 GLM", "https://open.bigmodel.cn/api/paas/v4"),
            VendorPreset("OpenRouter", "https://openrouter.ai/api/v1"),
            VendorPreset("自定义", "", isCustom = true)
        )

        fun custom(): VendorPreset = all().last()
    }

    val displayName: String get() = if (isCustom) name else "$name ($baseUrl)"
}
