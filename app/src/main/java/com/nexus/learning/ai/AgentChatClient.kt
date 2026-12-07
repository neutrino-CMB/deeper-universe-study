package com.nexus.learning.ai

import com.nexus.learning.data.local.ChatMessageEntity
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import javax.net.ssl.SSLException

/**
 * Non-streaming OpenAI-compatible chat request. Call from Dispatchers.IO.
 * Never log credentials or raw request/response bodies.
 */
object AgentChatClient {
    fun reply(
        preset: ProviderPreset,
        modelId: String,
        endpointOverride: String,
        apiKey: String,
        history: List<ChatMessageEntity>
    ): String {
        require(apiKey.isNotBlank()) { "请先保存 API Key。" }
        require(modelId.isNotBlank()) { "请先选择模型。" }

        val baseUrl = endpointOverride.trim().ifBlank { preset.baseUrl }.trimEnd('/')
        val url = URL(baseUrl + preset.chatPath)
        require(url.protocol == "https") { "仅允许 HTTPS 接口。" }

        val messages = JSONArray()
            .put(JSONObject()
                .put("role", "system")
                .put("content", SYSTEM_PROMPT))
        history.takeLast(MAX_HISTORY_MESSAGES).forEach { message ->
            if (message.role == "user" || message.role == "assistant") {
                messages.put(JSONObject()
                    .put("role", message.role)
                    .put("content", message.content))
            }
        }
        val body = JSONObject()
            .put("model", modelId)
            .put("messages", messages)
            .put("max_tokens", 1600)
            .put("temperature", 0.7)
            .put("stream", false)

        var connection: HttpURLConnection? = null
        try {
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                doOutput = true
                instanceFollowRedirects = false
                setRequestProperty("Authorization", "Bearer $apiKey")
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("Accept", "application/json")
            }
            connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val status = connection.responseCode
            if (status !in 200..299) {
                throw IOException(when (status) {
                    401 -> "认证失败（HTTP 401），请检查 Key。"
                    403 -> "当前 Key 没有该模型的访问权限（HTTP 403）。"
                    404 -> "接口地址或模型路径不存在（HTTP 404）。"
                    429 -> "请求频率或额度达到限制（HTTP 429）。"
                    in 500..599 -> "模型服务暂时不可用（HTTP $status）。"
                    in 300..399 -> "服务返回重定向，NEXUS 不会携带密钥跟随重定向。"
                    else -> "模型服务返回 HTTP $status。"
                })
            }
            val responseText = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val content = JSONObject(responseText)
                .optJSONArray("choices")
                ?.optJSONObject(0)
                ?.optJSONObject("message")
                ?.opt("content")
            return when (content) {
                is String -> content.trim().ifBlank { "模型返回了空内容，请重试。" }
                is JSONArray -> buildString {
                    for (index in 0 until content.length()) {
                        val part = content.optJSONObject(index)
                        append(part?.optString("text").orEmpty())
                    }
                }.trim().ifBlank { "模型返回了无法识别的内容格式。" }
                else -> "模型响应格式暂不支持，请检查服务商的兼容接口。"
            }
        } catch (e: SSLException) {
            throw IOException("HTTPS/TLS 连接失败，请检查网络或代理。")
        } catch (e: java.net.SocketTimeoutException) {
            throw IOException("请求超时，请检查网络或稍后重试。")
        } catch (e: java.net.UnknownHostException) {
            throw IOException("无法解析服务域名，请检查网络或代理设置。")
        } finally {
            connection?.disconnect()
        }
    }

    private const val CONNECT_TIMEOUT_MS = 20_000
    private const val READ_TIMEOUT_MS = 60_000
    private const val MAX_HISTORY_MESSAGES = 16
    private const val SYSTEM_PROMPT =
        "你是 NEXUS 学习助手。用简体中文交流，表达清晰、耐心、具体。帮助学生拆解任务、理解知识、复习英语和复盘计划。不要编造事实；不确定时明确说明。对学习问题先解释思路，再给可执行的小步骤。避免羞辱、恐吓或制造学习焦虑。"
}
