package com.nexus.learning.ai

import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import javax.net.ssl.SSLException

object ProviderConnectionTester {
    /**
     * Sends a fixed, low-token test prompt. Call this from Dispatchers.IO.
     * Never log apiKey, request headers, or the request body.
     */
    fun test(
        preset: ProviderPreset,
        modelId: String,
        endpointOverride: String,
        apiKey: String
    ): String {
        if (apiKey.isBlank()) return "请先保存该服务商的 API Key。"
        if (modelId.isBlank()) return "请先填写模型 ID。"

        val baseUrl = endpointOverride.trim().ifBlank { preset.baseUrl }.trimEnd('/')
        val requestUrl = try {
            URL(baseUrl + preset.chatPath)
        } catch (_: Exception) {
            return "接口地址格式无效。"
        }
        if (requestUrl.protocol != "https") return "连接测试只允许 HTTPS 地址。"

        val body = JSONObject()
            .put("model", modelId)
            .put(
                "messages",
                JSONArray().put(
                    JSONObject()
                        .put("role", "user")
                        .put("content", "Reply with exactly: OK")
                )
            )
            .put("max_tokens", 16)
            .put("stream", false)

        var connection: HttpURLConnection? = null
        return try {
            connection = (requestUrl.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                doOutput = true
                instanceFollowRedirects = false
                setRequestProperty("Authorization", "Bearer $apiKey")
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("Accept", "application/json")
            }

            connection.outputStream.use { output ->
                output.write(body.toString().toByteArray(Charsets.UTF_8))
            }

            val status = connection.responseCode
            when {
                status in 200..299 -> "连接成功，模型已返回响应。"
                status in 300..399 -> "服务返回了重定向。为保护密钥，NEXUS 不会跟随重定向。"
                status == 401 -> "HTTP 401：认证失败，请检查 API Key 或服务商要求的认证方式。"
                status == 403 -> "HTTP 403：账号或 Key 可能没有该模型的访问权限。"
                status == 404 -> "HTTP 404：请检查接口地址和模型服务路径。"
                status == 429 -> "HTTP 429：请求频率或额度已达到限制。"
                status >= 500 -> "服务商暂时不可用（HTTP $status）。"
                else -> "服务商返回 HTTP $status。"
            }
        } catch (_: SocketTimeoutException) {
            "连接超时，请检查网络或代理地址。"
        } catch (_: SSLException) {
            "HTTPS/TLS 握手失败，请检查网络、证书或代理配置。"
        } catch (_: java.net.UnknownHostException) {
            "无法解析服务域名，请检查网络连接或 DNS。"
        } catch (_: IOException) {
            "网络请求失败，请检查网络或代理设置。"
        } catch (_: Exception) {
            "连接测试失败，请检查服务商配置。"
        } finally {
            connection?.disconnect()
        }
    }

    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val READ_TIMEOUT_MS = 20_000
}
