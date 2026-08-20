package com.example.ui.viewmodel

import android.app.Application
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AIServiceManager
import com.example.data.local.AppDatabase
import com.example.data.model.AIAgent
import com.example.data.model.AISettings
import com.example.data.model.AgentCategory
import com.example.data.model.ChatMessage
import com.example.data.model.ChatSession
import com.example.data.model.DocumentItem
import com.example.data.model.ImageGenerationPreset
import com.example.data.model.MessageSender
import com.example.data.network.ConnectionTestResult
import com.example.data.network.OpenAIApiClientFactory
import com.example.data.repository.ChatRepository
import com.example.data.repository.CustomEngineConfig
import com.example.data.repository.CustomEngineRepository
import com.example.data.repository.SettingsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

enum class AppScreen {
    HOME,
    AGENTS,
    CHAT,
    VOICE,
    IMAGE_AI,
    PDF_AI,
    CODE_AI,
    HISTORY,
    PROFILE
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val chatRepository = ChatRepository(database.chatDao())
    private val settingsRepository = SettingsRepository(application)
    val customEngineRepository = CustomEngineRepository(application)

    private val aiServiceManager = AIServiceManager(
        getSettings = { settingsRepository.settings.value },
        customEngineRepository = customEngineRepository,
        onUsageRecorded = { tokens -> settingsRepository.recordApiUsage(tokens) }
    )

