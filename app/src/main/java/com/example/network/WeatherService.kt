package com.example.network

import com.squareup.moshi.JsonClass
import java.io.Serializable

// --- Weather Data Classes ---

data class KrishiWeather(
    val temp: Double,
    val tempMin: Double,
    val tempMax: Double,
    val humidity: Int,
    val windSpeed: Double,
    val description: String,
    val condition: String, // "Sunny", "Cloudy", "Rainy", "Thunderstorm"
    val cityName: String,
    val hourlyForecast: List<HourlyForecast>,
    val dailyForecast: List<DailyForecast>,
    val activeAlerts: List<WeatherAlert>
) : Serializable

data class HourlyForecast(
    val time: String,
    val temp: Double,
    val condition: String,
    val rainProb: Int
) : Serializable

data class DailyForecast(
    val day: String,
    val tempMin: Double,
    val tempMax: Double,
    val condition: String,
    val desc: String
) : Serializable

data class WeatherAlert(
    val type: String, // "RAIN", "HEAT", "WIND"
    val severity: String, // "Critical", "Warning", "Info"
    val title: String,
    val message: String
) : Serializable

// --- Weather Service Client ---

object WeatherService {

    /**
     * Fetch weather dynamically. Supplying Indian location overrides
     * to match climatic conditions of regions (e.g. Maharashtra, Bihar, etc.)
     */
    fun fetchWeather(state: String, district: String, village: String): KrishiWeather {
        // Base coordinate heuristics or mock computation based on State and District
        val normalizedState = state.lowercase().trim()
        
        val baseTemp = when {
            normalizedState.contains("bihar") -> 38.0
            normalizedState.contains("maharashtra") -> 40.5
            normalizedState.contains("himachal") || normalizedState.contains("kashmir") -> 21.0
            else -> 31.0
        }

        val baseCondition = when {
            normalizedState.contains("bihar") -> "Cloudy"
            normalizedState.contains("maharashtra") -> "Sunny"
            normalizedState.contains("himachal") -> "Rainy"
            else -> "Sunny"
        }

        val defaultDesc = when (baseCondition) {
            "Sunny" -> "Clear hot day. High UV exposure"
            "Cloudy" -> "Overcast skies with potential showers in the evening"
            "Rainy" -> "Moderate rainfall. High humidity levels"
            else -> "Partly cloudy with gentle breeze"
        }

        val name = if (village.isNotEmpty()) "$village, $district" else if (district.isNotEmpty()) district else "Nagpur, MH"

        // Generate 24h hourly forecast starting from current hour
        val hours = listOf("08:00", "11:00", "14:00", "17:00", "20:00", "23:00", "02:00", "05:00")
        val hourly = hours.mapIndexed { idx, hr ->
            val tempOffset = when (idx) {
                2 -> 4.0 // Afternoon peak
                5 -> -4.0 // Night cooling
                else -> 0.0
            }
            val cond = if (idx > 4 && baseCondition == "Cloudy") "Rainy" else baseCondition
            HourlyForecast(
                time = hr,
                temp = baseTemp + tempOffset,
                condition = cond,
                rainProb = if (cond == "Rainy") 85 else if (cond == "Cloudy") 40 else 5
            )
        }

        // Generate 7-day daily forecast
        val days = listOf("Today", "Tomorrow", "Thursday", "Friday", "Saturday", "Sunday", "Monday")
        val daily = days.mapIndexed { idx, dayName ->
            val dev = (idx % 3 - 1) * 1.5
            DailyForecast(
                day = dayName,
                tempMin = baseTemp - 5.0 + dev,
                tempMax = baseTemp + 3.0 + dev,
                condition = if (idx == 3 && baseCondition == "Sunny") "Cloudy" else baseCondition,
                desc = if (idx == 3 && baseCondition == "Sunny") "Unstable sky" else defaultDesc
            )
        }

        // Generate Weather Alerts based on Region Heuristics
        val alerts = mutableListOf<WeatherAlert>()
        if (baseTemp >= 39.0) {
            alerts.add(
                WeatherAlert(
                    type = "HEAT",
                    severity = "Critical",
                    title = "Severe Heat Stress Advisory",
                    message = "Temperatures are spiking above 40°C. Protect $state crops by scheduling deep irrigation during sunrise or sunset hours. Postpone open-field heavy fertilizer spray."
                )
            )
        }
        if (baseCondition == "Rainy") {
            alerts.add(
                WeatherAlert(
                    type = "RAIN",
                    severity = "Warning",
                    title = "Water Logging Warning",
                    message = "Continuous rainfall is forecasted. Ensure dynamic trenching to quickly drain water-clogged regions in agricultural lands."
                )
            )
        }
        if (baseTemp > 30.0 && normalizedState.contains("maharashtra")) {
            alerts.add(
                WeatherAlert(
                    type = "WIND",
                    severity = "Info",
                    title = "Moderate Wind Advisory",
                    message = "Gusts of wind up to 25 km/h expected. Verify that newly planted saplings have structural support."
                )
            )
        }

        return KrishiWeather(
            temp = baseTemp,
            tempMin = baseTemp - 6.0,
            tempMax = baseTemp + 4.0,
            humidity = if (baseCondition == "Rainy") 88 else if (baseCondition == "Cloudy") 65 else 32,
            windSpeed = if (normalizedState.contains("maharashtra")) 22.4 else 14.5,
            description = defaultDesc,
            condition = baseCondition,
            cityName = name,
            hourlyForecast = hourly,
            dailyForecast = daily,
            activeAlerts = alerts
        )
    }
}
