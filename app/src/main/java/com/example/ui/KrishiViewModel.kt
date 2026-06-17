package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.network.AiResponse
import com.example.network.GeminiService
import com.example.network.KrishiWeather
import com.example.network.WeatherService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class KrishiViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application, viewModelScope)
    private val profileDao = db.profileDao()
    private val farmDao = db.farmDao()
    private val cropDao = db.userCropDao()
    private val messageDao = db.chatMessageDao()
    private val alertDao = db.alertDao()

    // --- State Streams ---

    val activeProfile: StateFlow<ProfileEntity?> = profileDao.getProfileFlow("default_user")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val cropsList: StateFlow<List<UserCropEntity>> = cropDao.getAllCropsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val farmsList: StateFlow<List<FarmEntity>> = farmDao.getAllFarmsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatHistory: StateFlow<List<ChatMessageEntity>> = messageDao.getMessagesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val alertsList: StateFlow<List<AlertEntity>> = alertDao.getAllAlertsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Dynamic UI State Streams ---

    private val _currentWeather = MutableStateFlow<KrishiWeather?>(null)
    val currentWeather: StateFlow<KrishiWeather?> = _currentWeather

    private val _isComputingAi = MutableStateFlow(false)
    val isComputingAi: StateFlow<Boolean> = _isComputingAi

    private val _aiSelectionMode = MutableStateFlow("Standard") // "Standard" or "Diagnostic"
    val aiSelectionMode: StateFlow<String> = _aiSelectionMode

    private val _syncServerStatus = FirebaseManager.syncStatus
    val syncServerStatus: StateFlow<String> = _syncServerStatus

    // Subscription gate & tracking
    private val _isPremium = MutableStateFlow(false)
    val isPremium: StateFlow<Boolean> = _isPremium

    private val _dailyQueryCount = MutableStateFlow(0)
    val dailyQueryCount: StateFlow<Int> = _dailyQueryCount

    // Admin Metrics
    val adminActiveFarmers = MutableStateFlow(142)
    val adminConversionRate = MutableStateFlow(12.4f)
    val adminAlertOpenRate = MutableStateFlow(84)
    val adminTotalQuestionsToday = MutableStateFlow(482)

    init {
        // Init Firebase
        FirebaseManager.initialize(application)

        // Listen for profile changes to reload location-based weather
        viewModelScope.launch {
            activeProfile.collect { profile ->
                if (profile != null) {
                    _isPremium.value = (profile.plan == "premium")
                    loadWeatherForProfile(profile)
                } else {
                    // Populate a standard default Nagpur profile if none exists
                    val defaultProf = ProfileEntity(
                        id = "default_user",
                        fullName = "Rajesh Kumar",
                        phone = "+91 9876543210",
                        language = "hi",
                        state = "Maharashtra",
                        district = "Nagpur",
                        village = "Umred",
                        latitude = 20.8504,
                        longitude = 79.3245
                    )
                    profileDao.insertProfile(defaultProf)
                    loadWeatherForProfile(defaultProf)
                }
            }
        }
    }

    private fun loadWeatherForProfile(profile: ProfileEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val weather = WeatherService.fetchWeather(
                state = profile.state,
                district = profile.district,
                village = profile.village
            )
            _currentWeather.value = weather
        }
    }

    // --- Profile Actions ---

    fun updateProfileInfo(
        fullName: String,
        phone: String,
        language: String,
        state: String,
        district: String,
        village: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val current = activeProfile.value ?: return@launch
            val updated = current.copy(
                fullName = fullName,
                phone = phone,
                language = language,
                state = state,
                district = district,
                village = village
            )
            profileDao.insertProfile(updated)
            FirebaseManager.syncProfileWithFirestore(updated)
        }
    }

    // --- Crop/Farm Actions ---

    fun addUserCrop(cropName: String, sowingDate: String, growthStage: String, season: String, acreage: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            val userCrop = UserCropEntity(
                id = UUID.randomUUID().toString(),
                userId = "default_user",
                cropName = cropName,
                sowingDate = sowingDate,
                growthStage = growthStage,
                season = season,
                acreage = acreage
            )
            cropDao.insertCrop(userCrop)
            FirebaseManager.syncCropWithFirestore(userCrop)
        }
    }

    fun deleteUserCrop(crop: UserCropEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            cropDao.deleteCrop(crop)
            FirebaseManager.removeCropFromFirestore(crop.id)
        }
    }

    // --- Weather Alert Actions ---

    fun insertCustomAlert(type: String, title: String, message: String, severity: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val newAlert = AlertEntity(
                id = UUID.randomUUID().toString(),
                userId = "default_user",
                type = type,
                title = title,
                message = message,
                severity = severity
            )
            alertDao.insertAlert(newAlert)
        }
    }

    fun markAlertAsRead(alertId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            alertDao.markAsRead(alertId)
        }
    }

    fun markAllAlertsRead() {
        viewModelScope.launch(Dispatchers.IO) {
            alertDao.markAllAsRead()
        }
    }

    fun deleteAlertItem(alert: AlertEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            alertDao.deleteAlert(alert)
        }
    }

    // --- AI Chat Core Logic ---

    fun toggleAiMode() {
        _aiSelectionMode.update { current ->
            if (current == "Standard") "Diagnostic" else "Standard"
        }
    }

    fun sendFarmerMessage(messageContent: String) {
        if (messageContent.trim().isEmpty()) return

        val profile = activeProfile.value ?: return
        val currentCrops = cropsList.value
        val weather = currentWeather.value

        // Check subscription gating rule
        if (!_isPremium.value && _dailyQueryCount.value >= 3) {
            viewModelScope.launch(Dispatchers.IO) {
                val warningMessage = ChatMessageEntity(
                    id = UUID.randomUUID().toString(),
                    userId = "default_user",
                    role = "assistant",
                    content = "⚠️ You have reached the limit of 3 free daily questions under your current plan. Please upgrade to the Premium plan in the Member Center to unlock unlimited AI chats, Disease Diagnostic Engine, and advanced weather advisories!",
                    timestamp = System.currentTimeMillis()
                )
                messageDao.insertMessage(warningMessage)
            }
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            // Save farmer message to database
            val userMsg = ChatMessageEntity(
                id = UUID.randomUUID().toString(),
                userId = "default_user",
                role = "user",
                content = messageContent,
                timestamp = System.currentTimeMillis()
            )
            messageDao.insertMessage(userMsg)

            // Increment count
            _dailyQueryCount.update { it + 1 }
            adminTotalQuestionsToday.update { it + 1 }

            _isComputingAi.value = true

            // Gather context
            val cropsContext = if (currentCrops.isNotEmpty()) {
                currentCrops.joinToString(", ") { "${it.cropName} (${it.growthStage} stage)" }
            } else {
                "general farming background"
            }

            val weatherText = if (weather != null) {
                "${weather.temp}°C, humidity ${weather.humidity}%, condition: ${weather.description}"
            } else {
                "weather context unavailable"
            }

            val locationText = "${profile.village}, ${profile.district}, ${profile.state}"

            // Determine generation parameters
            val priorHistory = chatHistory.value
            val useDiagnostic = _aiSelectionMode.value == "Diagnostic"

            // Call Retrofit service
            val response: AiResponse = GeminiService.queryKrishiMitra(
                userInput = messageContent,
                language = profile.language,
                selectedCrop = cropsContext,
                locationText = locationText,
                weatherSummary = weatherText,
                useDeepDiagnostic = useDiagnostic,
                priorHistory = priorHistory
            )

            // Save assistant content
            val aiMsg = ChatMessageEntity(
                id = UUID.randomUUID().toString(),
                userId = "default_user",
                role = "assistant",
                content = response.text,
                timestamp = System.currentTimeMillis(),
                modelName = if (useDiagnostic) "gemini-3.1-pro-preview" else "gemini-3.5-flash",
                usedGrounding = response.usedGrounding,
                rawSearchSuggestions = response.sources.joinToString(", ")
            )
            messageDao.insertMessage(aiMsg)

            _isComputingAi.value = false
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            messageDao.clearHistory()
        }
    }

    // --- Razorpay Payment & Subscription logic ---

    fun triggerRazorpayUpgrade(callback: (Boolean) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            // Simulating Razorpay checkout verify API
            kotlinx.coroutines.delay(2000)
            val current = activeProfile.value
            if (current != null) {
                val premiumProfile = current.copy(
                    plan = "premium",
                    startedAt = System.currentTimeMillis(),
                    expiresAt = System.currentTimeMillis() + (365L * 24 * 60 * 60 * 1000) // 1 year
                )
                profileDao.insertProfile(premiumProfile)
                _isPremium.value = true
                FirebaseManager.syncProfileWithFirestore(premiumProfile)

                // Push a custom premium success alert notification
                val premiumAlert = AlertEntity(
                    id = UUID.randomUUID().toString(),
                    userId = "default_user",
                    type = "price",
                    title = "Premium Subscription Activated! 🎉",
                    message = "Congratulations! Your Razorpay purchase completed successfully. Unlimited AI advisory and crop diagnostic models are now unlocked.",
                    severity = "info"
                )
                alertDao.insertAlert(premiumAlert)

                // Update Admin Analytics state
                adminConversionRate.update { it + 0.5f }

                launch(Dispatchers.Main) {
                    callback(true)
                }
            } else {
                launch(Dispatchers.Main) {
                    callback(false)
                }
            }
        }
    }

    fun downgradeToFree() {
        viewModelScope.launch(Dispatchers.IO) {
            val current = activeProfile.value
            if (current != null) {
                val freeProfile = current.copy(
                    plan = "free",
                    startedAt = 0L,
                    expiresAt = 0L
                )
                profileDao.insertProfile(freeProfile)
                _isPremium.value = false
                FirebaseManager.syncProfileWithFirestore(freeProfile)
            }
        }
    }
}