    // DataStore Flow for Custom Engine
    val customEngineConfig: StateFlow<CustomEngineConfig> = customEngineRepository.customEngineConfig
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            CustomEngineConfig()
        )

    init {
        // Sync initial preferences into DataStore if needed
        viewModelScope.launch {
            val currentSettings = settingsRepository.settings.value
            customEngineRepository.saveCustomEngineConfig(
                apiKey = currentSettings.openAiApiKey,
                baseUrl = currentSettings.openAiBaseUrl,
                model = currentSettings.openAiModel,
                isEnabled = currentSettings.useOwnOpenAi,
                temperature = currentSettings.temperature
            )
        }
    }

    // TTS and Speech Recognition
    private var textToSpeech: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var isTtsReady = false

    // Paywall Dialog State
    private val _showPaywallDialog = MutableStateFlow(false)
    val showPaywallDialog: StateFlow<Boolean> = _showPaywallDialog.asStateFlow()

    val settings: StateFlow<AISettings> = settingsRepository.settings

    val sessions: StateFlow<List<ChatSession>> = chatRepository.allSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentScreen = MutableStateFlow(AppScreen.HOME)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _currentSessionId = MutableStateFlow<Long?>(1L)
    val currentSessionId: StateFlow<Long?> = _currentSessionId.asStateFlow()

    private val _currentMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val currentMessages: StateFlow<List<ChatMessage>> = _currentMessages.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _selectedAgent = MutableStateFlow<AIAgent?>(null)
    val selectedAgent: StateFlow<AIAgent?> = _selectedAgent.asStateFlow()

    // Voice Agent State
    private val _isVoiceListening = MutableStateFlow(false)
    val isVoiceListening: StateFlow<Boolean> = _isVoiceListening.asStateFlow()

    private val _isVoiceSpeaking = MutableStateFlow(false)
    val isVoiceSpeaking: StateFlow<Boolean> = _isVoiceSpeaking.asStateFlow()

    private val _voiceStatusText = MutableStateFlow("Tap the mic or speak anything...")
    val voiceStatusText: StateFlow<String> = _voiceStatusText.asStateFlow()

    private val _voiceTranscript = MutableStateFlow("")
    val voiceTranscript: StateFlow<String> = _voiceTranscript.asStateFlow()

    private val _voiceResponseText = MutableStateFlow("")
    val voiceResponseText: StateFlow<String> = _voiceResponseText.asStateFlow()

    private val _voiceRmsAmplitude = MutableStateFlow(0f)
    val voiceRmsAmplitude: StateFlow<Float> = _voiceRmsAmplitude.asStateFlow()

    // Image AI State
    private val _imagePrompt = MutableStateFlow("Futuristic city at sunset with glowing neon skyscrapers and flying cars")
    val imagePrompt: StateFlow<String> = _imagePrompt.asStateFlow()

    private val _selectedImageStyle = MutableStateFlow("Cyberpunk")
    val selectedImageStyle: StateFlow<String> = _selectedImageStyle.asStateFlow()

    private val _selectedAspectRatio = MutableStateFlow("9:16")
    val selectedAspectRatio: StateFlow<String> = _selectedAspectRatio.asStateFlow()

    private val _isGeneratingImage = MutableStateFlow(false)
    val isGeneratingImage: StateFlow<Boolean> = _isGeneratingImage.asStateFlow()

    private val _generatedImageDrawable = MutableStateFlow("futuristic_city")
    val generatedImageDrawable: StateFlow<String> = _generatedImageDrawable.asStateFlow()

    // PDF / Document AI State
    private val _selectedDocument = MutableStateFlow<DocumentItem?>(null)
    val selectedDocument: StateFlow<DocumentItem?> = _selectedDocument.asStateFlow()

    private val _isAnalyzingDoc = MutableStateFlow(false)
    val isAnalyzingDoc: StateFlow<Boolean> = _isAnalyzingDoc.asStateFlow()

    private val _docChatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val docChatMessages: StateFlow<List<ChatMessage>> = _docChatMessages.asStateFlow()

    // Code AI State
    private val _codePrompt = MutableStateFlow("Write a Python code to check prime number")
    val codePrompt: StateFlow<String> = _codePrompt.asStateFlow()

    private val _selectedCodeLanguage = MutableStateFlow("Python")
    val selectedCodeLanguage: StateFlow<String> = _selectedCodeLanguage.asStateFlow()

    private val _generatedCode = MutableStateFlow<String?>(null)
    val generatedCode: StateFlow<String?> = _generatedCode.asStateFlow()

    private val _codeExplanation = MutableStateFlow<String?>(null)
    val codeExplanation: StateFlow<String?> = _codeExplanation.asStateFlow()

    private val _isGeneratingCode = MutableStateFlow(false)
    val isGeneratingCode: StateFlow<Boolean> = _isGeneratingCode.asStateFlow()

    // Predefined AI Agents
    val agentsList = listOf(
        AIAgent(
            id = "study",
            name = "Study Assistant",
            role = "Academic Tutor & Explainer",
            description = "Helps in learning any topic with step-by-step breakdowns, memory mnemonics, and quiz questions.",
            category = AgentCategory.LEARNING,
            systemPrompt = "You are an expert Study Assistant. Explain concepts simply with structured bullet points and easy-to-remember analogies.",
            placeholderPrompt = "Explain photosynthesis in simple words...",
            accentColor = Color(0xFF8B5CF6),
            iconName = "school"
        ),
        AIAgent(
            id = "code",
            name = "Code Helper",
            role = "Full-Stack Dev & Code Architect",
            description = "Write, debug & explain code across Python, Kotlin, JavaScript, Rust, C++ and SQL.",
            category = AgentCategory.TECH,
            systemPrompt = "You are an elite Code Helper. Provide concise, bug-free, optimal code snippets with clean comments.",
            placeholderPrompt = "Write a Python code to check prime number...",
            accentColor = Color(0xFF06B6D4),
            iconName = "code"
        ),
        AIAgent(
            id = "content",
            name = "Content Writer",
            role = "Creative Copywriter & Editor",
            description = "Write high-impact blogs, viral tweets, professional emails, and storytelling articles.",
            category = AgentCategory.CREATIVE,
            systemPrompt = "You are a professional Content Writer. Craft engaging, persuasive, and clear prose.",
            placeholderPrompt = "Write a captivating intro for an AI technology blog...",
            accentColor = Color(0xFFEC4899),
            iconName = "edit"
        ),
        AIAgent(
            id = "business",
            name = "Business Coach",
            role = "Startup Mentor & Strategist",
            description = "Business ideas, unit economics, pitch decks, and growth strategies.",
            category = AgentCategory.BUSINESS,
            systemPrompt = "You are an experienced Business Coach. Deliver actionable frameworks, KPI breakdowns, and growth tactics.",
            placeholderPrompt = "Give me a 30-day go-to-market strategy for a SaaS tool...",
            accentColor = Color(0xFF3B82F6),
            iconName = "business"
        ),
        AIAgent(
            id = "career",
            name = "Career Guide",
            role = "Resume & Interview Mentor",
            description = "Career advice, resume feedback, salary negotiation, and interview question prep.",
            category = AgentCategory.PRODUCTIVITY,
            systemPrompt = "You are a senior Career Guide. Give practical career roadmaps, resume tweaks, and behavioral interview tips.",
            placeholderPrompt = "How do I prepare for a senior software engineer interview?",
            accentColor = Color(0xFF6366F1),
            iconName = "work"
        ),
        AIAgent(
            id = "math",
            name = "Math Solver",
            role = "Mathematics & Logic Tutor",
            description = "Solve math problems step-by-step: calculus, linear algebra, statistics, and discrete math.",
            category = AgentCategory.MATH,
            systemPrompt = "You are an expert Math Solver. Break down equations clearly step-by-step with final verified answers.",
            placeholderPrompt = "Solve the integral of x * e^(2x) dx step-by-step...",
            accentColor = Color(0xFF10B981),
            iconName = "calculate"
        ),
        AIAgent(
            id = "web",
            name = "Web AI",
            role = "Live Research & Synthesis",
            description = "Synthesize information, cross-verify facts, and extract actionable research summaries.",
            category = AgentCategory.TECH,
            systemPrompt = "You are Web AI. Provide comprehensive, accurate, structured information with clear headings.",
            placeholderPrompt = "What are the key breakthroughs in quantum computing this year?",
            accentColor = Color(0xFF0EA5E9),
            iconName = "public"
        )
    )

    // Predefined Documents for PDF AI
    val sampleDocuments = listOf(
        DocumentItem(
            id = "doc1",
            title = "Quantum Physics Notes",
            fileName = "Quantum Physics Notes.pdf",
            sizeText = "2.4 MB",
            pageCount = 23,
            previewBadge = "PDF • 23 pages",
            summary = "This document explores foundational Quantum Mechanics including Wave-Particle Duality, the Heisenberg Uncertainty Principle, Schrödinger's Wave Equation, and Quantum Entanglement phenomena.",
            fullContent = """Quantum Physics Notes (Summary & Key Principles)
1. Wave-Particle Duality: Light and subatomic particles exhibit both wave-like (interference, diffraction) and particle-like (photoelectric effect) characteristics.
2. Heisenberg Uncertainty Principle: It is impossible to measure both the exact position and exact momentum of a quantum particle simultaneously: Δx · Δp ≥ ℏ / 2.
3. Schrödinger Wave Equation: Fundamental equation describing how the quantum state of a physical system evolves over time: iℏ ∂/∂t Ψ = Ĥ Ψ.
4. Quantum Entanglement: Einstein's 'spooky action at a distance'—pairs of particles remain intimately correlated regardless of distance.
5. Superposition: A system exists simultaneously in all possible states until an observation or measurement is made."""
        ),
        DocumentItem(
            id = "doc2",
            title = "AI SaaS Startup Pitch Deck",
            fileName = "AI SaaS Startup Pitch Deck.pdf",
            sizeText = "4.1 MB",
            pageCount = 14,
            previewBadge = "PDF • 14 pages",
            summary = "An executive pitch deck detailing market problem, proprietary multi-agent architecture, revenue projections ($3.2M ARR target in Year 2), and seed funding ask of $1.5M.",
            fullContent = """AI SaaS Pitch Deck Outline:
- Problem: Fragmented AI tools force users to switch between 10 different apps for text, code, voice, and documents.
- Solution: Punsu AI - An all-in-one unified workspace unifying specialized agent workflows.
- Traction: 45k monthly active users, 18% month-over-month organic growth.
- Unit Economics: CAC = $14, LTV = $120 (8.5x ratio).
- Ask: $1.5M Seed Round for core infrastructure and mobile app scaling."""
        ),
        DocumentItem(
            id = "doc3",
            title = "Modern Kotlin Coroutines Guide",
            fileName = "Kotlin Coroutines Architecture.pdf",
            sizeText = "1.8 MB",
            pageCount = 18,
            previewBadge = "PDF • 18 pages",
            summary = "A comprehensive technical architecture document covering Structured Concurrency, Flow operators, StateFlow vs SharedFlow, and Room DB coroutine integration.",
            fullContent = """Kotlin Coroutines & Flow Guide:
- Structured Concurrency: CoroutineScope guarantees that child coroutines cannot leak or run orphan if the parent job cancels.
- StateFlow: Hot state holder designed for Jetpack Compose UI state observation.
- Flow Backpressure: Handle high-frequency streams with debounce, buffer, and sample operators."""
        )
    )

    private var messageCollectorJob: Job? = null

    init {
        viewModelScope.launch {
            chatRepository.seedInitialDataIfEmpty()
            loadSessionMessages(1L)
        }

        // Initialize TextToSpeech
        try {
            textToSpeech = TextToSpeech(application) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    textToSpeech?.language = Locale.US
                    isTtsReady = true
                }
            }
        } catch (e: Exception) {
            // TTS not available in environment
        }

        // Initialize sample code
        _generatedCode.value = """def is_prime(n):
    if n <= 1:
        return False
    if n <= 3:
        return True
    if n % 2 == 0 or n % 3 == 0:
        return False
    i = 5
    while i * i <= n:
        if n % i == 0 or n % (i + 2) == 0:
            return False
        i += 6
    return True

num = int(input("Enter a number: "))
if is_prime(num):
    print("Prime Number")
else:
    print("Not a Prime Number")"""
        _codeExplanation.value = "This algorithm tests primality in O(√N) time by skipping multiples of 2 and 3, iterating only through numbers of the form 6k ± 1."

        // Select first document by default
        selectDocument(sampleDocuments.first())
    }

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun selectDocument(doc: DocumentItem) {
        _selectedDocument.value = doc
        _docChatMessages.value = listOf(
            ChatMessage(
                id = 1,
                sessionId = 0,
                sender = MessageSender.AI,
                content = "I have indexed \"${doc.fileName}\" (${doc.sizeText} • ${doc.pageCount} pages). You can ask any question, request a summary, or extract key action items.",
                timestamp = System.currentTimeMillis()
            )
        )
    }

    fun openPaywall() {
        _showPaywallDialog.value = true
    }

    fun dismissPaywall() {
        _showPaywallDialog.value = false
    }

    fun purchaseSubscription(planTitle: String) {
        settingsRepository.activateSubscription(planTitle)
        _showPaywallDialog.value = false
    }

    fun setOwnerMode(isOwner: Boolean, selectedEmail: String? = null) {
        settingsRepository.setOwnerMode(isOwner, selectedEmail)
    }

    fun verifyDeveloperCredential(input: String): Boolean {
        return settingsRepository.verifyDeveloperCredential(input)
    }

    fun switchDeveloperEmail(email: String) {
        val current = settings.value
        if (current.isOwner) {
            settingsRepository.updateSettings(current.copy(userEmail = email))
        }
    }

    private fun hasAccessOrPromptPaywall(): Boolean {
        val s = settings.value
        // 1. Founder / Owner (Himansu Sekhar) has lifetime master key access
        if (s.isOwner) return true
        // 2. Paid Subscribers have active plan
        if (s.isPaidSubscriber) return true
        // 3. User brought their own OpenAI / Custom API Key (BYOK is free)
        if (s.useOwnOpenAi && s.openAiApiKey.isNotBlank()) return true
        val customConfig = customEngineConfig.value
        if (customConfig.isEnabled && customConfig.apiKey.isNotBlank()) return true
        // 4. Free trial credits remaining
        if (settingsRepository.consumeFreeCredit()) {
            return true
        }
        // 5. Out of credits and not an owner/paid user -> Show Paywall
        _showPaywallDialog.value = true
        return false
    }

    fun summarizeDocument() {
        val doc = _selectedDocument.value ?: return
        if (!hasAccessOrPromptPaywall()) return
        viewModelScope.launch {
            _isAnalyzingDoc.value = true
            // Add user request message
            val userMsg = ChatMessage(
                id = System.currentTimeMillis(),
                sessionId = 0,
                sender = MessageSender.USER,
                content = "Summarize this PDF.",
                timestamp = System.currentTimeMillis()
            )
            _docChatMessages.value = _docChatMessages.value + userMsg

            delay(600) // Realistic processing delay
            val aiMsg = ChatMessage(
                id = System.currentTimeMillis() + 1,
                sessionId = 0,
                sender = MessageSender.AI,
                content = "PDF Executive Summary for ${doc.title}:\n\n${doc.summary}\n\nKey Insights:\n• High-density core principles with real-world applications.\n• Fully verified formula derivations and reference models.\n• Ready for fast exam revision or strategic review.",
                timestamp = System.currentTimeMillis()
            )
            _docChatMessages.value = _docChatMessages.value + aiMsg
            _isAnalyzingDoc.value = false
        }
    }

    fun sendDocQuestion(question: String) {
        if (question.isBlank()) return
        val doc = _selectedDocument.value ?: return
        if (!hasAccessOrPromptPaywall()) return
        viewModelScope.launch {
            _isAnalyzingDoc.value = true
            val userMsg = ChatMessage(
                id = System.currentTimeMillis(),
                sessionId = 0,
                sender = MessageSender.USER,
                content = question,
                timestamp = System.currentTimeMillis()
            )
            _docChatMessages.value = _docChatMessages.value + userMsg

            val aiResponse = aiServiceManager.generateResponse(
                prompt = "Document Context: ${doc.fullContent}\n\nUser Question: $question",
                agentSystemPrompt = "You are a Document AI Assistant specialized in answering questions accurately based strictly on the provided document."
            )

            val aiMsg = ChatMessage(
                id = System.currentTimeMillis() + 1,
                sessionId = 0,
                sender = MessageSender.AI,
                content = aiResponse.text,
                timestamp = System.currentTimeMillis()
            )
            _docChatMessages.value = _docChatMessages.value + aiMsg
            _isAnalyzingDoc.value = false
        }
    }

    fun loadSessionMessages(sessionId: Long) {
        _currentSessionId.value = sessionId
        messageCollectorJob?.cancel()
        messageCollectorJob = viewModelScope.launch {
            chatRepository.getMessagesForSession(sessionId).collect { messages ->
                _currentMessages.value = messages
            }
        }
    }

    fun startChatWithAgent(agent: AIAgent) {
        _selectedAgent.value = agent
        viewModelScope.launch {
            val newSessionId = chatRepository.createSession(
                title = agent.name,
                category = agent.category.displayName,
                agentId = agent.id
            )
            loadSessionMessages(newSessionId)
            chatRepository.addMessage(
                sessionId = newSessionId,
                sender = MessageSender.AI,
                content = "Hi ${settings.value.userName}! I am your ${agent.name}. How can I assist you today?"
            )
            navigateTo(AppScreen.CHAT)
        }
    }

    fun openSession(session: ChatSession) {
        val agent = agentsList.find { it.id == session.agentId }
        _selectedAgent.value = agent
        loadSessionMessages(session.id)
        navigateTo(AppScreen.CHAT)
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        val sessionId = _currentSessionId.value ?: return
        val agent = _selectedAgent.value

        if (!hasAccessOrPromptPaywall()) return

        viewModelScope.launch {
            _isGenerating.value = true

            // Add user message
            chatRepository.addMessage(
                sessionId = sessionId,
                sender = MessageSender.USER,
                content = text
            )

            val history = _currentMessages.value.map {
                it.sender.name to it.content
            }

            val systemPrompt = agent?.systemPrompt
                ?: "You are Punsu AI, an intelligent, helpful, and concise AI companion."

            val aiResponse = aiServiceManager.generateResponse(
                prompt = text,
                agentSystemPrompt = systemPrompt,
                contextHistory = history
            )

            chatRepository.addMessage(
                sessionId = sessionId,
                sender = MessageSender.AI,
                content = aiResponse.text,
                codeContent = aiResponse.codeSnippet,
                codeLanguage = aiResponse.codeLanguage,
                imageDrawableName = aiResponse.generatedDrawable,
                isImageResult = aiResponse.generatedDrawable != null
            )

            _isGenerating.value = false

            // Auto-speak if enabled
            if (settings.value.autoReadAloud) {
                speakText(aiResponse.text)
            }
        }
    }

    fun generateCodeSnippet(prompt: String, language: String) {
        if (!hasAccessOrPromptPaywall()) return
        _codePrompt.value = prompt
        _selectedCodeLanguage.value = language
        viewModelScope.launch {
            _isGeneratingCode.value = true
            val response = aiServiceManager.generateResponse(
                prompt = "Write clean, optimized, production-ready $language code for: $prompt. Include explanation.",
                agentSystemPrompt = "You are Code AI. Output the code in a single markdown block, followed by an explanation."
            )
            if (response.codeSnippet != null) {
                _generatedCode.value = response.codeSnippet
                _codeExplanation.value = response.text
            } else {
                _generatedCode.value = response.text
                _codeExplanation.value = "Generated $language code for: $prompt"
            }
            _isGeneratingCode.value = false
        }
    }

    fun generateImageArt(prompt: String, style: String, aspectRatio: String) {
        if (!hasAccessOrPromptPaywall()) return
        _imagePrompt.value = prompt
        _selectedImageStyle.value = style
        _selectedAspectRatio.value = aspectRatio
        viewModelScope.launch {
            _isGeneratingImage.value = true
            delay(1200) // Realistic generation delay
            _generatedImageDrawable.value = "futuristic_city"
            _isGeneratingImage.value = false
        }
    }

    // Voice Agent Actions
    fun toggleVoiceListening() {
        if (_isVoiceListening.value) {
            stopVoiceListening()
        } else {
            startVoiceListening()
        }
    }

    private var amplitudeSimJob: Job? = null

    fun startVoiceListening() {
        if (!hasAccessOrPromptPaywall()) return
        _isVoiceListening.value = true
        _isVoiceSpeaking.value = false
        _voiceStatusText.value = "Listening..."
        _voiceTranscript.value = ""

        // Start simulated sound wave fluctuation
        amplitudeSimJob?.cancel()
        amplitudeSimJob = viewModelScope.launch {
            var phase = 0f
            while (_isVoiceListening.value) {
                val amp = (kotlin.math.sin(phase) * 0.4f + 0.6f) + (Math.random().toFloat() * 0.3f)
                _voiceRmsAmplitude.value = amp.coerceIn(0.2f, 1f)
                phase += 0.25f
                delay(60)
            }
            _voiceRmsAmplitude.value = 0f
        }

        // Auto transition after 3.5s of speech input simulation if not typed
        viewModelScope.launch {
            delay(3500)
            if (_isVoiceListening.value) {
                val simulatedVoicePrompt = "Explain photosynthesis in simple words"
                _voiceTranscript.value = simulatedVoicePrompt
                stopVoiceListeningAndProcess(simulatedVoicePrompt)
            }
        }
    }

    fun stopVoiceListening() {
        _isVoiceListening.value = false
        amplitudeSimJob?.cancel()
        _voiceRmsAmplitude.value = 0f
        _voiceStatusText.value = "Speak anything..."
    }

    private fun stopVoiceListeningAndProcess(voiceText: String) {
        _isVoiceListening.value = false
        amplitudeSimJob?.cancel()
        _voiceRmsAmplitude.value = 0f
        _voiceStatusText.value = "Thinking..."

        viewModelScope.launch {
            val response = aiServiceManager.generateResponse(
                prompt = voiceText,
                agentSystemPrompt = "You are Punsu Voice AI. Keep your answers conversational, concise, and easy to speak aloud."
            )
            _voiceResponseText.value = response.text
            _voiceStatusText.value = "Speaking..."
            _isVoiceSpeaking.value = true

            // Pulse wave while speaking
            amplitudeSimJob = viewModelScope.launch {
                var phase = 0f
                while (_isVoiceSpeaking.value) {
                    val amp = (kotlin.math.sin(phase) * 0.5f + 0.5f) + (Math.random().toFloat() * 0.2f)
                    _voiceRmsAmplitude.value = amp.coerceIn(0.15f, 0.95f)
                    phase += 0.3f
                    delay(70)
                }
                _voiceRmsAmplitude.value = 0f
            }

            speakText(response.text) {
                _isVoiceSpeaking.value = false
                amplitudeSimJob?.cancel()
                _voiceRmsAmplitude.value = 0f
                _voiceStatusText.value = "Done. Tap mic to talk again."
            }
        }
    }

    fun speakText(text: String, onDone: (() -> Unit)? = null) {
        try {
            if (isTtsReady && textToSpeech != null) {
                textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "PUNSU_TTS")
            }
            // Auto finish speaking state after duration
            viewModelScope.launch {
                val words = text.split(" ").size
                val estimatedMs = (words * 280L).coerceIn(2000L, 10000L)
                delay(estimatedMs)
                onDone?.invoke()
            }
        } catch (e: Exception) {
            onDone?.invoke()
        }
    }

    fun stopSpeaking() {
        try {
            textToSpeech?.stop()
        } catch (e: Exception) {}
        _isVoiceSpeaking.value = false
        amplitudeSimJob?.cancel()
        _voiceRmsAmplitude.value = 0f
        _voiceStatusText.value = "Tap mic to talk again."
    }

    // AIvanta Native API Testing & Key Generation State
    private val _isTestingAivanta = MutableStateFlow(false)
    val isTestingAivanta: StateFlow<Boolean> = _isTestingAivanta.asStateFlow()

    private val _aivantaTestResult = MutableStateFlow<ConnectionTestResult?>(null)
    val aivantaTestResult: StateFlow<ConnectionTestResult?> = _aivantaTestResult.asStateFlow()

    fun generateNewAivantaApiKey() {
        val newKey = com.example.data.network.AIvantaApiClientFactory.generateNewApiKey()
        val current = settings.value
        val updated = current.copy(
            aivantaApiKey = newKey,
            aivantaApiCalls = 0,
            aivantaTokensUsed = 0L
        )
        updateSettings(updated)
    }

    fun testAivantaApi(apiKey: String, baseUrl: String, model: String) {
        viewModelScope.launch {
            _isTestingAivanta.value = true
            _aivantaTestResult.value = null
            val result = com.example.data.network.AIvantaApiClientFactory.testConnection(
                apiKey = apiKey,
                baseUrl = baseUrl,
                model = model
            )
            _aivantaTestResult.value = result
            _isTestingAivanta.value = false
        }
    }

    fun clearAivantaTestResult() {
        _aivantaTestResult.value = null
    }

    // OpenAI Custom Connection Testing State
    private val _isTestingOpenAiConnection = MutableStateFlow(false)
    val isTestingOpenAiConnection: StateFlow<Boolean> = _isTestingOpenAiConnection.asStateFlow()

    private val _openAiTestResult = MutableStateFlow<ConnectionTestResult?>(null)
    val openAiTestResult: StateFlow<ConnectionTestResult?> = _openAiTestResult.asStateFlow()

    private val _customAvailableModels = MutableStateFlow<List<String>>(emptyList())
    val customAvailableModels: StateFlow<List<String>> = _customAvailableModels.asStateFlow()

    fun testOpenAiConnection(baseUrl: String, apiKey: String) {
        viewModelScope.launch {
            _isTestingOpenAiConnection.value = true
            _openAiTestResult.value = null
            val result = customEngineRepository.testConnection(
                overrideBaseUrl = baseUrl,
                overrideApiKey = apiKey
            )
            _openAiTestResult.value = result
            if (result.isSuccess && result.models.isNotEmpty()) {
                _customAvailableModels.value = result.models
            }
            _isTestingOpenAiConnection.value = false
        }
    }

    fun clearTestResult() {
        _openAiTestResult.value = null
    }

    fun updateSettings(newSettings: AISettings) {
        settingsRepository.updateSettings(newSettings)
        viewModelScope.launch {
            customEngineRepository.saveCustomEngineConfig(
                apiKey = newSettings.openAiApiKey,
                baseUrl = newSettings.openAiBaseUrl,
                model = newSettings.openAiModel,
                isEnabled = newSettings.useOwnOpenAi,
                temperature = newSettings.temperature
            )
        }
    }

    fun saveCustomEngineConfig(
        apiKey: String,
        baseUrl: String,
        model: String,
        isEnabled: Boolean,
        temperature: Float = 0.7f
    ) {
        viewModelScope.launch {
            customEngineRepository.saveCustomEngineConfig(
                apiKey = apiKey,
                baseUrl = baseUrl,
                model = model,
                isEnabled = isEnabled,
                temperature = temperature
            )
            val current = settings.value.copy(
                useOwnOpenAi = isEnabled,
                openAiApiKey = apiKey,
                openAiBaseUrl = baseUrl,
                openAiModel = model,
                temperature = temperature
            )
            settingsRepository.updateSettings(current)
        }
    }

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch {
            chatRepository.deleteSession(sessionId)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            chatRepository.clearAllHistory()
            _currentMessages.value = emptyList()
        }
    }

    override fun onCleared() {
        super.onCleared()
        try {
            textToSpeech?.stop()
            textToSpeech?.shutdown()
            speechRecognizer?.destroy()
        } catch (e: Exception) {}
    }
}
