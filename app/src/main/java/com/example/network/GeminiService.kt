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
import java.util.Locale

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
    val text: String? = null,
    val inlineData: InlineData? = null
)

@JsonClass(generateAdapter = true)
data class InlineData(
    val mimeType: String,
    val data: String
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
            val textHindi = "नमस्ते! मैं स्थानीय ऑफ़लाइन सैंडबॉक्स मोड में हूँ। कृपया AI स्टूडियो में सीक्रेट्स पैनल में एक वैध GEMINI_API_KEY दर्ज करें।\n\nऑफ़लाइन सलाह ($selectedCrop - $locationText):\nमौसम: $weatherSummary\n1. समस्या: एपीआई कुंजी नहीं मिली है।\n2. संभावित कारण: गूगल जेमिनी एपीआई की की आवश्यकता है।\n3. अभी क्या करें: साइडबार सीक्रेट्स पैनल में GEMINI_API_KEY सेट करें।\n4. आगे क्या निगरानी करें: एआई सलाहकार को फिर से चलाएं।"
            val textMarathi = "नमस्ते! मी स्थानिक ऑफलाइन सँडबॉक्स मोडमध्ये आहे. कृपया AI स्टुडिओमधील सिक्रेट्स पॅनेलमध्ये वैध GEMINI_API_KEY प्रविष्ट करा.\n\nऑफलाइन सल्ला ($selectedCrop - $locationText):\nहवामान: $weatherSummary\n1. समस्या: एपीआई की आढळली नाही.\n2. संभावित कारण: गुगल जेमिनी एपीआय की आवश्यक आहे.\n3. आता काय करावे: साइडबार सिक्रेट्स पॅनेलमध्ये GEMINI_API_KEY सेट करा.\n4. पुढे काय निरीक्षण करावे: एआय सल्लागार पुन्हा चालवा."
            val textTelugu = "నమస్తే! నేను స్థానిక ఆఫ్‌లైన్ శాండ్‌బాక్స్ మోడ్‌లో ఉన్నాను. దయచేసి AI స్టూడియోలోని సీక్రెట్స్ ప్యానెల్‌లో చెల్లుబాటు అయ్యే GEMINI_API_KEYని నమోదు చేయండి.\n\nఆఫ్‌లైన్ సలహా ($selectedCrop - $locationText):\nవాతావరణం: $weatherSummary\n1. సమస్య: API కీ కనుగొనబడలేదు.\n2. సంభవించే కారణం: Google Gemini API కీ అవసరం.\n3. ఇప్పుడు ఏమి చేయాలి: సైడ్‌బార్ సీక్రెట్స్ ప్యానెల్‌లో GEMINI_API_KEYని సెట్ చేయండి.\n4. ఆ తరువాత ఏమి పర్యవేక్షించాలి: AI సలహాను మళ్లీ రన్ చేయండి."
            
            val textTamil = "வணக்கம்! நான் உள்ளூர் ஆஃப்லைன் சாண்ட்பாக்ஸ் பயன்முறையில் உள்ளேன். தயவுசெய்து AI ஸ்டுடியோவில் உள்ள ரகசியங்கள் பேனலில் செல்லுபடியாகும் GEMINI_API_KEY ஐ உள்ளிடவும்.\n\nஆஃப்லைன் ஆலோசனை ($selectedCrop - $locationText):\nவானிலை: $weatherSummary\n1. சிக்கல்: API சாவி கிடைக்கவில்லை.\n2. சாத்தியமான காரணம்: கூகிள் ஜெமினி API சாவி தேவைப்படுகிறது.\n3. இப்போது என்ன செய்ய வேண்டும்: பக்கவாட்டு ரகசியங்கள் பேனலில் GEMINI_API_KEY ஐ அமைக்கவும்.\n4. அடுத்து என்ன கண்காணிக்க வேண்டும்: AI ஆலோசனை அமைப்பை மீண்டும் இயக்கவும்."

            val fallbackText = when (language) {
                "hi" -> textHindi
                "mr" -> textMarathi
                "te" -> textTelugu
                "ta" -> textTamil
                else -> "Namaste! I am in local offline sandbox mode. To speak to my real AI brain, please enter a valid GEMINI_API_KEY into the Secrets panel in AI Studio.\n\nOffline Advisory for $selectedCrop in $locationText:\nWeather: $weatherSummary\n1. Problem: API Key Placeholder detected.\n2. Likely reason: Google Gemini API key needs initialization.\n3. What to do now: Set GEMINI_API_KEY in the sidebar secrets panel.\n4. What to monitor next: Re-run AI advisory."
            }

            return@withContext AiResponse(
                text = fallbackText,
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

    suspend fun translateText(text: String, targetLanguageCode: String): String = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext when (targetLanguageCode) {
                "hi" -> "[Hindi Translation Offline Fallback]:\n$text"
                "mr" -> "[Marathi Translation Offline Fallback]:\n$text"
                "te" -> "[Telugu Translation Offline Fallback]:\n$text"
                "ta" -> "[Tamil Translation Offline Fallback]:\n$text"
                else -> text
            }
        }

        val languageName = when (targetLanguageCode) {
            "hi" -> "Hindi"
            "mr" -> "Marathi"
            "te" -> "Telugu"
            "ta" -> "Tamil"
            else -> "English"
        }

        val systemInstructionText = """
            You are an expert translator specializing in translating Indian agricultural and farming advisory content.
            Translate the provided text precisely, maintaining technical agricultural terms (like specific fertilizer names, pests, chemical compounds, or crop diseases) in sound transliterated form or well-known local terminology, but translating action points and context completely into fluent, natural $languageName.
            Do not add any introductory framing, explanations, or extra commentary. Output ONLY the raw translated text.
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = text)))),
            systemInstruction = Content(parts = listOf(Part(text = systemInstructionText)))
        )

        try {
            val response = api.generateContent("gemini-3.5-flash", apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: text
        } catch (e: Exception) {
            Log.e(TAG, "Real-time translation failed via Gemini API", e)
            text
        }
    }

    suspend fun queryCropAdvisory(
        cropName: String,
        soilType: String,
        ph: Double,
        irrigation: String,
        season: String,
        location: String,
        language: String = "en"
    ): AiResponse = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            val offlineAdvisory = generateOfflineAdvisoryText(cropName, soilType, ph, irrigation, season, location, language)
            return@withContext AiResponse(
                text = offlineAdvisory,
                usedGrounding = false
            )
        }

        val systemPrompt = """
            You are KrishiMitra, an elite, scientific Agronomist and Soil Doctor.
            Provide a precision crop advisory and best practices plan for the farmer.
            Use user-provided soil, water, seasonal, and regional parameters.
            Make it incredibly detailed, chemical-safe, and tailored to Indian farming contexts.
            Format with clear headings, bullet points, and dynamic indicators.
            Respond in the user's selected language ($language).
            Format with these sections:
            
            1. SOIL SUITABILITY & NUTRITION (मृदा अनुकूलता और पोषण / मृदा पोषण)
            - Analyze pH value ($ph) and suitability.
            - NPK Fertilizer recommendations (splits, timings, organic urea top-dressing).
            
            2. SEASON SOWING & SPACING (बुवाई और अंतर)
            - Safe depth, row-to-row spacing, optimal seed treatment.
            
            3. WATER & IRRIGATION PROTOCOLS (जल प्रबंधन)
            - Adaptive watering schedule for $season season based on $irrigation irrigation.
            
            4. PEST & WEED PREVENTION (कीट और खरपतवार नियंत्रण)
            - Warning signs to monitor.
            - Low-cost bio-pesticides or mechanical weedings.
        """.trimIndent()

        val prompt = """
            Please analyze this land configuration and generate a master agronomist advisory:
            - Crop: $cropName
            - Soil Type: $soilType
            - Soil pH: $ph
            - Irrigation Method: $irrigation
            - Target Farming Season: $season
            - Region: $location
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            systemInstruction = Content(parts = listOf(Part(text = systemPrompt)))
        )

        try {
            val response = api.generateContent("gemini-3.5-flash", apiKey, request)
            val candidate = response.candidates?.firstOrNull()
            val textOutput = candidate?.content?.parts?.firstOrNull()?.text
                ?: "Unable to generate live agronomist advisory. Reverting to regional soil database guidelines."
            
            AiResponse(
                text = textOutput,
                usedGrounding = false
            )
        } catch (e: Exception) {
            Log.e("GeminiService", "Advisory generation failed", e)
            val offline = generateOfflineAdvisoryText(cropName, soilType, ph, irrigation, season, location, language)
            AiResponse(
                text = offline,
                usedGrounding = false
            )
        }
    }

    private fun generateOfflineAdvisoryText(
        cropName: String,
        soilType: String,
        ph: Double,
        irrigation: String,
        season: String,
        location: String,
        language: String
    ): String {
        val uppercaseCrop = cropName.uppercase(Locale.ROOT)
        
        val phAnalysis = when {
            ph < 5.5 -> "Highly Acidic (अम्लीय मृदा). Dynamic chemical lock-in exists; Phosphorus uptake is limited. Action required: Treat with 250 kg/acre Agricultural Lime (Calcium Carbonate) or Dolomite during soil preparation to sweeten the field."
            ph in 5.5..7.5 -> "Optimal Soil pH ($ph) - Good neutral balance. Excellent nutrient absorption capacity. Keep soil healthy using bio-compost (Vermicompost: 2 tons/acre) and green manure."
            else -> "Alkaline / Saline (क्षारीय मृदा). High calcium or sodium carbonate likely. Phosphorus and Iron may be locked. Action required: Apply Gypsum (150 kg/acre) or add dry organic manure (cow dung) to reduce alkalinity before sowing."
        }
        
        val soilAnalysis = when {
            soilType.lowercase().contains("black") -> "Heavy Black Clay (रेगुर मिट्टी): Exceptional moisture holding, high clay percentage. Sowing rule: Plant on raised ridges or Broad Bed Furrows (BBF) to prevent waterlogging and root decay during heavy monsoon rains."
            soilType.lowercase().contains("sandy") -> "Sandy Loam / Light soil: Quick draining, low organic index. Sowing rule: Frequent shallow irrigation or use Drip systems. Split Nitrogen application into 3 doses instead of 2 to avoid leaching."
            else -> "Fertile Loamy Silt / Clay Loam: Well balanced water-to-air ratio. Excellent for $season cropping cycles. Deep tillage during hot summers (deep summer ploughing) recommended."
        }
        
        val pestAnalysis = when {
            uppercaseCrop.contains("SOY") || uppercaseCrop.contains("BEAN") -> 
                "- **Rust / Leaf Spot**: Use Trichoderma viride bio-fungicide (5g/kg seeds).\n- **Girdle Beetle**: Spray Neem Seed Kernel Extract (NSKE 5%) if found. Keep field clear of weed hosts."
            uppercaseCrop.contains("COTTON") || uppercaseCrop.contains("KAPAS") -> 
                "- **Pink Bollworm (गुलाबी सुंडी)**: Install Pheromone traps @ 5 traps/acre. Avoid over-application of nitrogen.\n- **Sucking Pests (Aphid/Thrip)**: Erect yellow sticky traps (10/acre) or spray soapy water."
            uppercaseCrop.contains("SUGAR") || uppercaseCrop.contains("CANE") -> 
                "- **Red Rot / Wilt**: Use disease-resistant setts. Deep drain borders to avoid stagnant water.\n- **Stem Borer**: Release Trichogramma chilonis egg parasites (2.5 lakhs/acre) at vegetative onset."
            else -> 
                "- **Soil Wilt / Root Rot**: Seed treatment with Pseudomonas fluorescens (10g/kg of seed).\n- **Sucking Insects**: Spray Neem oil 1500 ppm at early vegetative stage."
        }
        
        val fertilizerPlan = when {
            uppercaseCrop.contains("SOY") || uppercaseCrop.contains("BEAN") -> "NPK 20:40:20 kg/acre. Apply full dose at the time of sowing. Top dress with 20 kg Sulphur at 35 days for higher oil content."
            uppercaseCrop.contains("COTTON") || uppercaseCrop.contains("KAPAS") -> "NPK 80:40:40 kg/acre. Apply 50% nitrogen + 100% P&K at sowing, 25% nitrogen at 30 days, and remaining 25% nitrogen at 60 days."
            uppercaseCrop.contains("SUGAR") || uppercaseCrop.contains("CANE") -> "NPK 120:60:60 kg/acre. Apply in three equal splits (sowing, 45 days, 90 days). Earth up soil around sugarcane roots to prevent lodging."
            else -> "NPK Balance 40:20:20 kg/acre. Split nitrogen: apply half during land sowing, remaining half after first weeding (25-30 days)."
        }

        return """
            🌱 [LOCAL ADVISORY DASHBOARD]
            Advisory compiled for $cropName ($soilType) in $location for the $season season.
            Generated offline using KrishiMitra Agri-database (Optimal Agronomic Standard).
            
            1. SOIL SUITABILITY & NUTRITION
            - **Soil pH Rating**: $phAnalysis
            - **Soil Texture Factor**: $soilAnalysis
            - **Fertilizer split schedule**: $fertilizerPlan
            
            2. SEASON SOWING & SPACING
            - **Perfect Sowing Window**: Align sowing when soil contains at least 50-60% moisture.
            - **Ideal Sowing Depth**: Sowing depth should be exactly 3 to 5 cm (or 1.5 to 2 inches) beneath soil to ensure uniform seed germination.
            - **Plant-to-Plant distance**: Keep row-to-row spacing at 45 cm for grains, 60-90 cm for cash crops like Cotton.
            
            3. WATER & IRRIGATION PROTOCOLS
            - **Irrigation type ($irrigation)**: 
              ${if (irrigation.lowercase().contains("rain")) {
                  "Monsoon Rainfed: Ensure field drainage channels are wide open to prevent oxygen starvation around crop root zones during heavy downpours."
              } else if (irrigation.lowercase().contains("drip")) {
                  "Drip Irrigation Setup: Operate drip for 45 minutes every evening. Add water-soluble fertilizers directly into system (Fertigation) for 35% higher uptake."
              } else {
                  "Flood/Borewell Irrigation: Irrigate every 10-14 days depending on crop vegetative progress. Do not allow standing pools to remain more than 4 hours."
              }}
            
            4. PEST & WEED PREVENTION
            - **Critical warning signs to monitor**:
            $pestAnalysis
            - **Immediate physical practice**: Hand weeding at 20 days and 45 days. Avoid chemical spraying during windy days or hot afternoons.
        """.trimIndent()
    }

    suspend fun queryFertilizerAdvisory(
        cropName: String,
        pH: Double,
        nValue: Double,
        pValue: Double,
        kValue: Double,
        locationText: String
    ): String = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext getLocalBackupFertilizerRecommendation(cropName, pH, nValue, pValue, kValue)
        }

        val prompt = """
            You are an expert soil scientist and Indian agronomy professor (Krishi Vigyan Kendra specialist).
            Generate a detailed, highly professional, actionable fertilizer recommendation for growing $cropName with the following soil test values:
            - Soil pH: $pH (Optimal range is typically 6.0 to 7.5)
            - Nitrogen (N): $nValue kg/ha (Deficiency threshold is ~280 kg/ha)
            - Phosphorus (P): $pValue kg/ha (Deficiency threshold is ~10-12 kg/ha)
            - Potassium (K): $kValue kg/ha (Deficiency threshold is ~108-110 kg/ha)
            - Location: $locationText

            Structure your advice clearly under these 4 sections:
            1. SOIL HEALTH DIAGNOSTIC: Analyze the pH and NPK levels. State if they are Low, Medium, or High, and how they impact $cropName growth.
            2. COMMERCIAL FERTILIZER DOSAGE (PER ACRE/HECTARE): Give the exact bag/kg counts of Urea, DAP (Di-Ammonium Phosphate), and MOP (Muriate of Potash) or SSP (Single Super Phosphate) to apply.
            3. SPLIT APPLICATION TIMELINE: Provide a clear chronological timeline of when to apply these doses (e.g. Basal Dose at sowing, First Top-dressing at 25-30 days, Second Top-dressing at flower commencement).
            4. ORGANIC & SUSTAINABLE UPGRADES: Suggest composting, bio-fertilizers (Azotobacter, PSB), or crop rotation benefits to naturally improve soil texture.

            Write in clear, friendly, expert language. Use bullet points and clean structure. Keep it highly practical for a farmer.
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            systemInstruction = Content(parts = listOf(Part(text = "You are a senior Krishi Vigyan agricultural advisor. Do not include excessive introductory jargon.")))
        )

        try {
            val response = api.generateContent("gemini-3.5-flash", apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: getLocalBackupFertilizerRecommendation(cropName, pH, nValue, pValue, kValue)
        } catch (e: Exception) {
            Log.e(TAG, "Advisory query failed", e)
            getLocalBackupFertilizerRecommendation(cropName, pH, nValue, pValue, kValue)
        }
    }

    fun getLocalBackupFertilizerRecommendation(
        cropName: String,
        pH: Double,
        nValue: Double,
        pValue: Double,
        kValue: Double
    ): String {
        val pHVerdict = when {
            pH < 6.0 -> "Acidic Soil (Lower pH reduces availability of Phosphorus and Calcium. Recommended: Apply 200kg of Agriculture Lime/Chuna per acre during land preparation to neutralize acidity)."
            pH > 7.5 -> "Alkaline/Saline Soil (Higher pH stalls micronutrient absorption like Iron and Zinc. Recommended: Add Gypsum @ 150-200 kg/acre or Sulphur powder, and incorporate organic green manure to lower pH)."
            else -> "Definitively Optimal pH (6.0 - 7.5). Excellent soil reaction for nutrient solubility."
        }

        val nVerdict = when {
            nValue < 280 -> "Low Nitrogen ($nValue kg/ha). Critical nitrogen deficiency. Target crop demands high initial urea feed."
            nValue > 560 -> "High Nitrogen ($nValue kg/ha). Reduce pre-sowing and basal nitrogen doses to avoid logging or pest vulnerability."
            else -> "Medium Nitrogen ($nValue kg/ha). Maintain standard nitrogen applications."
        }

        val pVerdict = when {
            pValue < 10 -> "Low Phosphorus ($pValue kg/ha). Weak root architecture. Immediately top-dress with Single Super Phosphate or DAP."
            pValue > 25 -> "High Phosphorus ($pValue kg/ha). Phosphorus is fully sufficient."
            else -> "Medium Phosphorus ($pValue kg/ha). Standard phosphorus feeds."
        }

        val kVerdict = when {
            kValue < 108 -> "Low Potassium ($kValue kg/ha). Susceptible to drought, lodging, and blight infections."
            kValue > 280 -> "High Potassium ($kValue kg/ha). Potassium needs are well met."
            else -> "Medium Potassium ($kValue kg/ha). Balanced potassium index."
        }

        // Calculate suggested bags (typical crop guidelines)
        val recommendedUrea = if (nValue < 280) "2-3 bags (100-150 kg) of Urea per acre" else if (nValue > 560) "1 bag (50 kg) of Urea per acre" else "1.5-2 bags (75-100 kg) of Urea per acre"
        val recommendedDap = if (pValue < 10) "1.5 bags (75 kg) of DAP per acre" else if (pValue > 25) "0.5 bags (25 kg) of DAP per acre" else "1 bag (50 kg) of DAP per acre"
        val recommendedMop = if (kValue < 108) "1 bag (50 kg) of Muriate of Potash (MOP) per acre" else if (kValue > 280) "No commercial MOP needed" else "0.5 bags (25 kg) of Muriate of Potash (MOP) per acre"

        return """
            📊 LOCAL SOIL ADVISORY DIAGNOSIS FOR $cropName:
            
            1. SOIL QUALITY SUMMARY:
            - **Soil Reaction:** $pHVerdict
            - **Primary Nitrogen:** $nVerdict
            - **Phosphorus Level:** $pVerdict
            - **Potassium Level:** $kVerdict

            2. TARGET FERTILIZER RECOMMENDATIONS (Per Hectare/Acre basis):
            - **Urea Dosage:** $recommendedUrea.
            - **DAP Dosage:** $recommendedDap.
            - **MOP Dosage:** $recommendedMop.

            3. SCHEDULING ADVISORY:
            - **Basal Application:** 100% of DAP, 100% of MOP, and 33% of Urea must be incorporated into the soil during seed bed preparation.
            - **First Top Dressing (Day 25-30):** Apply 33% of the remaining Urea after the first weeding, matching rainy hours if rain is light.
            - **Second Top Dressing (Day 50-60):** Apply the final 33% of Urea before flowering/podding to improve crop weight and protein.

            4. SUSTAINABLE REBUILD RECOMMENDATIONS:
            - Mix 2 packets (400g) of **Azotobacter** and **PSB (Phosphate Solubilizing Bacteria)** bio-fertilizer with moist compost and apply.
            - Incorporate organic compost (cow-dung manure) @ 2-3 tonnes per acre to increase Water Holding Capacity (WHC) and carbon index.
        """.trimIndent()
    }

    suspend fun queryMandiAdvice(
        mandiName: String,
        cropName: String,
        currentPrice: Double,
        language: String
    ): String = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext getLocalBackupMandiAdvice(mandiName, cropName, currentPrice, language)
        }

        val prompt = """
            You are a crop marketing and agricultural economics expert specializing in Indian commodity markets.
            Provide a detailed market sentiment advisory for the crop "$cropName" at "$mandiName" where the current rate is ₹$currentPrice per Quintal.
            
            Format your advice with:
            1. MARKET SENTIMENT RATING: Give a clear rating like [STRONG SELL], [HOLD - PRICE RISE EXPECTED], or [GRADUAL SELLING].
            2. SUPPLY-DEMAND ANALYSIS: Explain how seasonal arrivals, local processing mill demands, and national policies are impacting the price of $cropName.
            3. 15-DAY PRICE FORECAST: Project whether prices are likely to rise, drop, or consolidate, with a realistic target price range.
            4. ACTION ROADMAP FOR FARMERS: Practical recommendations on storage, quality drying, moisture control, or warehouse receipt financing (Kisan Credit Card / e-NWR).

            Write in clear, friendly, expert language. Respond completely in the language: "$language".
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            systemInstruction = Content(parts = listOf(Part(text = "You are a professional commodity market advisor for Indian farmers. Keep structure clean and actionable.")))
        )

        try {
            val response = api.generateContent("gemini-3.5-flash", apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: getLocalBackupMandiAdvice(mandiName, cropName, currentPrice, language)
        } catch (e: Exception) {
            Log.e(TAG, "Mandi advice query failed", e)
            getLocalBackupMandiAdvice(mandiName, cropName, currentPrice, language)
        }
    }

    fun getLocalBackupMandiAdvice(
        mandiName: String,
        cropName: String,
        currentPrice: Double,
        language: String
    ): String {
        val sentiment = if (currentPrice < 4500) {
            "🚀 [HOLD FOR PRICE RECOVERY]"
        } else if (currentPrice > 6000) {
            "💰 [STRONG SELL TODAY]"
        } else {
            "📈 [PARTIAL SELLING (50% now, 50% hold)]"
        }

        val explanation = when (language) {
            "hi" -> """
                📊 **स्थानीय मंडी बाजार पूर्वानुमान ($mandiName)**
                
                **वर्तमान मूल्य रेटिंग:** $sentiment
                
                1. **आपूर्ति और मांग का विश्लेषण:**
                   - मंडी में आवक वर्तमान में स्थिर है। हाल ही में मिलों की ओर से मांग में थोड़ी वृद्धि हुई है जिससे $cropName की कीमतों को आधार मिल रहा है।
                
                2. **15 दिनों का मूल्य पूर्वानुमान:**
                   - अगले दो हफ्तों में कीमतों में ₹150 - ₹300 प्रति क्विंटल की तेजी आने की संभावना है। नमी की मात्रा कम रखने से बेहतर भाव मिलेंगे।
                
                3. **किसान के लिए सलाह:**
                   - अपनी उपज को अच्छी तरह सुखाएं (नमी 10-12% से कम होनी चाहिए)। यदि तुरंत धन की आवश्यकता न हो, तो भंडारित करें और मूल्य सुधरने पर बेचें।
            """.trimIndent()
            "mr" -> """
                📊 **स्थानिक बाजार अंदाज पत्रक ($mandiName)**
                
                **सध्याचा बाजार कल:** $sentiment
                
                1. **मागणी आणि पुरवठा विश्लेषण:**
                   - बाजारात शेतमालाची आवक सामान्य आहे. स्थानिक प्रक्रिया केंद्रांकडून मागणी वाढल्याने $cropName च्या दरांना स्थिरता लाभली आहे.
                
                2. **१५ दिवसांचा किंमत अंदाज:**
                   - पुढील १५ दिवसांत भावात ₹१५० - ₹३०० प्रति क्विंटल सुधारणा अपेक्षित आहे. धान्यातील ओलावा कमी असल्यास अधिक भाव मिळेल.
                
                3. **शेतकऱ्यांसाठी सल्ला:**
                   - काढणीनंतर माल चांगला वाळवून घ्यावा (ओलावा १०-१२% पेक्षा कमी असावा). साठवणूक करून टप्प्याटप्प्याने माल बाजारात आणावा.
            """.trimIndent()
            "te" -> """
                📊 **ప్రాంతీయ మార్కెట్ సలహా ($mandiName)**
                
                **ప్రస్తుత మార్కెట్ రేటింగ్:** $sentiment
                
                1. **సరఫరా మరియు డిమాండ్ విశ్లేషణ:**
                   - మార్కెట్‌కు పంట రాక ప్రస్తుతం స్థిరంగా ఉంది. ప్రాసెసింగ్ మిల్లుల నుండి డిమాండ్ పెరగడం వల్ల $cropName ధరలకు బలం చేకూరుతోంది.
                
                2. **15 రోజుల ధరల అంచనా:**
                   - రాబోయే రెండు వారాల్లో క్వింటాల్‌కు ₹150 - ₹300 వరకు ధరలు పెరిగే అవకాశం ఉంది. తేమ శాతం తక్కువగా ఉంటే మంచి ధర లభిస్తుంది.
                
                3. **రైతులకు సలహా:**
                   - మీ పంటను బాగా ఎండబెట్టండి (తేమ 10-12% లోపు ఉండాలి). అత్యవసరం కాకపోతే కొంతకాలం నిల్వ చేసి విక్రయించడం లాభదాయకం.
            """.trimIndent()
            "ta" -> """
                📊 **வட்டாரச் சந்தை பகுப்பாய்வு ($mandiName)**
                
                **தற்போதைய சந்தை மதிப்பீடு:** $sentiment
                
                1. **வழங்கல் மற்றும் தேவை பகுப்பாய்வு:**
                   - சந்தை வரத்து தற்போது சீராக உள்ளது. உள்ளூர் ஆலைகளின் தேவை அதிகரிப்பால் $cropName விலைக்கு நல்ல ஆதரவு கிடைத்துள்ளது.
                
                2. **15 நாட்கள் விலை கணிப்பு:**
                   - அடுத்த இரண்டு வாரங்களில் குவின்டாலுக்கு ₹150 - ₹300 வரை விலை உயர வாய்ப்புள்ளது. ஈரப்பதம் குறைவாக இருந்தால் கூடுதல் லாபம் பெறலாம்.
                
                3. **விவசாயிகளுக்கான ஆலோசனை:**
                   - அறுவடை செய்த பயிரை நன்றாக உலர வைக்கவும் (ஈரப்பதம் 10-12%க்குள் இருக்க வேண்டும்). தற்காலிகமாக சேமித்து வைத்து விற்கலாம்.
            """.trimIndent()
            else -> """
                📊 **Local Mandi Market Intel ($mandiName)**
                
                **Current Advisory Rating:** $sentiment
                
                1. **Supply-Demand Analysis:**
                   - Mandi arrivals are currently steady. Recent buying activity from regional oil and processing mills provides strong support for $cropName.
                
                2. **15-Day Price Outlook:**
                   - Prices are projected to strengthen by ₹150 - ₹300/Quintal over the next fortnight. Reduced moisture level is key to unlocking the top premium prices.
                
                3. **Farmer Action Roadmap:**
                   - Ensure your harvest is thoroughly sun-dried to bring moisture below 11%. If immediate cash is not needed, hold and sell gradually during price spikes.
            """.trimIndent()
        }
        return explanation
    }

    suspend fun querySchemeEligibility(
        landHolding: String,
        state: String,
        cropCategory: String,
        income: String,
        language: String
    ): String = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext getLocalBackupSchemeEligibility(landHolding, state, cropCategory, income, language)
        }

        val prompt = """
            You are a senior social welfare consultant and Indian government agricultural policy analyst.
            Analyze the eligibility and benefits of government schemes for a farmer with:
            - Landholding size: $landHolding (e.g. Small, Medium, Large)
            - Farm location (State): $state
            - Primary crops grown: $cropCategory (e.g. Oilseeds, Grains, Fruits)
            - Annual farmer household income range: $income
            
            Calculate and generate eligibility for major schemes including:
            - PM-KISAN (Pradhan Mantri Kisan Samman Nidhi)
            - PMFBY (Pradhan Mantri Fasal Bima Yojana - Crop Insurance)
            - Kisan Credit Card (KCC) interest subvention
            - PM-KMY (Kisan Maandhan Yojana pension)
            - Micro-irrigation drip subsidy (PMKSY)

            Format the answer as:
            1. ELIGIBLE SCHEMES (with benefits, dynamic subsidy percentage matching the $landHolding and $state profiles)
            2. NON-ELIGIBLE OR CONDITIONAL SCHEMES (with reasoning)
            3. IMMEDIATE APPLICATION TIMELINE & REQUIRED DOCUMENTS (Aadhaar, Land records, Crop sowing certificate, bank copy)
            4. HOW TO APPLY ONLINE/OFFLINE (CSC center, state portals)

            Respond completely in language: "$language". Use structured, readable, polite, and encouraging tone.
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            systemInstruction = Content(parts = listOf(Part(text = "You are a professional social scheme advisor for Indian farmers. Give rich structured content.")))
        )

        try {
            val response = api.generateContent("gemini-3.5-flash", apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: getLocalBackupSchemeEligibility(landHolding, state, cropCategory, income, language)
        } catch (e: Exception) {
            Log.e(TAG, "Scheme eligibility query failed", e)
            getLocalBackupSchemeEligibility(landHolding, state, cropCategory, income, language)
        }
    }

    fun getLocalBackupSchemeEligibility(
        landHolding: String,
        state: String,
        cropCategory: String,
        income: String,
        language: String
    ): String {
        val isSmall = landHolding.lowercase().contains("small")
        
        val pmKisanEligible = if (isSmall) "Eligible (योग्य) - ₹6,000 yearly in 3 splits" else "Eligible (योग्य) - Subject to land criteria exclusions"
        val pmfbyPremium = if (cropCategory.lowercase().contains("horticulture") || cropCategory.lowercase().contains("fruit")) "5% premium" else "1.5% to 2% premium (Kharif/Rabi)"
        val dripIrrigationSubsidy = if (isSmall) "80% to 90% Government Subsidy" else "50% to 60% Subsidy"

        val details = when (language) {
            "hi" -> """
                📋 **सरकारी योजना पात्रता रिपोर्ट ($state)**
                
                किसान प्रोफाइल: जोत का आकार: $landHolding, श्रेणी: $cropCategory
                
                1. **पात्र योजनाएं और लाभ:**
                   - **PM-KISAN:** $pmKisanEligible. सीधा बैंक ट्रांसफर लाभ।
                   - **PM फसल बीमा योजना (PMFBY):** फसल सुरक्षा केवल $pmfbyPremium पर उपलब्ध है।
                   - **पीएम कृषि सिंचाई योजना (PMKSY):** सूक्ष्म सिंचाई (टपक सिंचाई) पर **$dripIrrigationSubsidy** उपलब्ध है।
                   - **किसान क्रेडिट कार्ड (KCC):** ₹3 लाख तक का कृषि ऋण मात्र 4% ब्याज दर पर (समय पर भुगतान करने पर)।
                
                2. **आवश्यक दस्तावेज:**
                   - आधार कार्ड, भूमि का स्वामित्व रिकॉर्ड (7/12 उतारा, खतौनी), बैंक पासबुक, फसल बुवाई प्रमाण पत्र।
                
                3. **आवेदन प्रक्रिया:**
                   - अपने नजदीकी सीएससी (CSC) डिजिटल सेवा केंद्र पर जाएं या पीएम किसान पोर्टल (pmkisan.gov.in) पर ऑनलाइन आवेदन करें।
            """.trimIndent()
            "mr" -> """
                📋 **शासकीय योजना पात्रता अहवाल ($state)**
                
                शेतकरी प्रोफाइल: जमीन धारण क्षेत्र: $landHolding, पीक प्रकार: $cropCategory
                
                1. **पात्र योजना आणि मिळणारे लाभ:**
                   - **PM-KISAN:** $pmKisanEligible. थेट बँक खात्यात रक्कम जमा होणार.
                   - **पंतप्रधान पीक विमा योजना (PMFBY):** केवळ $pmfbyPremium भरून पीक विमा संरक्षण.
                   - **PM कृषी सिंचन योजना (PMKSY):** ठिबक किंवा तुषार सिंचनासाठी **$dripIrrigationSubsidy** सवलत.
                   - **किसान क्रेडिट कार्ड (KCC):** ४% अल्प व्याजदराने ₹३ लाखांपर्यंत कृषी कर्ज उपलब्धता.
                
                2. **आवश्यक कागदपत्रे:**
                   - आधार कार्ड, ७/१२ आणि ८-अ उतारा, बँक खाते पासबुक, पीक पेरा प्रमाणपत्र.
                
                3. **अर्ज कसा करावा:**
                   - तुमच्या जवळच्या महा-ई-सेवा किंवा सीएससी (CSC) केंद्राला भेट द्या, अथवा अधिकृत राज्य शासनाच्या संकेतस्थळावर ऑनलाईन अर्ज करा.
            """.trimIndent()
            "te" -> """
                📋 **ప్రభుత్వ పథకాల అర్హత నివేదిక ($state)**
                
                రైతు ప్రొఫైల్: భూమి పరిమాణం: $landHolding, పంట వర్గం: $cropCategory
                
                1. **అర్హత కలిగిన పథకాలు & ప్రయోజనాలు:**
                   - **PM-KISAN:** $pmKisanEligible. నేరుగా రైతు ఖాతాలోకి జమ.
                   - **PM ఫసల్ బీమా యోజన (PMFBY):** కేవలం $pmfbyPremium తో పంట భీమా రక్షణ.
                   - **PM కృషి సంచాయీ యోజన (PMKSY):** సూక్ష్మ నీటి పారుదల (డ్రిప్) పై **$dripIrrigationSubsidy** సబ్సిడీ.
                   - **కిసాన్ క్రెడిట్ కార్డ్ (KCC):** కేవలం 4% వడ్డీతో ₹3 లక్షల వరకు పంట రుణం.
                
                2. **అవసరమైన పత్రాలు:**
                   - ఆధార్ కార్డ్, పట్టాదార్ పాస్ పుస్తకం (భూమి రికార్డులు), బ్యాంక్ ఖాతా పుస్తకం, పంట సాగు ధృవీకరణ పత్రం.
                
                3. **దరఖాస్తు విధానం:**
                   - మీ సమీప మీసేవా (Meeseva) లేదా CSC డిజిటల్ సేవా కేంద్రంలో దరఖాస్తు చేసుకోవచ్చు లేదా pmkisan.gov.in లో ఆన్‌లైన్ దరఖాస్తు చేయవచ్చు.
            """.trimIndent()
            "ta" -> """
                📋 **அரசு நலத்திட்ட தகுதி அறிக்கை ($state)**
                
                விவசாயி சுயவிவரம்: நில அளவு: $landHolding, பயிர் வகை: $cropCategory
                
                1. **தகுதியுள்ள திட்டங்கள் & நன்மைகள்:**
                   - **PM-KISAN:** $pmKisanEligible. நேரடி வங்கி கணக்கு மாற்று நன்மை.
                   - **பயிர் காப்பீட்டுத் திட்டம் (PMFBY):** வெறும் $pmfbyPremium பிரீமியத்தில் பயிர் பாதுகாப்பு காப்பீடு.
                   - **நுண்ணீர் பாசனத் திட்டம் (PMKSY):** சொட்டு நீர் பாசனத்திற்கு **$dripIrrigationSubsidy** மானியம்.
                   - **கிசான் கிரெடிட் கார்டு (KCC):** மிகக் குறைந்த 4% வட்டியில் ₹3 லட்சம் வரை பயிர்க் கடன்.
                
                2. **தேவையான ஆவணங்கள்:**
                   - ஆதார் அட்டை, நில பட்டா/சிட்டா நகல், வங்கி கணக்கு புத்தகம், பயிர் சாகுபடி சான்றிதழ்.
                
                3. **விண்ணப்பிக்கும் முறை:**
                   - உங்கள் அருகிலுள்ள அரசு பொது சேவை மையம் (CSC) அல்லது உழவன் செயலி மூலம் விண்ணப்பிக்கலாம்.
            """.trimIndent()
            else -> """
                📋 **Government Scheme Eligibility Report ($state)**
                
                Farmer Profile: Land Size: $landHolding, Crop Class: $cropCategory
                
                1. **Eligible Schemes & Direct Benefits:**
                   - **PM-KISAN:** $pmKisanEligible. Direct bank transfer of ₹6,000 annually.
                   - **PM Fasal Bima Yojana (PMFBY):** Secure crop insurance coverage at just $pmfbyPremium.
                   - **Pradhan Mantri Krishi Sinchayee Yojana (PMKSY):** Avail **$dripIrrigationSubsidy** on modern drip/micro-irrigation equipment setup.
                   - **Kisan Credit Card (KCC):** Access short-term crop production credit up to ₹3 Lakhs at only 4% interest rate per annum (upon timely repayments).
                
                2. **Prerequisite Documents Checklist:**
                   - Aadhaar Card, Land Records (7/12, Khatauni, Patta), Bank Passbook copy, Crop Sowing Certificate from local Patwari.
                
                3. **Application Roadmap:**
                   - Visit your nearest Common Service Center (CSC) / Digital Seva Kendra, or apply online on pmkisan.gov.in and respective state portals.
            """.trimIndent()
        }
        return details
    }

    suspend fun queryCropDiseaseDetector(
        bitmap: android.graphics.Bitmap,
        language: String = "en"
    ): String = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext getLocalBackupDiseaseAnalysis(language)
        }

        val outputStream = java.io.ByteArrayOutputStream()
        bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 80, outputStream)
        val base64Data = android.util.Base64.encodeToString(outputStream.toByteArray(), android.util.Base64.NO_WRAP)

        val systemPrompt = """
            You are KrishiMitra, an expert Plant Pathologist and Agronomist.
            Analyze the provided image of a crop leaf/plant to identify potential diseases, nutritional deficiencies, or pest damage.
            Structure your response with:
            1. DIAGNOSED ISSUE: State the name of the disease, deficiency, or pest (in English and $language translation).
            2. CERTAINTY LEVEL: Estimate diagnostic certainty (e.g., High, Medium, Low) based on visual features.
            3. SYMPTOMS SEEN: Describe the observed lesions, discolorations, or deformities.
            4. BIOLOGICAL REMEDIES: Low-cost, organic treatments (e.g., Neem oil, ash dusting, organic compost teas).
            5. CHEMICAL REMEDIES: Safe, approved chemical recommendations (e.g., specific fungicides/insecticides) with precise dilution/safety precautions, or a recommendation to consult a local Krishi Vigyan Kendra (KVK) officer.
            6. FUTURE PREVENTION TIPS: Cultural practices (crop rotation, proper spacing, sanitation).

            Respond completely in the language: "$language". Keep the format clean, well-spaced, and easy to read for a farmer.
        """.trimIndent()

        val prompt = "Please analyze this crop/leaf image for any diseases or damage."

        val request = GenerateContentRequest(
            contents = listOf(
                Content(
                    parts = listOf(
                        Part(text = prompt),
                        Part(inlineData = InlineData(mimeType = "image/jpeg", data = base64Data))
                    )
                )
            ),
            systemInstruction = Content(parts = listOf(Part(text = systemPrompt)))
        )

        try {
            val response = api.generateContent("gemini-3.5-flash", apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: getLocalBackupDiseaseAnalysis(language)
        } catch (e: Exception) {
            Log.e(TAG, "Crop disease detection failed via Gemini API", e)
            getLocalBackupDiseaseAnalysis(language)
        }
    }

    fun getLocalBackupDiseaseAnalysis(language: String): String {
        return when (language) {
            "hi" -> """
                🍁 **कृषि रोग पहचानकर्ता (ऑफ़लाइन स्थानीय सैंडबॉक्स मोड)**
                
                *रियल-टाइम एआई विश्लेषण के लिए कृपया एआई स्टूडियो के सीक्रेट्स पैनल में `GEMINI_API_KEY` सेट करें।*
                
                सैंडबॉक्स डेटा के आधार पर संभावित विश्लेषण:
                
                1. **संभावित रोग (Diagnosed Issue):**
                   - अर्ली ब्लाइट (Tomato Early Blight) / पत्ती धब्बा रोग (Leaf Spot Disease)
                   
                2. **निश्चितता का स्तर (Certainty Level):**
                   - मध्यम (Medium - स्थानीय सैंडबॉक्स सिम्युलेटर)
                   
                3. **देखे गए लक्षण (Symptoms Seen):**
                   - पत्ती पर गाढ़े भूरे या काले रंग के चक्राकार छल्ले (Concentric Rings / Target Board symptoms) दिखाई दे रहे हैं। निचले पत्तों पर पीलापन शुरू हो गया है।
                   
                4. **जैविक उपचार (Biological Remedies):**
                   - प्रभावित पत्तियों को तुरंत तोड़कर खेत से दूर नष्ट या जमीन में दबा दें।
                   - सूडोमोनास फ्लोरोसेंस (Pseudomonas fluorescens) तरल @ 5-10 मिली प्रति लीटर पानी में मिलाकर छिड़काव करें।
                   - नीम का तेल (Neem Oil @ 1500 ppm) 5 मिली प्रति लीटर छिड़कें।
                   
                5. **रासायनिक उपचार (Chemical Remedies):**
                   - कॉपर ऑक्सीक्लोराइड (Copper Oxychloride) @ 2.5 ग्राम प्रति लीटर या मैन्कोजेब (Mancozeb) @ 2 ग्राम प्रति लीटर पानी में मिलाकर घोल का छिड़काव करें।
                   - गंभीर रोग फैलने पर नजदीकी कृषि विज्ञान केंद्र (KVK) के अधिकारी से संपर्क करें।
                   
                6. **भविष्य के लिए सुरक्षा उपाय (Future Prevention):**
                   - फसल चक्र (Crop Rotation) का पालन करें।
                   - पौधों के बीच उचित दूरी (Proper spacing) रखें ताकि हवा का प्रवाह और सूर्य का प्रकाश अच्छी तरह मिले।
            """.trimIndent()
            "mr" -> """
                🍁 **पीक रोग ओळख यंत्र (ऑफलाइन स्थानिक सँडबॉक्स मोड)**
                
                *रिअल-टाइम एआय विश्लेषणासाठी कृपया एआय स्टुडिओमधील सिक्रेट्स पॅनेलमध्ये `GEMINI_API_KEY` सेट करा.*
                
                Sँडबॉक्स डेटावर आधारित संभाव्य विश्लेषण:
                
                1. **संभाव्य रोग (Diagnosed Issue):**
                   - टॉमॅटोवरील लवकर येणारा करपा (Early Blight) / पानावरील ठिपके (Leaf Spot)
                   
                2. **निश्चिततेची पातळी (Certainty Level):**
                   - मध्यम (Medium - स्थानिक सँडबॉक्स सिम्युलेटर)
                   
                3. **दिसून आलेली लक्षणे (Symptoms Seen):**
                   - पानांवर गोलाकार तपकिरी किंवा काळे ठिपके दिसत आहेत. खालची पाने पिवळी पडू लागली आहेत.
                   
                4. **जैविक उपाय (Biological Remedies):**
                   - बाधित पाने तात्काळ काढून नष्ट करा.
                   - सुडोमोनास फ्लोरोसन्स (Pseudomonas fluorescens) ५ ग्रॅम प्रति लीटर पाण्यात मिसळून फवारणी करा.
                   - निंबोळी अर्क (Neem oil @ 1500 ppm) ५ मिली प्रति लीटर या प्रमाणात फवारणी करा.
                   
                5. **रासायनिक उपाय (Chemical Remedies):**
                   - कॉपर ऑक्सीक्लोराईड (Copper Oxychloride) २.५ ग्रॅम किंवा मँकोझेब (Mancozeb) २ ग्रॅम प्रति लीटर पाण्यात मिसळून फवारणी करा.
                   - रोगाचा प्रादुर्भाव जास्त असल्यास जवळच्या कृषी विज्ञान केंद्रातील अधिकाऱ्यांचा सल्ला घ्यावा.
                   
                6. **भविष्यासाठी प्रतिबंधात्मक उपाय (Future Prevention):**
                   - पिकांची फेरपालट (Crop rotation) करावी.
                   - हवा खेळती राहण्यासाठी दोन रोपांमध्ये योग्य अंतर ठेवावे.
            """.trimIndent()
            "te" -> """
                🍁 **పంట వ్యాధి నిర్ధారణ (ఆఫ్‌ライン లోకల్ శాండ్‌బాక్స్ మోడ్)**
                
                *నిజ సమయ AI విశ్లేషణ కోసం దయచేసి AI స్టూడియోలోని సీక్రెట్స్ ప్యానెల్‌లో `GEMINI_API_KEY` ని సెట్ చేయండి.*
                
                శాండ్‌బాక్స్ డేటా ఆధారంగా అంచనా వేసిన విశ్లేషణ:
                
                1. **వ్యాధి నిర్ధారణ (Diagnosed Issue):**
                   - ముందస్తు తెగులు (Tomato Early Blight) / ఆకు మచ్చ తెగులు (Leaf Spot Disease)
                   
                2. **ఖచ్చితత్వ స్థాయి (Certainty Level):**
                   - మధ్యస్థం (Medium - లోకల్ శాండ్‌బాక్స్ సిమ్యులేటర్)
                   
                3. **గమనించిన లక్షణాలు (Symptoms Seen):**
                   - ఆకులపై గుండ్రటి గోధుమ రంగు మచ్చలు ఉన్నాయి. కింది ఆకులు పసుపు రంగులోకి మారుతున్నాయి.
                   
                4. **జీవ నియంత్రణ చర్యలు (Biological Remedies):**
                   - సోకిన ఆకులను వెంటనే తెంపి దూరంగా పారవేయండి లేదా కాల్చివేయండి.
                   - సుదూమోనాస్ ఫ్లోరోసెన్స్ (Pseudomonas fluorescens) 5 గ్రాములు ఒక లీటర్ నీటికి కలిపి పిచికారీ చేయండి.
                   - వేప నూనె (Neem oil @ 1500 ppm) 5 మి.లీ లీటర్ నీటికి కలిపి చల్లండి.
                   
                5. **రసాయన నివారణ చర్యలు (Chemical Remedies):**
                   - కాపర్ ఆక్సిక్లోరైడ్ (Copper Oxychloride) 2.5 గ్రా లేదా మాంకోజెబ్ (Mancozeb) 2 గ్రా లీటర్ నీటికి కలిపి పిచికారీ చేయండి.
                   - తీవ్రత ఎక్కువగా ఉంటే స్థానిక కృషి విజ్ఞాన కేంద్రం (KVK) అధికారులను సంప్రదించండి.
                   
                6. **భవిష్య నివారణ చిట్కాలు (Future Prevention):**
                   - పంట మార్పిడి (Crop rotation) పద్ధతులను పాటించండి.
                   - మొక్కల మధ్య తగిన దూరం ఉండేలా చూసుకోండి.
            """.trimIndent()
            "ta" -> """
                🍁 **பயிர் நோய் கண்டறிதல் (ஆஃப்லைன் உள்ளூர் சாண்ட்பாக்ஸ் பயன்முறை)**
                
                *உண்மையான AI பகுப்பாய்விற்கு தயவுசெய்து AI ஸ்டுடியோவின் ரகசியங்கள் பேனலில் `GEMINI_API_KEY` ஐ அமைக்கவும்.*
                
                சாண்ட்பாக்ஸ் தரவு அடிப்படையிலான பகுப்பாய்வு:
                
                1. **கண்டறியப்பட்ட நோய் (Diagnosed Issue):**
                   - தக்காளி ஆரம்பக்கால கருகல் நோய் (Early Blight) / இலைப்புள்ளி நோய் (Leaf Spot Disease)
                   
                2. **உறுதி நிலை (Certainty Level):**
                   - நடுத்தர (Medium - உள்ளூர் சாண்ட்பாக்ஸ் சிமுலேட்டர்)
                   
                3. **கண்டறியப்பட்ட அறிகுறிகள் (Symptoms Seen):**
                   - இலைகளில் வட்ட வடிவ பழுப்பு நிற வளையங்கள் காணப்படுகின்றன. கீழ் இலைகள் மஞ்சள் நிறமாக மாறத் தொடங்கியுள்ளன.
                   
                4. **இயற்கை தீர்வுகள் (Biological Remedies):**
                   - பாதிக்கப்பட்ட இலைகளை உடனடியாக அகற்றி அழித்து விடவும்.
                   - சூடோமோனாஸ் புளோரசன்ஸ் (Pseudomonas fluorescens) 5 கிராம் ஒரு லிட்டர் தண்ணீரில் கலந்து தெளிக்கவும்.
                   - வேப்ப எண்ணெய் (Neem oil @ 1500 ppm) 5 மி.லி ஒரு லிட்டர் நீரில் கலந்து தெளிக்கவும்.
                   
                5. **இரசாயன தீர்வுகள் (Chemical Remedies):**
                   - காப்பர் ஆக்ஸிகுளோரைடு (Copper Oxychloride) 2.5 கிராம் அல்லது மேங்கோசெப் (Mancozeb) 2 கிராம் ஒரு லிட்டர் தண்ணீரில் கலந்து தெளிக்கவும்.
                   - நோய் கடுமையாக இருந்தால் உள்ளூர் வேளாண் அறிவியல் மைய (KVK) அதிகாரியை அணுகவும்.
                   
                6. **வருங்கால தடுப்பு முறைகள் (Future Prevention):**
                   - பயிர் சுழற்சி (Crop rotation) முறையை பின்பற்றவும்.
                   - செடிகளுக்கு இடையே போதிய இடைவெளி விடவும்.
            """.trimIndent()
            else -> """
                🍁 **Crop Disease Detector (Offline Local Sandbox Mode)**
                
                *For real-time AI image analysis, please set your `GEMINI_API_KEY` in the Secrets panel in AI Studio.*
                
                Visual diagnostics based on sandbox offline parameters:
                
                1. **Diagnosed Issue:**
                   - Early Blight (Tomato Early Blight) / Alternaria Leaf Spot
                   
                2. **Certainty Level:**
                   - Medium (Local Simulator)
                   
                3. **Symptoms Seen:**
                   - Leaves showing concentric target-board dark brown ring lesions. Mild chlorosis (yellowing) beginning at the base leaves of the crop.
                   
                4. **Biological Remedies:**
                   - Prune and destroy lower diseased leaves immediately. Keep them far away from the field.
                   - Spray Pseudomonas fluorescens bio-agent liquid @ 10g/Liter or Trichoderma @ 5g/Liter.
                   - Apply cold-pressed Neem Oil (1500 ppm) at 5 ml/Liter with surfactant soap water.
                   
                5. **Chemical Remedies:**
                   - Spray Copper Oxychloride (COC 50% WP) @ 2.5g/Liter or Mancozeb @ 2g/Liter of clean water.
                   - For severe outbreaks, immediately consult your local KVK (Krishi Vigyan Kendra) extension office.
                   
                6. **Future Prevention Tips:**
                   - Practice strict crop rotation (avoid planting Solanaceous crops in consecutive seasons).
                   - Implement wider plant spacing to allow optimal air movement and lower humidity in the foliage.
            """.trimIndent()
        }
    }
}

data class AiResponse(
    val text: String,
    val usedGrounding: Boolean,
    val sources: List<String> = emptyList()
)
