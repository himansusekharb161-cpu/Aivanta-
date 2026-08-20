package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.network.ConnectionTestResult
import com.example.data.network.CustomEngineApiService
import com.example.data.network.OpenAIChatMessage
import com.example.data.network.OpenAIChatRequest
import com.example.data.network.OpenAIChatResponse
import com.example.data.network.OpenAIImageRequest
import com.example.data.network.OpenAIImageResponse
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

// Top-level Context extension property for DataStore singleton
val Context.customEngineDataStore: DataStore<Preferences> by preferencesDataStore(name = "custom_engine_settings")

/**
 * Data class representing the Custom Engine settings stored in Jetpack DataStore.
 */
data class CustomEngineConfig(
    val apiKey: String = "",
    val baseUrl: String = "https://api.openai.com/v1/",
    val model: String = "gpt-4o-mini",
    val isEnabled: Boolean = false,
    val temperature: Float = 0.7f,
    val maxTokens: Int = 1500
)

/**
 * Repository class that dynamically pulls user-provided API key and base URL from
 * Jetpack DataStore for all Custom Engine network requests.
 */
class CustomEngineRepository(
    private val dataStore: DataStore<Preferences>
) {

    constructor(context: Context) : this(context.applicationContext.customEngineDataStore)

    companion object {
        val KEY_API_KEY = stringPreferencesKey("custom_engine_api_key")
        val KEY_BASE_URL = stringPreferencesKey("custom_engine_base_url")
        val KEY_MODEL = stringPreferencesKey("custom_engine_model")
        val KEY_IS_ENABLED = booleanPreferencesKey("custom_engine_is_enabled")
        val KEY_TEMPERATURE = floatPreferencesKey("custom_engine_temperature")
        val KEY_MAX_TOKENS = intPreferencesKey("custom_engine_max_tokens")

        const val DEFAULT_BASE_URL = "https://api.openai.com/v1/"
        const val DEFAULT_MODEL = "gpt-4o-mini"
        const val DEFAULT_TEMPERATURE = 0.7f
        const val DEFAULT_MAX_TOKENS = 1500
    }

    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    // Cache of Retrofit service instances keyed by sanitized baseUrl
    private val serviceCache = ConcurrentHashMap<String, CustomEngineApiService>()

    /**
     * Flow that emits the latest CustomEngineConfig whenever DataStore preferences change.
     */
    val customEngineConfig: Flow<CustomEngineConfig> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            CustomEngineConfig(
                apiKey = preferences[KEY_API_KEY] ?: "",
                baseUrl = preferences[KEY_BASE_URL] ?: DEFAULT_BASE_URL,
                model = preferences[KEY_MODEL] ?: DEFAULT_MODEL,
                isEnabled = preferences[KEY_IS_ENABLED] ?: false,
                temperature = preferences[KEY_TEMPERATURE] ?: DEFAULT_TEMPERATURE,
                maxTokens = preferences[KEY_MAX_TOKENS] ?: DEFAULT_MAX_TOKENS
            )
        }

    /**
     * Reads the current snapshot of CustomEngineConfig from DataStore.
     */
    suspend fun getCustomEngineConfig(): CustomEngineConfig = withContext(Dispatchers.IO) {
        customEngineConfig.first()
    }

    /**
     * Saves or updates the Custom Engine settings in DataStore.
     */
    suspend fun saveCustomEngineConfig(
        apiKey: String,
        baseUrl: String,
        model: String,
        isEnabled: Boolean,
        temperature: Float = DEFAULT_TEMPERATURE,
        maxTokens: Int = DEFAULT_MAX_TOKENS
    ) = withContext(Dispatchers.IO) {
        dataStore.edit { preferences ->
            preferences[KEY_API_KEY] = apiKey.trim()
            preferences[KEY_BASE_URL] = sanitizeBaseUrl(baseUrl)
            preferences[KEY_MODEL] = model.trim().ifBlank { DEFAULT_MODEL }
            preferences[KEY_IS_ENABLED] = isEnabled
            preferences[KEY_TEMPERATURE] = temperature
            preferences[KEY_MAX_TOKENS] = maxTokens
        }
    }

    /**
     * Updates the API key in DataStore.
     */
    suspend fun updateApiKey(apiKey: String) = withContext(Dispatchers.IO) {
        dataStore.edit { preferences ->
            preferences[KEY_API_KEY] = apiKey.trim()
        }
    }

    /**
     * Updates the Base URL in DataStore.
     */
    suspend fun updateBaseUrl(baseUrl: String) = withContext(Dispatchers.IO) {
        val sanitized = sanitizeBaseUrl(baseUrl)
        dataStore.edit { preferences ->
            preferences[KEY_BASE_URL] = sanitized
        }
    }

    /**
     * Updates the Model in DataStore.
     */
    suspend fun updateModel(model: String) = withContext(Dispatchers.IO) {
        dataStore.edit { preferences ->
            preferences[KEY_MODEL] = model.trim().ifBlank { DEFAULT_MODEL }
        }
    }

    /**
     * Updates the enabled state in DataStore.
     */
    suspend fun setEnabled(isEnabled: Boolean) = withContext(Dispatchers.IO) {
        dataStore.edit { preferences ->
            preferences[KEY_IS_ENABLED] = isEnabled
        }
    }

    /**
     * Updates the temperature in DataStore.
     */
    suspend fun updateTemperature(temperature: Float) = withContext(Dispatchers.IO) {
        dataStore.edit { preferences ->
            preferences[KEY_TEMPERATURE] = temperature
        }
    }

    /**
     * Sanitizes and normalizes the Base URL.
     */
    fun sanitizeBaseUrl(url: String): String {
        var clean = url.trim()
        if (clean.isBlank()) {
            return DEFAULT_BASE_URL
        }
        if (!clean.startsWith("http://") && !clean.startsWith("https://")) {
            clean = "https://$clean"
        }
        if (!clean.endsWith("/")) {
            clean = "$clean/"
        }
        return clean
    }

    /**
     * Dynamically creates or retrieves a Retrofit [CustomEngineApiService] configured with
     * an OkHttp interceptor that dynamically reads the latest API key from DataStore.
     */
    fun getDynamicService(overrideBaseUrl: String? = null): CustomEngineApiService {
        val baseUrl = sanitizeBaseUrl(overrideBaseUrl ?: runBlocking(Dispatchers.IO) {
            getCustomEngineConfig().baseUrl
        })

        return serviceCache.computeIfAbsent(baseUrl) { url ->
            createRetrofitService(url)
        }
    }

    /**
     * Builds a new [CustomEngineApiService] instance for a specific base URL.
     * The OkHttp client uses an interceptor that dynamically fetches the current API key from DataStore.
     */
    private fun createRetrofitService(baseUrl: String): CustomEngineApiService {
        val authInterceptor = Interceptor { chain ->
            // Pull the latest user-provided API key from DataStore dynamically
            val currentApiKey = runBlocking(Dispatchers.IO) {
                getCustomEngineConfig().apiKey
            }.trim()

            val originalRequest = chain.request()
            val requestBuilder = originalRequest.newBuilder()
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .header("User-Agent", "AIvanta-CustomEngine/1.0")

            if (currentApiKey.isNotEmpty()) {
                requestBuilder.header("Authorization", "Bearer $currentApiKey")
            }

            // Headers for OpenRouter, DeepSeek, and custom proxy gateways
            requestBuilder.header("HTTP-Referer", "https://aivanta.ai")
            requestBuilder.header("X-Title", "AIvanta Custom Engine")

            chain.proceed(requestBuilder.build())
        }

        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(45, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(45, TimeUnit.SECONDS)
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(CustomEngineApiService::class.java)
    }

    /**
     * Sends a chat completion request to the custom engine by dynamically pulling
     * the base URL and API key from DataStore.
     */
    suspend fun sendChatCompletion(
        messages: List<OpenAIChatMessage>,
        model: String? = null,
        temperature: Float? = null,
        maxTokens: Int? = null
    ): Result<OpenAIChatResponse> = withContext(Dispatchers.IO) {
        try {
            val config = getCustomEngineConfig()
            val targetModel = model?.ifBlank { config.model } ?: config.model
            val targetTemp = temperature ?: config.temperature
            val targetMaxTokens = maxTokens ?: config.maxTokens

            val service = getDynamicService(config.baseUrl)
            val request = OpenAIChatRequest(
                model = targetModel,
                messages = messages,
                temperature = targetTemp,
                maxTokens = targetMaxTokens
            )

            val response = service.createChatCompletion(request)
            if (response.error != null) {
                Result.failure(Exception(response.error.message ?: "Unknown error from custom endpoint"))
            } else {
                Result.success(response)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Lists available models from the custom endpoint by dynamically using the provided
     * or DataStore-stored base URL and API key.
     */
    suspend fun listAvailableModels(
        overrideBaseUrl: String? = null,
        overrideApiKey: String? = null
    ): Result<List<String>> = withContext(Dispatchers.IO) {
        try {
            val config = getCustomEngineConfig()
            val baseUrl = sanitizeBaseUrl(overrideBaseUrl ?: config.baseUrl)
            val apiKey = overrideApiKey ?: config.apiKey

            val service = if (overrideBaseUrl != null || overrideApiKey != null) {
                createOneOffService(baseUrl, apiKey)
            } else {
                getDynamicService(baseUrl)
            }

            val response = service.listModels()
            if (response.error != null) {
                Result.failure(Exception(response.error.message ?: "Failed to list models"))
            } else {
                val models = response.data?.map { it.id }?.sorted() ?: emptyList()
                Result.success(models)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Tests the connection against a custom engine endpoint dynamically, calculating latency
     * and model availability.
     */
    suspend fun testConnection(
        overrideBaseUrl: String? = null,
        overrideApiKey: String? = null
    ): ConnectionTestResult = withContext(Dispatchers.IO) {
        val startTime = System.currentTimeMillis()
        val config = getCustomEngineConfig()
        val baseUrl = sanitizeBaseUrl(overrideBaseUrl ?: config.baseUrl)
        val apiKey = overrideApiKey ?: config.apiKey

        try {
            val service = createOneOffService(baseUrl, apiKey)
            val response = service.listModels()
            val latency = System.currentTimeMillis() - startTime

            if (response.error != null) {
                return@withContext ConnectionTestResult(
                    isSuccess = false,
                    latencyMs = latency,
                    message = response.error.message ?: "Authentication failed or error from provider."
                )
            }

            val modelList = response.data?.map { it.id }?.sorted() ?: emptyList()
            ConnectionTestResult(
                isSuccess = true,
                latencyMs = latency,
                modelsCount = modelList.size,
                models = modelList,
                message = "Connection successful! ${modelList.size} models discovered (${latency}ms latency)."
            )
        } catch (e: Exception) {
            // Fallback lightweight chat completion test if /models is restricted or proxy-based
            try {
                val service = createOneOffService(baseUrl, apiKey)
                val pingRequest = OpenAIChatRequest(
                    model = config.model.ifBlank { DEFAULT_MODEL },
                    messages = listOf(OpenAIChatMessage(role = "user", content = "ping")),
                    maxTokens = 5
                )
                val chatResponse = service.createChatCompletion(pingRequest)
                val latency = System.currentTimeMillis() - startTime

                if (chatResponse.error != null) {
                    ConnectionTestResult(
                        isSuccess = false,
                        latencyMs = latency,
                        message = chatResponse.error.message ?: "Error connecting to endpoint."
                    )
                } else {
                    ConnectionTestResult(
                        isSuccess = true,
                        latencyMs = latency,
                        modelsCount = 1,
                        models = listOf(config.model),
                        message = "Endpoint reached successfully (${latency}ms response time)."
                    )
                }
            } catch (fallbackException: Exception) {
                val latency = System.currentTimeMillis() - startTime
                val errorMsg = fallbackException.localizedMessage ?: fallbackException.message ?: "Failed to connect to endpoint"
                ConnectionTestResult(
                    isSuccess = false,
                    latencyMs = latency,
                    message = "Connection failed: $errorMsg"
                )
            }
        }
    }

    /**
     * Generates an image using the custom endpoint.
     */
    suspend fun generateImage(
        prompt: String,
        model: String? = "dall-e-3"
    ): Result<OpenAIImageResponse> = withContext(Dispatchers.IO) {
        try {
            val config = getCustomEngineConfig()
            val service = getDynamicService(config.baseUrl)
            val request = OpenAIImageRequest(
                prompt = prompt,
                model = model ?: "dall-e-3"
            )
            val response = service.generateImage(request)
            if (response.error != null) {
                Result.failure(Exception(response.error.message ?: "Failed to generate image"))
            } else {
                Result.success(response)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Helper to build a one-off Retrofit service for testing arbitrary base URLs and API keys.
     */
    private fun createOneOffService(baseUrl: String, apiKey: String): CustomEngineApiService {
        val client = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val requestBuilder = chain.request().newBuilder()
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .header("User-Agent", "AIvanta-CustomEngine-Test/1.0")

                if (apiKey.trim().isNotEmpty()) {
                    requestBuilder.header("Authorization", "Bearer ${apiKey.trim()}")
                }
                chain.proceed(requestBuilder.build())
            }
            .addInterceptor(loggingInterceptor)
            .build()

        return Retrofit.Builder()
            .baseUrl(sanitizeBaseUrl(baseUrl))
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(CustomEngineApiService::class.java)
    }
}
