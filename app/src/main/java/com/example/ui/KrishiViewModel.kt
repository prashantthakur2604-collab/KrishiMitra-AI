package com.example.ui

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import android.location.Geocoder
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.MainActivity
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
    private val orderDao = db.orderDao()
    private val reviewDao = db.productReviewDao()

    // --- State Streams ---

    val activeProfile: StateFlow<ProfileEntity?> = profileDao.getProfileFlow("default_user")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allProfilesList: StateFlow<List<ProfileEntity>> = profileDao.getAllProfilesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cropsList: StateFlow<List<UserCropEntity>> = cropDao.getAllCropsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val farmsList: StateFlow<List<FarmEntity>> = farmDao.getAllFarmsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatHistory: StateFlow<List<ChatMessageEntity>> = messageDao.getMessagesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val alertsList: StateFlow<List<AlertEntity>> = alertDao.getAllAlertsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ordersList: StateFlow<List<ProductOrderEntity>> = orderDao.getAllOrdersFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getReviewsForProduct(productId: String): Flow<List<ProductReviewEntity>> {
        return reviewDao.getReviewsForProductFlow(productId)
    }

    fun submitReview(productId: String, farmerName: String, rating: Int, comment: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val review = ProductReviewEntity(
                id = UUID.randomUUID().toString(),
                productId = productId,
                farmerName = farmerName.trim().ifBlank { "Farmer Mitra" },
                rating = rating,
                comment = comment.trim(),
                timestamp = System.currentTimeMillis()
            )
            reviewDao.insertReview(review)
        }
    }

    // --- Dynamic UI State Streams ---

    private val _currentWeather = MutableStateFlow<KrishiWeather?>(null)
    val currentWeather: StateFlow<KrishiWeather?> = _currentWeather

    private val _activePushNotification = MutableStateFlow<AlertEntity?>(null)
    val activePushNotification: StateFlow<AlertEntity?> = _activePushNotification

    private val _productInquiryToast = MutableStateFlow<String?>(null)
    val productInquiryToast: StateFlow<String?> = _productInquiryToast.asStateFlow()

    private val _navigateToTab = MutableSharedFlow<Int>(extraBufferCapacity = 1)
    val navigateToTab = _navigateToTab.asSharedFlow()

    fun requestTabSwitch(tabIndex: Int) {
        _navigateToTab.tryEmit(tabIndex)
    }

    fun showProductInquiryToast(productName: String) {
        _productInquiryToast.value = productName
    }

    fun dismissProductInquiryToast() {
        _productInquiryToast.value = null
    }

    private val _weatherSimulationMode = MutableStateFlow<String?>(null)
    val weatherSimulationMode: StateFlow<String?> = _weatherSimulationMode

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

    // --- Product Inventory States and Logic ---
    private val defaultProductStocks = mapOf(
        "aeroponic_tower_stand" to 25,
        "submersible_mist_pump" to 40,
        "misting_nozzles_12" to 120,
        "hydroponic_net_pots" to 200,
        "liquid_nutrient_ab" to 60,
        "flexible_hose_50" to 15,
        "drip_lateral_100" to 35,
        "digital_soil_tester" to 18,
        "organic_vermicompost" to 50,
        "seed_sowing_machine" to 12
    )

    private val _productStock = MutableStateFlow<Map<String, Int>>(emptyMap())
    val productStock: StateFlow<Map<String, Int>> = _productStock.asStateFlow()

    private val _customProductPrices = MutableStateFlow<Map<String, Double>>(emptyMap())
    val customProductPrices: StateFlow<Map<String, Double>> = _customProductPrices.asStateFlow()

    // --- Customer Inquiry States and Logic ---
    private val _customerInquiries = MutableStateFlow<List<CustomerInquiry>>(emptyList())
    val customerInquiries: StateFlow<List<CustomerInquiry>> = _customerInquiries.asStateFlow()

    fun updateProductStock(productId: String, newStock: Int) {
        val currentStock = _productStock.value.toMutableMap()
        val finalStock = newStock.coerceAtLeast(0)
        currentStock[productId] = finalStock
        _productStock.value = currentStock
        prefs.edit().putInt("stock_$productId", finalStock).apply()
    }

    fun updateProductPrice(productId: String, newPrice: Double) {
        val currentPrices = _customProductPrices.value.toMutableMap()
        val finalPrice = newPrice.coerceAtLeast(0.0)
        currentPrices[productId] = finalPrice
        _customProductPrices.value = currentPrices
        prefs.edit().putFloat("custom_price_$productId", finalPrice.toFloat()).apply()
    }

    private fun loadInquiries() {
        val inquiriesSet = prefs.getStringSet("customer_inquiries_v1", null)
        if (inquiriesSet == null) {
            val seedInquiries = listOf(
                CustomerInquiry(
                    id = "inq_1",
                    farmerName = "Rajesh Kumar",
                    productName = "Aeroponic Vertical Tower Stand",
                    message = "Can I grow tomatoes on this tower stand? How often should the mist pump run during the day?",
                    timestamp = System.currentTimeMillis() - 7200000,
                    status = "Pending"
                ),
                CustomerInquiry(
                    id = "inq_2",
                    farmerName = "Suresh Patil",
                    productName = "Premium Liquid Nutrient A & B",
                    message = "What is the optimal mixing ratio for leafy greens vs strawberries? Should I adjust pH before mixing?",
                    timestamp = System.currentTimeMillis() - 14400000,
                    status = "Pending"
                ),
                CustomerInquiry(
                    id = "inq_3",
                    farmerName = "Mahesh Deshmukh",
                    productName = "Handheld Easy-Seed Sower",
                    message = "Does this support sowing small seeds like mustard and sesame? Is the spacing fully adjustable?",
                    timestamp = System.currentTimeMillis() - 28800000,
                    status = "Resolved"
                )
            )
            saveInquiriesList(seedInquiries)
        } else {
            val list = inquiriesSet.mapNotNull { CustomerInquiry.deserialize(it) }
                .sortedByDescending { it.timestamp }
            _customerInquiries.value = list
        }
    }

    private fun saveInquiriesList(list: List<CustomerInquiry>) {
        _customerInquiries.value = list.sortedByDescending { it.timestamp }
        val stringSet = list.map { it.serialize() }.toSet()
        prefs.edit().putStringSet("customer_inquiries_v1", stringSet).apply()
    }

    fun submitProductInquiry(productId: String, productName: String, messageText: String) {
        sendFarmerMessage(messageText)

        val profileName = activeProfile.value?.fullName ?: "Rajesh Kumar"
        val newInquiry = CustomerInquiry(
            id = UUID.randomUUID().toString(),
            farmerName = profileName,
            productName = productName,
            message = messageText,
            timestamp = System.currentTimeMillis(),
            status = "Pending"
        )
        val currentList = _customerInquiries.value.toMutableList()
        currentList.add(newInquiry)
        saveInquiriesList(currentList)

        showProductInquiryToast(productName)
    }

    fun resolveInquiry(inquiryId: String) {
        val currentList = _customerInquiries.value.map { inq ->
            if (inq.id == inquiryId) {
                inq.copy(status = "Resolved")
            } else {
                inq
            }
        }
        saveInquiriesList(currentList)
    }

    fun replyToInquiry(inquiryId: String, replyText: String) {
        if (replyText.trim().isEmpty()) return
        val inquiry = _customerInquiries.value.find { it.id == inquiryId } ?: return

        viewModelScope.launch(Dispatchers.IO) {
            val assistantMsg = ChatMessageEntity(
                id = UUID.randomUUID().toString(),
                userId = "default_user",
                role = "assistant",
                content = "👨‍🌾 **Krishi Expert Reply re: ${inquiry.productName}**:\n\n$replyText",
                timestamp = System.currentTimeMillis(),
                modelName = "Expert Advisor",
                usedGrounding = true
            )
            messageDao.insertMessage(assistantMsg)
        }

        val currentList = _customerInquiries.value.map { inq ->
            if (inq.id == inquiryId) {
                inq.copy(status = "Resolved")
            } else {
                inq
            }
        }
        saveInquiriesList(currentList)
    }

    // --- Price Tracking States and Logic ---
    private val prefs = application.getSharedPreferences("krishi_price_prefs", Context.MODE_PRIVATE)

    private val _trackedProductIds = MutableStateFlow<Set<String>>(
        prefs.getStringSet("tracked_products", emptySet()) ?: emptySet()
    )
    val trackedProductIds: StateFlow<Set<String>> = _trackedProductIds.asStateFlow()

    private val _discountedPrices = MutableStateFlow<Map<String, Double>>(emptyMap())
    val discountedPrices: StateFlow<Map<String, Double>> = _discountedPrices.asStateFlow()

    fun isProductPriceTracked(productId: String): Flow<Boolean> {
        return _trackedProductIds.map { it.contains(productId) }
    }

    fun togglePriceTracking(productId: String, productName: String, currentPrice: Double) {
        val currentSet = _trackedProductIds.value.toMutableSet()
        val wasTracked = currentSet.contains(productId)
        if (wasTracked) {
            currentSet.remove(productId)
            val currentDiscounts = _discountedPrices.value.toMutableMap()
            currentDiscounts.remove(productId)
            _discountedPrices.value = currentDiscounts
        } else {
            currentSet.add(productId)
            // Trigger an automatic simulated price drop in 5 seconds
            triggerSimulatedPriceDropAfterDelay(productId, productName, currentPrice)
        }
        _trackedProductIds.value = currentSet
        prefs.edit().putStringSet("tracked_products", currentSet).apply()
    }

    fun triggerSimulatedPriceDrop(productId: String, productName: String, currentPrice: Double) {
        viewModelScope.launch {
            simulatePriceDropAction(productId, productName, currentPrice)
        }
    }

    private fun triggerSimulatedPriceDropAfterDelay(productId: String, productName: String, currentPrice: Double) {
        viewModelScope.launch {
            kotlinx.coroutines.delay(5000)
            if (_trackedProductIds.value.contains(productId)) {
                simulatePriceDropAction(productId, productName, currentPrice)
            }
        }
    }

    private suspend fun simulatePriceDropAction(productId: String, productName: String, currentPrice: Double) {
        val alreadyDropped = _discountedPrices.value.containsKey(productId)
        if (alreadyDropped) return

        val newPrice = (currentPrice * 0.85).toInt().toDouble()
        val savings = (currentPrice - newPrice).toInt()

        val currentDiscounts = _discountedPrices.value.toMutableMap()
        currentDiscounts[productId] = newPrice
        _discountedPrices.value = currentDiscounts

        val alertEntity = AlertEntity(
            id = UUID.randomUUID().toString(),
            userId = "default_user",
            type = "price",
            title = "Price Drop Alert: $productName",
            message = "Great news! The price of '$productName' has dropped by 15% from ₹${currentPrice.toInt()} to ₹${newPrice.toInt()} (Save ₹$savings)! Tap to open the shop.",
            severity = "info",
            isRead = false,
            createdAt = System.currentTimeMillis()
        )
        alertDao.insertAlert(alertEntity)
        _activePushNotification.value = alertEntity
        sendSystemNotification(alertEntity)
    }

    // --- Crop Disease Detector States ---
    private val _detectorResult = MutableStateFlow<String?>(null)
    val detectorResult: StateFlow<String?> = _detectorResult

    private val _isDetecting = MutableStateFlow(false)
    val isDetecting: StateFlow<Boolean> = _isDetecting

    private val _detectedImage = MutableStateFlow<android.graphics.Bitmap?>(null)
    val detectedImage: StateFlow<android.graphics.Bitmap?> = _detectedImage

    // Admin Metrics
    val adminActiveFarmers = MutableStateFlow(142)
    val adminConversionRate = MutableStateFlow(12.4f)
    val adminAlertOpenRate = MutableStateFlow(84)
    val adminTotalQuestionsToday = MutableStateFlow(482)

    init {
        // Initialize product stocks from preferences
        val stockMap = mutableMapOf<String, Int>()
        defaultProductStocks.forEach { (id, defaultQty) ->
            stockMap[id] = prefs.getInt("stock_$id", defaultQty)
        }
        _productStock.value = stockMap

        // Initialize custom prices
        val priceMap = mutableMapOf<String, Double>()
        defaultProductStocks.keys.forEach { id ->
            val customPrice = prefs.getFloat("custom_price_$id", -1f)
            if (customPrice > 0) {
                priceMap[id] = customPrice.toDouble()
            }
        }
        _customProductPrices.value = priceMap

        // Initialize customer inquiries
        loadInquiries()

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
                village = profile.village,
                latitude = profile.latitude,
                longitude = profile.longitude,
                simulationMode = _weatherSimulationMode.value
            )
            _currentWeather.value = weather

            // Push warnings dynamically
            weather.activeAlerts.forEach { wAlert ->
                val alreadyExists = alertsList.value.any { it.title == wAlert.title && !it.isRead }
                if (!alreadyExists) {
                    val alertType = when (wAlert.type) {
                        "HEAT" -> "heat_stress"
                        "RAIN" -> "heavy_rain"
                        "WIND" -> "high_winds"
                        else -> "weather"
                    }
                    val alertEntity = AlertEntity(
                        id = UUID.randomUUID().toString(),
                        userId = "default_user",
                        type = alertType,
                        title = wAlert.title,
                        message = wAlert.message,
                        severity = wAlert.severity.lowercase(java.util.Locale.ROOT),
                        isRead = false,
                        createdAt = System.currentTimeMillis()
                    )
                    alertDao.insertAlert(alertEntity)
                    _activePushNotification.value = alertEntity
                    sendSystemNotification(alertEntity)
                }
            }
        }
    }

    fun reloadWeather() {
        activeProfile.value?.let { profile ->
            loadWeatherForProfile(profile)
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

    fun dismissPushNotification() {
        _activePushNotification.value = null
    }

    fun updateProfileLocation(latitude: Double, longitude: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            val current = activeProfile.value ?: return@launch
            
            var village = current.village
            var district = current.district
            var state = current.state
            
            try {
                val context = getApplication<Application>()
                val geocoder = Geocoder(context, java.util.Locale.getDefault())
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(latitude, longitude, 1)
                val address = addresses?.firstOrNull()
                if (address != null) {
                    village = address.locality ?: address.subLocality ?: address.subAdminArea ?: current.village
                    district = address.subAdminArea ?: address.locality ?: current.district
                    state = address.adminArea ?: current.state
                    Log.d("KrishiViewModel", "Geocoded successfully to: $village, $district, $state")
                }
            } catch (e: Exception) {
                Log.e("KrishiViewModel", "Reverse geocoding failed: ${e.message}")
            }

            val updated = current.copy(
                latitude = latitude,
                longitude = longitude,
                village = village,
                district = district,
                state = state
            )
            profileDao.insertProfile(updated)
            FirebaseManager.syncProfileWithFirestore(updated)
        }
    }

    private fun sendSystemNotification(alert: AlertEntity) {
        val context = getApplication<Application>()
        val channelId = "weather_alerts_channel"
        val channelName = "Extreme Weather Alerts"
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(channelId, channelName, importance).apply {
                description = "Real-time alerts for extreme weather like heatwaves, heavy rain, or high winds"
            }
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 
            0, 
            intent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val iconRes = android.R.drawable.stat_sys_warning

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(iconRes)
            .setContentTitle(alert.title)
            .setContentText(alert.message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                Log.w("KrishiViewModel", "POST_NOTIFICATIONS permission not granted, skipping system alert notification.")
                return
            }
        }

        try {
            val notificationManager = NotificationManagerCompat.from(context)
            notificationManager.notify(alert.id.hashCode(), builder.build())
        } catch (e: Exception) {
            Log.e("KrishiViewModel", "Failed to show system notification", e)
        }
    }

    fun triggerWeatherSimulation(mode: String?) {
        _weatherSimulationMode.value = mode
        val profile = activeProfile.value ?: return
        loadWeatherForProfile(profile)
    }

    fun detectCropDisease(bitmap: android.graphics.Bitmap) {
        _detectedImage.value = bitmap
        _isDetecting.value = true
        _detectorResult.value = null
        
        viewModelScope.launch {
            try {
                val language = activeProfile.value?.language ?: "en"
                val result = GeminiService.queryCropDiseaseDetector(bitmap, language)
                _detectorResult.value = result
            } catch (e: Exception) {
                _detectorResult.value = "Error during disease analysis: ${e.localizedMessage}. Please try again."
            } finally {
                _isDetecting.value = false
            }
        }
    }

    fun clearDetectorState() {
        _detectedImage.value = null
        _detectorResult.value = null
        _isDetecting.value = false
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

    // --- Crop Advisory Actions & States ---
    private val _advisoryResult = MutableStateFlow<String?>(null)
    val advisoryResult: StateFlow<String?> = _advisoryResult

    private val _isGeneratingAdvisory = MutableStateFlow(false)
    val isGeneratingAdvisory: StateFlow<Boolean> = _isGeneratingAdvisory

    fun generateCropAdvisory(cropName: String, soilType: String, ph: Double, irrigation: String, season: String) {
        if (cropName.trim().isEmpty() || soilType.trim().isEmpty()) return
        
        viewModelScope.launch(Dispatchers.IO) {
            _isGeneratingAdvisory.value = true
            val profile = activeProfile.value
            val location = if (profile != null) {
                "${profile.village}, ${profile.district}, ${profile.state}"
            } else {
                "Umred, Nagpur, Maharashtra"
            }
            val lang = profile?.language ?: "en"
            
            val response = com.example.network.GeminiService.queryCropAdvisory(
                cropName = cropName,
                soilType = soilType,
                ph = ph,
                irrigation = irrigation,
                season = season,
                location = location,
                language = lang
            )
            _advisoryResult.value = response.text
            _isGeneratingAdvisory.value = false
        }
    }

    fun clearAdvisoryResult() {
        _advisoryResult.value = null
    }

    // --- Mandi Price Advisor State ---
    private val _mandiAdviceResult = MutableStateFlow<String?>(null)
    val mandiAdviceResult: StateFlow<String?> = _mandiAdviceResult

    private val _isGeneratingMandiAdvice = MutableStateFlow(false)
    val isGeneratingMandiAdvice: StateFlow<Boolean> = _isGeneratingMandiAdvice

    fun generateMandiAdvisory(mandiName: String, cropName: String, currentPrice: Double) {
        if (mandiName.trim().isEmpty() || cropName.trim().isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            _isGeneratingMandiAdvice.value = true
            val lang = activeProfile.value?.language ?: "en"
            val result = com.example.network.GeminiService.queryMandiAdvice(
                mandiName = mandiName,
                cropName = cropName,
                currentPrice = currentPrice,
                language = lang
            )
            _mandiAdviceResult.value = result
            _isGeneratingMandiAdvice.value = false
        }
    }

    fun clearMandiAdvice() {
        _mandiAdviceResult.value = null
    }

    // --- Government Schemes Advisor State ---
    private val _schemeEligibilityResult = MutableStateFlow<String?>(null)
    val schemeEligibilityResult: StateFlow<String?> = _schemeEligibilityResult

    private val _isCheckingScheme = MutableStateFlow(false)
    val isCheckingScheme: StateFlow<Boolean> = _isCheckingScheme

    fun checkGovernmentSchemeEligibility(landHolding: String, state: String, cropCategory: String, income: String) {
        if (state.trim().isEmpty() || cropCategory.trim().isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            _isCheckingScheme.value = true
            val lang = activeProfile.value?.language ?: "en"
            val result = com.example.network.GeminiService.querySchemeEligibility(
                landHolding = landHolding,
                state = state,
                cropCategory = cropCategory,
                income = income,
                language = lang
            )
            _schemeEligibilityResult.value = result
            _isCheckingScheme.value = false
        }
    }

    fun clearSchemeEligibility() {
        _schemeEligibilityResult.value = null
    }

    fun toggleFarmerPlan(profileId: String, currentPlan: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val profile = profileDao.getProfile(profileId) ?: return@launch
            val updatedPlan = if (currentPlan == "premium") "free" else "premium"
            val updated = profile.copy(plan = updatedPlan)
            profileDao.insertProfile(updated)
            FirebaseManager.syncProfileWithFirestore(updated)
            
            if (profileId == "default_user") {
                _isPremium.value = (updatedPlan == "premium")
            }
        }
    }

    fun placeOrder(productsJson: String, totalAmount: Double, discountAmount: Double, shippingAddress: String, paymentMethod: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val order = ProductOrderEntity(
                orderId = "KM-" + UUID.randomUUID().toString().substring(0, 8).uppercase(java.util.Locale.ROOT),
                userId = "default_user",
                productsJson = productsJson,
                totalAmount = totalAmount,
                discountAmount = discountAmount,
                shippingAddress = shippingAddress,
                paymentMethod = paymentMethod,
                status = "Processing"
            )
            orderDao.insertOrder(order)
        }
    }
}

data class CustomerInquiry(
    val id: String,
    val farmerName: String,
    val productName: String,
    val message: String,
    val timestamp: Long,
    val status: String = "Pending"
) {
    fun serialize(): String {
        val cleanName = farmerName.replace("|", "")
        val cleanProduct = productName.replace("|", "")
        val cleanMsg = message.replace("|", "").replace("\n", " ")
        return "$id|$cleanName|$cleanProduct|$cleanMsg|$timestamp|$status"
    }

    companion object {
        fun deserialize(str: String): CustomerInquiry? {
            val parts = str.split("|")
            if (parts.size < 6) return null
            return CustomerInquiry(
                id = parts[0],
                farmerName = parts[1],
                productName = parts[2],
                message = parts[3],
                timestamp = parts[4].toLongOrNull() ?: System.currentTimeMillis(),
                status = parts[5]
            )
        }
    }
}
