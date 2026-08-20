package com.example.data.network

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Url
import java.util.concurrent.TimeUnit

// -------------------------------------------------------------------------
// OpenAI Data Transfer Objects (DTOs)
// -------------------------------------------------------------------------

@JsonClass(generateAdapter = true)
data class OpenAIChatMessage(
    @Json(name = "role") val role: String,
    @Json(name = "content") val content: String,
    @Json(name = "name") val name: String? = null
)

@JsonClass(generateAdapter = true)
data class OpenAIChatRequest(
    @Json(name = "model") val model: String,
    @Json(name = "messages") val messages: List<OpenAIChatMessage>,
    @Json(name = "temperature") val temperature: Float? = 0.7f,
    @Json(name = "max_tokens") val maxTokens: Int? = 1500,
    @Json(name = "top_p") val topP: Float? = null,
    @Json(name = "presence_penalty") val presencePenalty: Float? = null,
    @Json(name = "frequency_penalty") val frequencyPenalty: Float? = null
)

@JsonClass(generateAdapter = true)
data class OpenAIChoice(
    @Json(name = "index") val index: Int? = 0,
    @Json(name = "message") val message: OpenAIChatMessage? = null,
    @Json(name = "finish_reason") val finishReason: String? = null
)

@JsonClass(generateAdapter = true)
data class OpenAIUsage(
    @Json(name = "prompt_tokens") val promptTokens: Int? = null,
    @Json(name = "completion_tokens") val completionTokens: Int? = null,
    @Json(name = "total_tokens") val totalTokens: Int? = null
)

@JsonClass(generateAdapter = true)
data class OpenAIChatResponse(
    @Json(name = "id") val id: String? = null,
    @Json(name = "object") val objectType: String? = null,
    @Json(name = "created") val created: Long? = null,
    @Json(name = "model") val model: String? = null,
    @Json(name = "choices") val choices: List<OpenAIChoice>? = null,
    @Json(name = "usage") val usage: OpenAIUsage? = null,
    @Json(name = "error") val error: OpenAIErrorDetail? = null
)

@JsonClass(generateAdapter = true)
data class OpenAIModelData(
    @Json(name = "id") val id: String,
    @Json(name = "object") val objectType: String? = null,
    @Json(name = "created") val created: Long? = null,
    @Json(name = "owned_by") val ownedBy: String? = null
)

@JsonClass(generateAdapter = true)
data class OpenAIModelsResponse(
    @Json(name = "object") val objectType: String? = null,
    @Json(name = "data") val data: List<OpenAIModelData>? = null,
    @Json(name = "error") val error: OpenAIErrorDetail? = null
)

@JsonClass(generateAdapter = true)
data class OpenAIImageRequest(
    @Json(name = "prompt") val prompt: String,
    @Json(name = "model") val model: String = "dall-e-3",
    @Json(name = "n") val n: Int = 1,
    @Json(name = "size") val size: String = "1024x1024",
    @Json(name = "quality") val quality: String = "standard"
)

@JsonClass(generateAdapter = true)
data class OpenAIImageData(
    @Json(name = "url") val url: String? = null,
    @Json(name = "b64_json") val b64Json: String? = null,
    @Json(name = "revised_prompt") val revisedPrompt: String? = null
)

@JsonClass(generateAdapter = true)
data class OpenAIImageResponse(
    @Json(name = "created") val created: Long? = null,
    @Json(name = "data") val data: List<OpenAIImageData>? = null,
    @Json(name = "error") val error: OpenAIErrorDetail? = null
)

@JsonClass(generateAdapter = true)
data class OpenAIErrorDetail(
    @Json(name = "message") val message: String? = null,
    @Json(name = "type") val type: String? = null,
    @Json(name = "param") val param: String? = null,
    @Json(name = "code") val code: Any? = null
)

data class ConnectionTestResult(
    val isSuccess: Boolean,
    val latencyMs: Long,
    val modelsCount: Int = 0,
    val models: List<String> = emptyList(),
    val message: String
)

// -------------------------------------------------------------------------
// Retrofit API Interface
// -------------------------------------------------------------------------

interface OpenAIApiService {

    @POST("chat/completions")
    suspend fun createChatCompletion(
        @Body request: OpenAIChatRequest
    ): OpenAIChatResponse

    @POST
    suspend fun createChatCompletionDynamic(
        @Url url: String,
        @Body request: OpenAIChatRequest
    ): OpenAIChatResponse

    @GET("models")
    suspend fun listModels(): OpenAIModelsResponse

    @GET
    suspend fun listModelsDynamic(
        @Url url: String
    ): OpenAIModelsResponse

    @POST("images/generations")
    suspend fun generateImage(
        @Body request: OpenAIImageRequest
    ): OpenAIImageResponse
}

// -------------------------------------------------------------------------
// Dynamic OpenAI Retrofit Client Factory & Service Manager
// -------------------------------------------------------------------------

class DynamicAuthInterceptor(
    private var apiKeyProvider: () -> String
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val apiKey = apiKeyProvider().trim()
        val originalRequest = chain.request()
        val requestBuilder = originalRequest.newBuilder()
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")
            .header("User-Agent", "AIvanta-Android/1.0")

        if (apiKey.isNotEmpty()) {
            requestBuilder.header("Authorization", "Bearer $apiKey")
        }

        // OpenRouter / Custom header support
        requestBuilder.header("HTTP-Referer", "https://aivanta.ai")
        requestBuilder.header("X-Title", "AIvanta Assistant")

        return chain.proceed(requestBuilder.build())
    }
}

object OpenAIApiClientFactory {

    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    /**
     * Creates an OpenAIApiService Retrofit instance dynamically with custom baseUrl & apiKey.
     */
    fun createService(baseUrl: String, apiKey: String): OpenAIApiService {
        val cleanBaseUrl = sanitizeBaseUrl(baseUrl)

        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(45, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(45, TimeUnit.SECONDS)
            .addInterceptor(DynamicAuthInterceptor { apiKey })
            .addInterceptor(loggingInterceptor)
            .build()

        return Retrofit.Builder()
            .baseUrl(cleanBaseUrl)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OpenAIApiService::class.java)
    }

    /**
     * Cleans and formats the base URL to ensure valid trailing slash.
     */
    fun sanitizeBaseUrl(url: String): String {
        var clean = url.trim()
        if (clean.isBlank()) {
            return "https://api.openai.com/v1/"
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
     * Tests connection to custom OpenAI-compatible endpoint, measuring latency and available models.
     */
    suspend fun testConnection(baseUrl: String, apiKey: String): ConnectionTestResult =
        withContext(Dispatchers.IO) {
            val startTime = System.currentTimeMillis()
            try {
                val service = createService(baseUrl, apiKey)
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
                    message = "Connection successful! ${modelList.size} models available (${latency}ms latency)."
                )
            } catch (e: Exception) {
                // If /models endpoint is not supported by some custom local proxies, fallback to a light completion ping
                try {
                    val service = createService(baseUrl, apiKey)
                    val pingRequest = OpenAIChatRequest(
                        model = "gpt-4o-mini",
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
                            models = listOf("Active Endpoint"),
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
}

// Backward compatibility helper & shared OkHttpClient
object NetworkClient {
    val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    fun createOpenAIService(baseUrl: String): OpenAIApiService {
        return OpenAIApiClientFactory.createService(baseUrl, "")
    }
}
