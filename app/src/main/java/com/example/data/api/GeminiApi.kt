package com.example.data.api

import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class Part(
    @Json(name = "text") val text: String? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    @Json(name = "parts") val parts: List<Part>,
    @Json(name = "role") val role: String? = null
)

@JsonClass(generateAdapter = true)
data class Tool(
    @Json(name = "googleSearch") val googleSearch: Map<String, String>? = null
)

@JsonClass(generateAdapter = true)
data class ThinkingConfig(
    @Json(name = "thinkingLevel") val thinkingLevel: String? = null
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    @Json(name = "temperature") val temperature: Double? = null,
    @Json(name = "topP") val topP: Double? = null,
    @Json(name = "topK") val topK: Int? = null,
    @Json(name = "thinkingConfig") val thinkingConfig: ThinkingConfig? = null,
    @Json(name = "responseMimeType") val responseMimeType: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    @Json(name = "contents") val contents: List<Content>,
    @Json(name = "systemInstruction") val systemInstruction: Content? = null,
    @Json(name = "generationConfig") val generationConfig: GenerationConfig? = null,
    @Json(name = "tools") val tools: List<Tool>? = null
)

@JsonClass(generateAdapter = true)
data class GroundingMetadata(
    @Json(name = "webSearchQueries") val webSearchQueries: List<String>? = null
)

@JsonClass(generateAdapter = true)
data class Candidate(
    @Json(name = "content") val content: Content,
    @Json(name = "groundingMetadata") val groundingMetadata: GroundingMetadata? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    @Json(name = "candidates") val candidates: List<Candidate>? = null
)

interface GeminiApiService {
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    val service: GeminiApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
        retrofit.create(GeminiApiService::class.java)
    }
}

enum class GeminiModel(val modelName: String) {
    FLASH_LITE("gemini-3.1-flash-lite-preview"),
    FLASH("gemini-3.5-flash"),
    PRO("gemini-3.1-pro-preview")
}

object GeminiRepository {
    suspend fun generateText(
        prompt: String,
        model: GeminiModel = GeminiModel.FLASH,
        systemInstruction: String? = null,
        enableSearch: Boolean = false,
        conversationHistory: List<Content> = emptyList()
    ): Pair<String, List<String>> {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return Pair("API Key not configured. Please enter your GEMINI_API_KEY securely in the Secrets panel in AI Studio.", emptyList())
        }

        // Build request contents
        val contentsList = if (conversationHistory.isNotEmpty()) {
            conversationHistory + Content(parts = listOf(Part(text = prompt)), role = "user")
        } else {
            listOf(Content(parts = listOf(Part(text = prompt)), role = "user"))
        }

        // Configure Thinking Mode for complex models
        val genConfig = if (model == GeminiModel.PRO) {
            GenerationConfig(
                thinkingConfig = ThinkingConfig(thinkingLevel = "HIGH")
                // Note: maxOutputTokens is explicitly omitted as requested
            )
        } else {
            GenerationConfig(temperature = 0.7)
        }

        // Configure Search Grounding
        val toolsList = if (enableSearch && model == GeminiModel.FLASH) {
            listOf(Tool(googleSearch = emptyMap()))
        } else {
            null
        }

        val systemInst = systemInstruction?.let {
            Content(parts = listOf(Part(text = it)))
        }

        val request = GeminiRequest(
            contents = contentsList,
            systemInstruction = systemInst,
            generationConfig = genConfig,
            tools = toolsList
        )

        return try {
            val response = RetrofitClient.service.generateContent(model.modelName, apiKey, request)
            val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "No response received"
            val queries = response.candidates?.firstOrNull()?.groundingMetadata?.webSearchQueries ?: emptyList()
            Pair(text, queries)
        } catch (e: Exception) {
            Pair("Error making request: ${e.message ?: "Unknown error"}", emptyList())
        }
    }
}
