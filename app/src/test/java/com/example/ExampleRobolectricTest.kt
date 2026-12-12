package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("KrishiMitra", appName)
  }

  @Test
  fun `verify fertilizer local backup algorithm works properly`() {
    val backupRecommendation = com.example.network.GeminiService.getLocalBackupFertilizerRecommendation(
        cropName = "Soybean",
        pH = 5.2,
        nValue = 150.0,
        pValue = 8.0,
        kValue = 90.0
    )
    
    // Acidic validation
    assert(backupRecommendation.contains("Acidic Soil"))
    // Low values validation
    assert(backupRecommendation.contains("Low Nitrogen"))
    assert(backupRecommendation.contains("Low Phosphorus"))
    assert(backupRecommendation.contains("Low Potassium"))
    // Soybean references
    assert(backupRecommendation.contains("Soybean"))
    
    // Test optimal soil references
    val optimalRecommendation = com.example.network.GeminiService.getLocalBackupFertilizerRecommendation(
        cropName = "Cotton",
        pH = 6.8,
        nValue = 580.0,
        pValue = 30.0,
        kValue = 300.0
    )
    assert(optimalRecommendation.contains("Optimal pH"))
    assert(optimalRecommendation.contains("High Nitrogen"))
    assert(optimalRecommendation.contains("High Phosphorus"))
    assert(optimalRecommendation.contains("High Potassium"))
  }

  @Test
  fun `verify multilingual query fallbacks for Gemini API`() = kotlinx.coroutines.runBlocking {
    // 1. Hindi
    val hiFallback = com.example.network.GeminiService.queryKrishiMitra(
        userInput = "फसल की सेहत कैसे जांचें?",
        language = "hi",
        selectedCrop = "Soybean",
        locationText = "Nagpur"
    )
    assert(hiFallback.text.contains("नमस्ते") || hiFallback.text.contains("सीक्रेट्स"))

    // 2. Marathi
    val mrFallback = com.example.network.GeminiService.queryKrishiMitra(
        userInput = "पीक आरोग्य कसे तपासावे?",
        language = "mr",
        selectedCrop = "Cotton",
        locationText = "Pune"
    )
    assert(mrFallback.text.contains("नमस्कार") || mrFallback.text.contains("नमस्ते") || mrFallback.text.contains("सिक्रेट्स"))

    // 3. Telugu
    val teFallback = com.example.network.GeminiService.queryKrishiMitra(
        userInput = "పంట ఆరోగ్యాన్ని ఎలా తనిఖీ చేయాలి?",
        language = "te",
        selectedCrop = "Rice",
        locationText = "Guntur"
    )
    assert(teFallback.text.contains("నమస్తే") || teFallback.text.contains("సీక్రెట్స్"))

    // 4. Tamil
    val taFallback = com.example.network.GeminiService.queryKrishiMitra(
        userInput = "பயிர் ஆரோக்கியத்தை எவ்வாறு சரிபார்ப்பது?",
        language = "ta",
        selectedCrop = "Sugarcane",
        locationText = "Madurai"
    )
    assert(taFallback.text.contains("வணக்கம்") || taFallback.text.contains("ரகசியங்கள்"))

    // 5. English / Default
    val enFallback = com.example.network.GeminiService.queryKrishiMitra(
        userInput = "How to check crop health?",
        language = "en",
        selectedCrop = "Wheat",
        locationText = "Amritsar"
    )
    assert(enFallback.text.contains("Namaste") || enFallback.text.contains("Secrets"))
  }

  @Test
  fun `verify price tracking logic works correctly`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val app = context as android.app.Application
    val viewModel = com.example.ui.KrishiViewModel(app)
    
    // Toggle tracking
    val productId = "aeroponic_tower_stand"
    val productName = "Aeroponic Vertical Tower Stand"
    val initialPrice = 3999.0
    
    // Verify initially not tracked
    var isTracked = false
    kotlinx.coroutines.runBlocking {
        isTracked = viewModel.trackedProductIds.value.contains(productId)
    }
    assertEquals(false, isTracked)

    // Toggle on
    viewModel.togglePriceTracking(productId, productName, initialPrice)
    assertEquals(true, viewModel.trackedProductIds.value.contains(productId))

    // Toggle off
    viewModel.togglePriceTracking(productId, productName, initialPrice)
    assertEquals(false, viewModel.trackedProductIds.value.contains(productId))
  }
}
