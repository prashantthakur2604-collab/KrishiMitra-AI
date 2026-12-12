package com.example

import com.example.network.GeminiService
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun testOfflineCropAdvisorySoybeanAcidic() = runBlocking {
    val response = GeminiService.queryCropAdvisory(
      cropName = "Soybean",
      soilType = "Sandy Loam",
      ph = 4.8,
      irrigation = "Drip System",
      season = "Kharif (Monsoon)",
      location = "Umred, Nagpur, Maharashtra"
    )

    assertNotNull(response)
    // Verify that the response contains key sections of our agronomist advisory
    assertTrue(response.text.contains("LOCAL ADVISORY DASHBOARD"))
    assertTrue(response.text.contains("Highly Acidic"))
    assertTrue(response.text.contains("Treat with 250 kg/acre Agricultural Lime"))
    assertTrue(response.text.contains("Sandy Loam"))
    assertTrue(response.text.contains("Drip Irrigation Setup"))
    assertFalse(response.usedGrounding)
  }

  @Test
  fun testOfflineCropAdvisoryCottonAlkaline() = runBlocking {
    val response = GeminiService.queryCropAdvisory(
      cropName = "Cotton",
      soilType = "Heavy Black",
      ph = 8.2,
      irrigation = "Rainfed (Barish)",
      season = "Kharif (Monsoon)",
      location = "Vidarbha, Maharashtra"
    )

    assertNotNull(response)
    assertTrue(response.text.contains("LOCAL ADVISORY DASHBOARD"))
    assertTrue(response.text.contains("Alkaline / Saline"))
    assertTrue(response.text.contains("Apply Gypsum"))
    assertTrue(response.text.contains("Heavy Black Clay"))
    assertTrue(response.text.contains("Broad Bed Furrows"))
    assertTrue(response.text.contains("Pink Bollworm"))
  }
}
