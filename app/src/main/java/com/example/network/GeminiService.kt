package com.example.network

import android.util.Log
import com.example.BuildConfig
import com.example.data.ChatMessageEntity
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

// --- Moshi API Request/Response Models ---

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null,
    val tools: List<Tool>? = null,
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    val text: String? = null
)

@JsonClass(generateAdapter = true)
data class Tool(
    val googleSearch: GoogleSearch? = null
)

@JsonClass(generateAdapter = true)
class GoogleSearch // Map to {}

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    val temperature: Float? = null,
    val thinkingConfig: ThinkingConfig? = null
)

@JsonClass(generateAdapter = true)
data class ThinkingConfig(
    val thinkingLevel: String
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<Candidate>? = null
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content? = null,
    val groundingMetadata: GroundingMetadata? = null
)

@JsonClass(generateAdapter = true)
data class GroundingMetadata(
    val webSearchQueries: List<String>? = null,
    val groundingChunks: List<GroundingChunk>? = null
)

@JsonClass(generateAdapter = true)
data class GroundingChunk(
    val web: WebSource? = null
)

@JsonClass(generateAdapter = true)
data class WebSource(
    val uri: String? = null,
    val title: String? = null
)

// --- Retrofit Endpoint ---

interface GeminiApiService {
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

// --- Retrofit Client & Business Logic ---

object GeminiService {
    private const val TAG = "GeminiService"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val api: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(httpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }

    /**
     * Call the Gemini API.
     * Use gemini-3.5-flash for Search Grounding (Standard Mode).
     * Use gemini-3.1-pro-preview with HIGH Thinking level for Deep-Diagnostic Q&A.
     */
    suspend fun queryKrishiMitra(
        userInput: String,
        language: String = "en",
        selectedCrop: String = "general",
        locationText: String = "India",
        weatherSummary: String = "Weather context unknown",
        useDeepDiagnostic: Boolean = false,
        priorHistory: List<ChatMessageEntity> = emptyList()
    ): AiResponse = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext AiResponse(
                text = "Namaste! I am in local offline sandbox mode. To speak to my real AI brain, please enter a valid GEMINI_API_KEY into the Secrets panel in AI Studio.\n\nOffline Advisory for $selectedCrop in $locationText:\nWeather: $weatherSummary\n1. Problem: API Key Placeholder detected.\n2. Likely reason: Google Gemini API key needs initialization.\n3. What to do now: Set GEMINI_API_KEY in the sidebar secrets panel.\n4. What to monitor next: Re-run AI advisory.",
                usedGrounding = false
            )
        }

        val systemPrompt = """
            You are KrishiMitra, an expert, safe, practical farming advisor for Indian farmers.
            Give safe, actionable, region-aware, crop-specific guidance.
            Keep answers simple.
            Prefer short, clear steps.
            If uncertain, say what information is missing.
            Never invent pesticide dosages; warn user to strictly read the product label.
            Encourage local agricultural officer (Krishi Vigyan Kendra / KVK) consultation for any severe disease outbreaks.
            Respond in the user's selected language ($language).
            Format with this specific structure:
            1. Problem (समस्या)
            2. Likely reason (संभावित कारण)
            3. What to do now (अभी क्या करें)
            4. What to monitor next (आगे क्या निगरानी करें)
        """.trimIndent()

        // Combine history and current turn
        val contents = mutableListOf<Content>()
        // Add last 6 turns of history to prevent token explosion
        priorHistory.takeLast(6).forEach { msg ->
            contents.add(
                Content(parts = listOf(Part(text = msg.content)))
            )
        }
        // Add current user prompt with state context injected
        val contextualPrompt = """
            [Farmer Context]
            Crop: $selectedCrop
            Location: $locationText
            Weather: $weatherSummary
            Language Preference: $language
            
            [Farmer's Question]
            $userInput
        """.trimIndent()
        contents.add(Content(parts = listOf(Part(text = contextualPrompt))))

        // Configure generation based on mode
        val model = if (useDeepDiagnostic) {
            "gemini-3.1-pro-preview"
        } else {
            "gemini-3.5-flash"
        }

        val config = if (useDeepDiagnostic) {
            GenerationConfig(
                temperature = 0.4f,
                thinkingConfig = ThinkingConfig(thinkingLevel = "HIGH")
                // maxOutputTokens is intentionally omitted as per skill instructions
            )
        } else {
            GenerationConfig(temperature = 0.4f)
        }

        // Enable Google Search Grounding for Standard (gemini-3.5-flash) mode
        val toolsList = if (!useDeepDiagnostic) {
            listOf(Tool(googleSearch = GoogleSearch()))
        } else {
            null
        }

        val request = GenerateContentRequest(
            contents = contents,
            generationConfig = config,
            tools = toolsList,
            systemInstruction = Content(parts = listOf(Part(text = systemPrompt)))
        )

        try {
            val response = api.generateContent(model, apiKey, request)
            val candidate = response.candidates?.firstOrNull()
            val textOutput = candidate?.content?.parts?.firstOrNull()?.text
                ?: "I apologize, No advisory could be generated at this moment. Please double check your crop conditions."
            
            val groundingMetadata = candidate?.groundingMetadata
            val sources = groundingMetadata?.groundingChunks?.mapNotNull { it.web?.title } ?: emptyList()
            val hasSearch = sources.isNotEmpty() || (groundingMetadata?.webSearchQueries?.isNotEmpty() == true)

            AiResponse(
                text = textOutput,
                usedGrounding = hasSearch,
                sources = sources
            )
        } catch (e: Exception) {
            Log.e(TAG, "Gemini API error", e)
            AiResponse(
                text = "Error communicating with AI engine: ${e.localizedMessage}. Please verify internet access or API key limits.",
                usedGrounding = false
            )
        }
    }
}

data class AiResponse(
    val text: String,
    val usedGrounding: Boolean,
    val sources: List<String> = emptyList()
)
