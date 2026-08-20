package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class MessageSender {
    USER,
    AI,
    SYSTEM
}

data class ChatMessage(
    val id: Long = 0,
    val sessionId: Long = 0,
    val sender: MessageSender = MessageSender.USER,
    val content: String = "",
    val codeContent: String? = null,
    val codeLanguage: String? = null,
    val imageDrawableName: String? = null,
    val isImageResult: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

data class ChatSession(
    val id: Long = 0,
    val title: String,
    val category: String = "General",
    val agentId: String = "chat",
    val lastMessage: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class AIAgent(
    val id: String,
    val name: String,
    val role: String,
    val description: String,
    val category: AgentCategory,
    val systemPrompt: String,
    val placeholderPrompt: String,
    val accentColor: Color,
    val iconName: String
)

enum class AgentCategory(val displayName: String) {
    ALL("All"),
    PRODUCTIVITY("Productivity"),
    LEARNING("Learning"),
    BUSINESS("Business"),
    TECH("Tech"),
    CREATIVE("Creative"),
    MATH("Math")
}

data class AISettings(
    val aivantaApiKey: String = "aiv_live_9f83a1b07c29e4d5882a46",
    val aivantaApiBaseUrl: String = "https://api.aivanta.ai/v1/",
    val aivantaModel: String = "aivanta-4o-ultra",
    val aivantaTier: String = "Founder VIP (Master Key)",
    val aivantaTokensUsed: Long = 18450L,
    val aivantaTotalTokens: Long = 1000000L,
    val aivantaApiCalls: Int = 42,
    val useAivantaKey: Boolean = true,
    val useOwnOpenAi: Boolean = false,
    val openAiApiKey: String = "",
    val openAiBaseUrl: String = "https://api.openai.com/v1/",
    val openAiModel: String = "gpt-4o-mini",
    val geminiModel: String = "gemini-3.5-flash",
    val userName: String = "Himansu Sekhar Behera",
    val userEmail: String = "himansusekharbehera637@gmail.com",
    val userPhone: String = "+91 8984738530",
    val organization: String = "Punsu Digital Hub",
    val isOwner: Boolean = true,
    val isPaidSubscriber: Boolean = true,
    val subscriptionPlan: String = "Founder & Lead Developer (100% Free Master Access)",
    val freeCreditsRemaining: Int = 5,
    val maxFreeCredits: Int = 5,
    val temperature: Float = 0.7f,
    val autoReadAloud: Boolean = false
)

data class DocumentItem(
    val id: String,
    val title: String,
    val fileName: String,
    val sizeText: String,
    val pageCount: Int,
    val previewBadge: String,
    val summary: String,
    val fullContent: String
)

data class ImageGenerationPreset(
    val id: String,
    val title: String,
    val prompt: String,
    val style: String,
    val drawableName: String,
    val aspectRatio: String
)
