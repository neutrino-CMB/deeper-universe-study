package com.nexus.learning.ai

import android.content.Context
import android.net.Uri

/**
 * Non-secret provider preferences. API keys are kept separately in LocalCredentialVault.
 */
class ProviderSettingsStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE
    )

    fun modelId(providerId: String, fallback: String): String =
        preferences.getString(modelKey(providerId), fallback) ?: fallback

    fun setModelId(providerId: String, modelId: String) {
        require(providerId.isNotBlank()) { "Provider ID cannot be blank." }
        require(modelId.isNotBlank() && modelId.length <= 128 && !modelId.any(Char::isWhitespace)) {
            "Model ID must be 1-128 non-whitespace characters."
        }
        preferences.edit().putString(modelKey(providerId), modelId.trim()).apply()
    }

    fun baseUrlOverride(providerId: String): String =
        preferences.getString(endpointKey(providerId), "").orEmpty()

    fun setBaseUrlOverride(providerId: String, endpoint: String) {
        require(providerId.isNotBlank()) { "Provider ID cannot be blank." }
        val normalized = endpoint.trim().trimEnd('/')
        if (normalized.isNotEmpty()) {
            val uri = Uri.parse(normalized)
            require(
                uri.scheme == "https" &&
                    !uri.host.isNullOrBlank() &&
                    uri.userInfo == null &&
                    uri.query == null &&
                    uri.fragment == null
            ) {
                "Custom endpoint must be an HTTPS URL without embedded credentials, query, or fragment."
            }
        }
        preferences.edit().putString(endpointKey(providerId), normalized).apply()
    }

    private fun modelKey(providerId: String) = "model_${providerId.trim()}"
    private fun endpointKey(providerId: String) = "endpoint_${providerId.trim()}"

    private companion object {
        const val PREFERENCES_NAME = "nexus_provider_preferences"
    }
}
