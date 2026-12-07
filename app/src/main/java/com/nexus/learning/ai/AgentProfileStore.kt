package com.nexus.learning.ai

import android.content.Context

/**
 * Stores non-secret chat presentation preferences.
 * Avatar images are copied into app-private storage by MainActivity.
 */
class AgentProfileStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        "nexus_agent_profile",
        Context.MODE_PRIVATE
    )

    var userName: String
        get() = preferences.getString("user_name", "我") ?: "我"
        set(value) { preferences.edit().putString("user_name", value.trim().ifBlank { "我" }).apply() }

    var agentName: String
        get() = preferences.getString("agent_name", "NEXUS 助手") ?: "NEXUS 助手"
        set(value) { preferences.edit().putString("agent_name", value.trim().ifBlank { "NEXUS 助手" }).apply() }

    var userAvatarPath: String
        get() = preferences.getString("user_avatar_path", "").orEmpty()
        set(value) { preferences.edit().putString("user_avatar_path", value).apply() }

    var agentAvatarPath: String
        get() = preferences.getString("agent_avatar_path", "").orEmpty()
        set(value) { preferences.edit().putString("agent_avatar_path", value).apply() }

    var userAvatarEmoji: String
        get() = preferences.getString("user_avatar_emoji", "🌙") ?: "🌙"
        set(value) { preferences.edit().putString("user_avatar_emoji", value).apply() }

    var agentAvatarEmoji: String
        get() = preferences.getString("agent_avatar_emoji", "✦") ?: "✦"
        set(value) { preferences.edit().putString("agent_avatar_emoji", value).apply() }

    var selectedProviderId: String
        get() = preferences.getString("selected_provider_id", "") .orEmpty()
        set(value) { preferences.edit().putString("selected_provider_id", value).apply() }
}
