package com.nexus.learning.ai

enum class ApiAuthStyle {
    BEARER,
    BEARER_OR_X_API_KEY
}

data class ProviderPreset(
    val id: String,
    val displayName: String,
    val baseUrl: String,
    val chatPath: String,
    val authStyle: ApiAuthStyle,
    val defaultModelId: String?,
    val selectableModelIds: List<String>,
    val supportsStreaming: Boolean,
    val note: String
)

object ProviderCatalog {
    val presets: List<ProviderPreset> = listOf(
        ProviderPreset(
            id = "teleai_xing",
            displayName = "天翼星辰",
            baseUrl = "https://api-maas.teleai.com.cn/v1",
            chatPath = "/chat/completions",
            authStyle = ApiAuthStyle.BEARER_OR_X_API_KEY,
            defaultModelId = null,
            selectableModelIds = listOf(
                "Xing4.1-Preview",
                "Xing4.0-29B-A4B",
                "TeleChat3-438B-A24B"
            ),
            supportsStreaming = true,
            note = "模型是否可用取决于当前 API Key 的开通权限。"
        ),
        ProviderPreset(
            id = "zhipu_glm",
            displayName = "智谱 GLM",
            baseUrl = "https://open.bigmodel.cn/api/paas/v4",
            chatPath = "/chat/completions",
            authStyle = ApiAuthStyle.BEARER,
            defaultModelId = "glm-5.4",
            selectableModelIds = listOf("glm-5.4", "glm-5.2", "glm-5.3-flash"),
            supportsStreaming = true,
            note = "默认示例为 glm-5.4；具体可用模型取决于账号权限，部分参数和能力具有 GLM 专有差异。"
        ),
        ProviderPreset(
            id = "deepseek_v41",
            displayName = "DeepSeek V4.1",
            baseUrl = "https://api.deepseek.com",
            chatPath = "/chat/completions",
            authStyle = ApiAuthStyle.BEARER,
            defaultModelId = "deepseek-flash",
            selectableModelIds = listOf("deepseek-flash", "deepseek-v4-pro"),
            supportsStreaming = true,
            note = "官方当前将 V4.1 Flash 通过 deepseek-flash 模型 ID 提供。"
        )
    )

    fun find(id: String): ProviderPreset? = presets.firstOrNull { it.id == id }
}
