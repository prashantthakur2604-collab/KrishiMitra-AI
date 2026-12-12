package com.example.network

import android.util.Log
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.Serializable
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.TimeUnit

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

    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .build()
    }

    private fun mapWmoToConditionAndDesc(code: Int, temp: Double): Pair<String, String> {
        return when (code) {
            0 -> Pair("Sunny", "Clear Sky")
            1 -> Pair("Sunny", "Mainly Clear")
            2 -> Pair("Cloudy", "Partly Cloudy")
            3 -> Pair("Cloudy", "Overcast")
            45, 48 -> Pair("Cloudy", "Foggy Conditions")
            51, 53, 55 -> Pair("Rainy", "Drizzle Rain")
            56, 57 -> Pair("Rainy", "Freezing Drizzle")
            61, 63 -> Pair("Rainy", "Moderate Rain")
            65 -> Pair("Rainy", "Heavy Rain Shower")
            66, 67 -> Pair("Rainy", "Freezing Rain")
            71, 73, 75, 77 -> Pair("Rainy", "Snow or Flurries")
            80, 81 -> Pair("Rainy", "Light Rain Showers")
            82 -> Pair("Rainy", "Violent Rain Showers")
            85, 86 -> Pair("Rainy", "Snow Showers")
            95 -> Pair("Thunderstorm", "Thunderstorm Observed")
            96, 99 -> Pair("Thunderstorm", "Thunderstorm with Hail")
            else -> {
                if (temp >= 40.0) Pair("Sunny", "Critical Extreme Heatwave")
                else if (temp >= 35.0) Pair("Sunny", "Very Hot and Humid")
                else Pair("Cloudy", "Cloudy")
            }
        }
    }

    /**
     * Fetch weather dynamically. Supplying Indian location overrides
     * to match climatic conditions of regions (e.g. Maharashtra, Bihar, etc.)
     */
    fun fetchWeather(
        state: String,
        district: String,
        village: String,
        latitude: Double? = null,
        longitude: Double? = null,
        simulationMode: String? = null
    ): KrishiWeather {
        val normalizedState = state.lowercase().trim()
        val name = if (village.isNotEmpty()) "$village, $district" else if (district.isNotEmpty()) district else "Nagpur, MH"

        // Heuristic default simulated values
        var baseTemp = when {
            normalizedState.contains("bihar") -> 38.0
            normalizedState.contains("maharashtra") -> 40.5
            normalizedState.contains("himachal") || normalizedState.contains("kashmir") -> 21.0
            else -> 31.0
        }

        var baseCondition = when {
            normalizedState.contains("bihar") -> "Cloudy"
            normalizedState.contains("maharashtra") -> "Sunny"
            normalizedState.contains("himachal") -> "Rainy"
            else -> "Sunny"
        }

        if (simulationMode != null) {
            when (simulationMode) {
                "HEAT" -> {
                    baseTemp = 42.4
                    baseCondition = "Sunny"
                }
                "RAIN" -> {
                    baseTemp = 24.5
                    baseCondition = "Rainy"
                }
                "WIND" -> {
                    baseTemp = 32.2
                    baseCondition = "Cloudy"
                }
            }
        }

        val defaultDesc = when (baseCondition) {
            "Sunny" -> if (baseTemp >= 41.0) "Critical Extreme Heatwave. Avoid direct sunlight" else "Clear hot day. High UV exposure"
            "Cloudy" -> if (simulationMode == "WIND") "Gale-force gusts sweeping high terrain" else "Overcast skies with potential showers in the evening"
            "Rainy" -> if (baseTemp < 25.0) "Severe cloudburst. High likelihood of immediate flooding" else "Moderate rainfall. High humidity levels"
            else -> "Partly cloudy with gentle breeze"
        }

        // Try Live Fetching if no simulationMode set
        if (simulationMode == null) {
            try {
                val finalLat = if (latitude != null && latitude != 0.0) latitude else 20.8504
                val finalLon = if (longitude != null && longitude != 0.0) longitude else 79.3245
                
                val url = "https://api.open-meteo.com/v1/forecast?latitude=$finalLat&longitude=$finalLon&current=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m&hourly=temperature_2m,weather_code,precipitation_probability&daily=weather_code,temperature_2m_max,temperature_2m_min&timezone=Asia/Kolkata"
                
                val request = Request.Builder().url(url).build()
                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val bodyString = response.body?.string()
                        if (!bodyString.isNullOrEmpty()) {
                            val json = JSONObject(bodyString)
                            
                            val currentObj = json.getJSONObject("current")
                            val liveTemp = currentObj.getDouble("temperature_2m")
                            val liveHumidity = currentObj.getInt("relative_humidity_2m")
                            val liveWmo = currentObj.getInt("weather_code")
                            val liveWind = currentObj.getDouble("wind_speed_10m")
                            
                            val (liveCond, liveDescAndWmo) = mapWmoToConditionAndDesc(liveWmo, liveTemp)
                            
                            // Parse hourly
                            val hourlyObj = json.getJSONObject("hourly")
                            val timeArr = hourlyObj.getJSONArray("time")
                            val temp2mArr = hourlyObj.getJSONArray("temperature_2m")
                            val weatherCodeArr = hourlyObj.getJSONArray("weather_code")
                            val precipProbArr = hourlyObj.getJSONArray("precipitation_probability")
                            
                            // Map hourly
                            val liveHourly = mutableListOf<HourlyForecast>()
                            val maxHourlyItems = 8
                            for (i in 0 until maxHourlyItems) {
                                val idx = i * 2 // spread across 16 hours
                                if (idx < timeArr.length()) {
                                    val rawTime = timeArr.getString(idx)
                                    val formattedHr = rawTime.substringAfter("T", "12:00")
                                    val hourTemp = temp2mArr.getDouble(idx)
                                    val hourWmo = weatherCodeArr.getInt(idx)
                                    val hourRainProb = precipProbArr.getInt(idx)
                                    val (hourCond, _) = mapWmoToConditionAndDesc(hourWmo, hourTemp)
                                    
                                    liveHourly.add(
                                        HourlyForecast(
                                            time = formattedHr,
                                            temp = hourTemp,
                                            condition = hourCond,
                                            rainProb = hourRainProb
                                        )
                                    )
                                }
                            }
                            
                            // Parse daily
                            val dailyObj = json.getJSONObject("daily")
                            val dayTimeArr = dailyObj.getJSONArray("time")
                            val dayWmoArr = dailyObj.getJSONArray("weather_code")
                            val dayTempMaxArr = dailyObj.getJSONArray("temperature_2m_max")
                            val dayTempMinArr = dailyObj.getJSONArray("temperature_2m_min")
                            
                            val liveDaily = mutableListOf<DailyForecast>()
                            for (i in 0 until dayTimeArr.length()) {
                                if (i < 7) {
                                    val dayRaw = dayTimeArr.getString(i)
                                    val dayWmo = dayWmoArr.getInt(i)
                                    val dayMaxTemp = dayTempMaxArr.getDouble(i)
                                    val dayMinTemp = dayTempMinArr.getDouble(i)
                                    
                                    val dayName = when (i) {
                                        0 -> "Today"
                                        1 -> "Tomorrow"
                                        else -> {
                                            try {
                                                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                                                val parsedDate = sdf.parse(dayRaw)
                                                if (parsedDate != null) {
                                                    SimpleDateFormat("EEEE", Locale.US).format(parsedDate)
                                                } else {
                                                    dayRaw
                                                }
                                            } catch (e: Exception) {
                                                dayRaw
                                            }
                                        }
                                    }
                                    
                                    val (dayCond, dayDesc) = mapWmoToConditionAndDesc(dayWmo, (dayMaxTemp + dayMinTemp) / 2)
                                    
                                    liveDaily.add(
                                        DailyForecast(
                                            day = dayName,
                                            tempMin = dayMinTemp,
                                            tempMax = dayMaxTemp,
                                            condition = dayCond,
                                            desc = dayDesc
                                        )
                                    )
                                }
                            }
                            
                            // Dynamic Alerts based on live conditions
                            val liveAlerts = mutableListOf<WeatherAlert>()
                            if (liveTemp >= 39.0) {
                                liveAlerts.add(
                                    WeatherAlert(
                                        type = "HEAT",
                                        severity = "Critical",
                                        title = "Live Extreme Heat Notice",
                                        message = "Actual station temperature is at $liveTemp°C. Schedule crop irrigation strictly around dusk/dawn."
                                    )
                                )
                            }
                            if (liveCond == "Rainy" || liveCond == "Thunderstorm") {
                                liveAlerts.add(
                                    WeatherAlert(
                                        type = "RAIN",
                                        severity = "Warning",
                                        title = "Live Precipitation Warning",
                                        message = "Live rain/thunderstorms detected near your fields. Check drainage outlets."
                                    )
                                )
                            }
                            if (liveWind >= 30.0) {
                                liveAlerts.add(
                                    WeatherAlert(
                                        type = "WIND",
                                        severity = "Warning",
                                        title = "High Winds Notice",
                                        message = "Station wind gust measures $liveWind km/h. Ensure structural supports are fastened."
                                    )
                                )
                            }
                            
                            Log.d("WeatherService", "Successfully retrieved and parsed Open-Meteo live weather data for $name")
                            
                            return KrishiWeather(
                                temp = liveTemp,
                                tempMin = dayTempMinArr.optDouble(0, liveTemp - 4.0),
                                tempMax = dayTempMaxArr.optDouble(0, liveTemp + 4.0),
                                humidity = liveHumidity,
                                windSpeed = liveWind,
                                description = "Live Station Report: $liveDescAndWmo",
                                condition = liveCond,
                                cityName = "$name (Live)",
                                hourlyForecast = liveHourly,
                                dailyForecast = liveDaily,
                                activeAlerts = liveAlerts
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("WeatherService", "Open-Meteo Live API request failed, falling back to heuristic mock.", e)
            }
        }

        // --- FALLBACK METRICS IF OFFLINE OR FAILURE ---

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
        if (simulationMode == "HEAT" || baseTemp >= 39.0) {
            alerts.add(
                WeatherAlert(
                    type = "HEAT",
                    severity = "Critical",
                    title = "Severe Heat Stress Advisory",
                    message = "Temperatures are spiking above 40°C. Protect $state crops by scheduling deep irrigation during sunrise or sunset hours. Postpone open-field heavy fertilizer spray."
                )
            )
        }
        if (simulationMode == "RAIN" || baseCondition == "Rainy") {
            alerts.add(
                WeatherAlert(
                    type = "RAIN",
                    severity = "Warning",
                    title = "Water Logging Warning",
                    message = "Continuous rain is forecasted. Ensure dynamic trenching to quickly drain water-logged regions in agricultural lands."
                )
            )
        }
        if (simulationMode == "WIND") {
            alerts.add(
                WeatherAlert(
                    type = "WIND",
                    severity = "Warning",
                    title = "Severe High Winds Alert",
                    message = "Cyclonic wind gusts up to 52 km/h detected. Postpone delicate chemistry spray procedures and offer root stakes to tall plants."
                )
            )
        } else if (baseTemp > 30.0 && normalizedState.contains("maharashtra")) {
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
            windSpeed = if (simulationMode == "WIND") 52.4 else if (normalizedState.contains("maharashtra")) 22.4 else 14.5,
            description = defaultDesc,
            condition = baseCondition,
            cityName = name,
            hourlyForecast = hourly,
            dailyForecast = daily,
            activeAlerts = alerts
        )
    }
}
