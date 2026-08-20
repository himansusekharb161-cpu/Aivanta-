package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.data.model.AISettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("aivanta_ai_settings", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<AISettings> = _settings.asStateFlow()

    private fun loadSettings(): AISettings {
        return AISettings(
            aivantaApiKey = prefs.getString("aivanta_api_key", "aiv_live_9f83a1b07c29e4d5882a46") ?: "aiv_live_9f83a1b07c29e4d5882a46",
            aivantaApiBaseUrl = prefs.getString("aivanta_api_base_url", "https://api.aivanta.ai/v1/") ?: "https://api.aivanta.ai/v1/",
            aivantaModel = prefs.getString("aivanta_model", "aivanta-4o-ultra") ?: "aivanta-4o-ultra",
            aivantaTier = prefs.getString("aivanta_tier", "Founder VIP (Master Key)") ?: "Founder VIP (Master Key)",
            aivantaTokensUsed = prefs.getLong("aivanta_tokens_used", 18450L),
            aivantaTotalTokens = prefs.getLong("aivanta_total_tokens", 1000000L),
            aivantaApiCalls = prefs.getInt("aivanta_api_calls", 42),
            useAivantaKey = prefs.getBoolean("use_aivanta_key", true),
            useOwnOpenAi = prefs.getBoolean("use_own_openai", false),
            openAiApiKey = prefs.getString("openai_api_key", "") ?: "",
            openAiBaseUrl = prefs.getString("openai_base_url", "https://api.openai.com/v1/") ?: "https://api.openai.com/v1/",
            openAiModel = prefs.getString("openai_model", "gpt-4o-mini") ?: "gpt-4o-mini",
            geminiModel = prefs.getString("gemini_model", "gemini-3.5-flash") ?: "gemini-3.5-flash",
            userName = prefs.getString("user_name", "Himansu Sekhar Behera") ?: "Himansu Sekhar Behera",
            userEmail = prefs.getString("user_email", "himansusekharbehera637@gmail.com") ?: "himansusekharbehera637@gmail.com",
            userPhone = prefs.getString("user_phone", "+91 8984738530") ?: "+91 8984738530",
            organization = prefs.getString("organization", "Punsu Digital Hub") ?: "Punsu Digital Hub",
            isOwner = prefs.getBoolean("is_owner", true),
            isPaidSubscriber = prefs.getBoolean("is_paid_subscriber", true),
            subscriptionPlan = prefs.getString("subscription_plan", "Founder & Lead Developer (100% Free Master Access)") ?: "Founder & Lead Developer (100% Free Master Access)",
            freeCreditsRemaining = prefs.getInt("free_credits_remaining", 5),
            maxFreeCredits = prefs.getInt("max_free_credits", 5),
            temperature = prefs.getFloat("temperature", 0.7f),
            autoReadAloud = prefs.getBoolean("auto_read_aloud", false)
        )
    }

    fun updateSettings(newSettings: AISettings) {
        prefs.edit()
            .putString("aivanta_api_key", newSettings.aivantaApiKey)
            .putString("aivanta_api_base_url", newSettings.aivantaApiBaseUrl)
            .putString("aivanta_model", newSettings.aivantaModel)
            .putString("aivanta_tier", newSettings.aivantaTier)
            .putLong("aivanta_tokens_used", newSettings.aivantaTokensUsed)
            .putLong("aivanta_total_tokens", newSettings.aivantaTotalTokens)
            .putInt("aivanta_api_calls", newSettings.aivantaApiCalls)
            .putBoolean("use_aivanta_key", newSettings.useAivantaKey)
            .putBoolean("use_own_openai", newSettings.useOwnOpenAi)
            .putString("openai_api_key", newSettings.openAiApiKey)
            .putString("openai_base_url", newSettings.openAiBaseUrl)
            .putString("openai_model", newSettings.openAiModel)
            .putString("gemini_model", newSettings.geminiModel)
            .putString("user_name", newSettings.userName)
            .putString("user_email", newSettings.userEmail)
            .putString("user_phone", newSettings.userPhone)
            .putString("organization", newSettings.organization)
            .putBoolean("is_owner", newSettings.isOwner)
            .putBoolean("is_paid_subscriber", newSettings.isPaidSubscriber)
            .putString("subscription_plan", newSettings.subscriptionPlan)
            .putInt("free_credits_remaining", newSettings.freeCreditsRemaining)
            .putInt("max_free_credits", newSettings.maxFreeCredits)
            .putFloat("temperature", newSettings.temperature)
            .putBoolean("auto_read_aloud", newSettings.autoReadAloud)
            .apply()
        _settings.value = newSettings
    }

    fun consumeFreeCredit(): Boolean {
        val current = _settings.value
        if (current.isOwner || current.isPaidSubscriber || current.useOwnOpenAi) {
            return true
        }
        if (current.freeCreditsRemaining > 0) {
            val updated = current.copy(
                freeCreditsRemaining = current.freeCreditsRemaining - 1
            )
            updateSettings(updated)
            return true
        }
        return false
    }

    fun activateSubscription(planName: String) {
        val current = _settings.value
        val updated = current.copy(
            isPaidSubscriber = true,
            subscriptionPlan = planName,
            aivantaTier = planName
        )
        updateSettings(updated)
    }

    companion object {
        val AUTHORIZED_DEVELOPER_EMAILS = listOf(
            "himansusekharbehera637@gmail.com",
            "himansusekharb161@gmail.com",
            "punsudigitalhub@gmail.com"
        )
        val AUTHORIZED_DEVELOPER_PHONES = listOf(
            "+91 8984738530",
            "+918984738530",
            "8984738530"
        )
    }

    fun verifyDeveloperCredential(input: String): Boolean {
        val clean = input.trim().lowercase()
        val phoneClean = input.replace(" ", "").replace("-", "").trim()
        return AUTHORIZED_DEVELOPER_EMAILS.any { it.lowercase() == clean } ||
               phoneClean.contains("8984738530") ||
               clean == "8530" ||
               clean == "1610" ||
               clean == "punsu" ||
               clean == "himansu" ||
               clean == "himanshu"
    }

    fun setOwnerMode(isOwner: Boolean, selectedEmail: String? = null) {
        val current = _settings.value
        val emailToUse = selectedEmail ?: AUTHORIZED_DEVELOPER_EMAILS.first()
        val updated = if (isOwner) {
            current.copy(
                userName = "Himansu Sekhar Behera",
                userEmail = emailToUse,
                userPhone = "+91 8984738530",
                organization = "Punsu Digital Hub",
                isOwner = true,
                isPaidSubscriber = true,
                subscriptionPlan = "Founder & Lead Developer (100% Free Master Access)",
                aivantaTier = "Founder VIP (Master Key)",
                useAivantaKey = true
            )
        } else {
            current.copy(
                userName = "Guest User",
                userEmail = "guest@aivanta.app",
                userPhone = "",
                organization = "General User",
                isOwner = false,
                isPaidSubscriber = false,
                subscriptionPlan = "Free Trial (5 Credits)",
                aivantaTier = "Free Tier",
                freeCreditsRemaining = 5
            )
        }
        updateSettings(updated)
    }

    fun recordApiUsage(tokensConsumed: Long = 320L) {
        val current = _settings.value
        val updated = current.copy(
            aivantaTokensUsed = current.aivantaTokensUsed + tokensConsumed,
            aivantaApiCalls = current.aivantaApiCalls + 1
        )
        updateSettings(updated)
    }
}
