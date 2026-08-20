package com.example.data.network

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Url

/**
 * Retrofit Service interface for Custom AI Engine endpoints (OpenAI-compatible,
 * Groq, DeepSeek, OpenRouter, Ollama, Local LLM proxies, vLLM, etc.).
 */
interface CustomEngineApiService {

    /**
     * Sends a chat completion request to the custom engine endpoint (e.g. /v1/chat/completions).
     */
    @POST("chat/completions")
    suspend fun createChatCompletion(
        @Body request: OpenAIChatRequest
    ): OpenAIChatResponse

    /**
     * Sends a chat completion request to a dynamic full URL.
     */
    @POST
    suspend fun createChatCompletionDynamic(
        @Url url: String,
        @Body request: OpenAIChatRequest
    ): OpenAIChatResponse

    /**
     * Fetches the list of models supported by the custom endpoint (e.g. /v1/models).
     */
    @GET("models")
    suspend fun listModels(): OpenAIModelsResponse

    /**
     * Fetches models using a dynamic URL override.
     */
    @GET
    suspend fun listModelsDynamic(
        @Url url: String
    ): OpenAIModelsResponse

    /**
     * Generates an image using the custom endpoint (e.g. /v1/images/generations).
     */
    @POST("images/generations")
    suspend fun generateImage(
        @Body request: OpenAIImageRequest
    ): OpenAIImageResponse
}
