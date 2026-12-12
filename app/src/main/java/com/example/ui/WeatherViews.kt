package com.example.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import com.example.R
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.network.KrishiWeather
import com.example.network.HourlyForecast
import com.example.network.DailyForecast
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun WeatherView(viewModel: KrishiViewModel) {
    val weatherData by viewModel.currentWeather.collectAsState()
    val activeProfile by viewModel.activeProfile.collectAsState()
    
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fineGranted || coarseGranted) {
            fetchAndStoreLocation(context, viewModel)
        } else {
            Log.w("WeatherView", "Location permission denied")
        }
    }

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
            MaterialTheme.colorScheme.background
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- Static Greeting ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_weather_farm_1782302513054),
                        contentDescription = "Weather Farm Landscape",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.85f)
                                    )
                                )
                            )
                    )
                    
                    // Small floating pill buttons at top-right
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = {
                                val listToRequest = mutableListOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    listToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
                                }
                                permissionLauncher.launch(listToRequest.toTypedArray())
                            },
                            modifier = Modifier
                                .size(32.dp)
                                .background(Color.White.copy(alpha = 0.2f), CircleShape)
                                .testTag("gps_location_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.MyLocation,
                                contentDescription = "Detect Live GPS Location",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        IconButton(
                            onClick = { viewModel.reloadWeather() },
                            modifier = Modifier
                                .size(32.dp)
                                .background(Color.White.copy(alpha = 0.2f), CircleShape)
                                .testTag("refresh_weather_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh Live Weather",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Content details at the bottom of the card
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            text = "Agro-Weather Terminal",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Location: ${activeProfile?.village ?: "Umred"}, ${activeProfile?.district ?: "Nagpur"}",
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                            
                            Box(
                                modifier = Modifier
                                    .background(
                                        Color.White.copy(alpha = 0.2f),
                                        RoundedCornerShape(6.dp)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .background(Color(0xFF4CAF50), CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Satellite Live",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Core Current Weather Display Card ---
        item {
            weatherData?.let { current ->
                CurrentWeatherCard(current)
            } ?: Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        // --- Special Agro-Climatic Warning Hub ---
        item {
            weatherData?.let { current ->
                AgroClimaticWarningCard(current)
            }
        }

        // --- Climate Alert Simulator ---
        item {
            ClimateAlertSimulator(viewModel)
        }

        // --- 24-Hour Timeline Slide ---
        item {
            weatherData?.let { current ->
                HourlyTimelineCard(current.hourlyForecast)
            }
        }

        // --- 7-Day Forecast Matrix ---
        item {
            weatherData?.let { current ->
                WeeklyForecastCard(current.dailyForecast)
            }
        }
    }
}

@Composable
fun CurrentWeatherCard(weather: KrishiWeather) {
    val isRainy = weather.condition.lowercase().contains("rain") || 
                  weather.condition.lowercase().contains("cloud") ||
                  weather.condition.lowercase().contains("storm")
    
    val gradientColors = if (isRainy) {
        listOf(
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.95f),
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f)
        )
    } else {
        listOf(
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.75f)
        )
    }

    val textColor = MaterialTheme.colorScheme.onPrimaryContainer
    val secondaryTextColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("weather_main_card"),
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(colors = gradientColors))
                .padding(20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Current Conditions",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = textColor
                        )
                        Text(
                            text = "Updated 10m ago",
                            style = MaterialTheme.typography.bodySmall,
                            color = secondaryTextColor
                        )
                    }
                    Icon(
                        imageVector = when (weather.condition.lowercase()) {
                            "rainy", "monsoon storm", "thunderstorm" -> Icons.Default.Thunderstorm
                            "cloudy" -> Icons.Default.Cloud
                            else -> Icons.Default.WbSunny
                        },
                        contentDescription = weather.condition,
                        tint = if (isRainy) MaterialTheme.colorScheme.primary else Color(0xFFFF9100),
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${weather.temp.toInt()}°C",
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Black,
                        color = textColor
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = weather.condition,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = textColor
                        )
                        Text(
                            text = "Feels like ${weather.temp.toInt()}°C",
                            fontSize = 12.sp,
                            color = secondaryTextColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = textColor.copy(alpha = 0.15f))
                Spacer(modifier = Modifier.height(16.dp))

                // Grid Layout of secondary metrics
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    WeatherMetricItem("Humidity", "${weather.humidity}%", Icons.Default.WaterDrop, textColor)
                    WeatherMetricItem("Precipitation", "${(weather.humidity * 0.1).toInt()} mm", Icons.Default.Opacity, textColor)
                    WeatherMetricItem("Wind Speed", "${weather.windSpeed} km/h", Icons.Default.TrendingFlat, textColor)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    WeatherMetricItem("Soil Temp", "26.4°C", Icons.Default.Thermostat, textColor)
                    WeatherMetricItem("Soil Moisture", "${75 - (weather.temp * 0.5).toInt()}%", Icons.Default.Grass, textColor)
                    WeatherMetricItem("Region Cap", "Max: ${weather.tempMax.toInt()}°C", Icons.Default.Map, textColor)
                }
            }
        }
    }
}

@Composable
fun WeatherMetricItem(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, textColor: Color = MaterialTheme.colorScheme.onSurface) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.width(95.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = textColor.copy(alpha = 0.6f),
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text(
                text = label,
                fontSize = 9.sp,
                color = textColor.copy(alpha = 0.7f)
            )
            Text(
                text = value,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = textColor
            )
        }
    }
}

@Composable
fun AgroClimaticWarningCard(current: KrishiWeather) {
    var warningTitle = "Stable Growing Window"
    var warningBody = "Relative humidity and temperature is optimal for photosynthesis. Nitrogen absorption rates are normal. This is an excellent window for organic urea top-dressing and weeding."
    var cardBg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
    var icon = Icons.Default.CheckCircle
    var accentColor = MaterialTheme.colorScheme.primary

    if (current.temp >= 38.0) {
        warningTitle = "High Plant Heat Stress Alert"
        warningBody = "Vidarbha zone temperature is approaching critical limits. Soybean/Cotton is susceptible to moisture vaporizations. We highly advise deploying light evening sprinkler irrigation immediately to keep the sub-soil layer cooler."
        cardBg = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)
        icon = Icons.Default.Warning
        accentColor = MaterialTheme.colorScheme.error
    } else if (current.condition.lowercase().contains("rain") || current.condition.lowercase().contains("storm") || current.condition.lowercase().contains("thunder")) {
        warningTitle = "Heavy Monsoon Water Logging Alert"
        warningBody = "Saturated sub-soils expected within 24 hours. Sugarcanes require proper outlet trench clearings to avoid root decay. Standardize field contours and avoid any chemical sprays until the storm system recedes."
        cardBg = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.2f)
        icon = Icons.Default.Waves
        accentColor = MaterialTheme.colorScheme.tertiary
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = warningTitle,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = accentColor
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = warningBody,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun HourlyTimelineCard(hourly: List<HourlyForecast>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Next 24 Hours",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                hourly.forEach { hour ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(55.dp)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                RoundedCornerShape(10.dp)
                            )
                            .padding(vertical = 8.dp)
                    ) {
                        Text(
                            text = hour.time,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Icon(
                            imageVector = when (hour.condition.lowercase()) {
                                "rain", "rainy", "monsoon storm", "thunderstorm" -> Icons.Default.Thunderstorm
                                "cloudy" -> Icons.Default.Cloud
                                else -> Icons.Default.WbSunny
                            },
                            contentDescription = hour.condition,
                            tint = if (hour.condition.contains("Sunny") || hour.condition.contains("hot") || hour.temp >= 35) Color(0xFFFF9800) else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${hour.temp.toInt()}°",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WeeklyForecastCard(forecast: List<DailyForecast>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "7-Day Farm Forecast",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))

            forecast.forEach { day ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = day.day,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.width(80.dp)
                    )
                    
                    Row(
                        modifier = Modifier.width(110.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = when (day.condition.lowercase()) {
                                "rain", "rainy", "monsoon storm", "storm", "thunderstorm" -> Icons.Default.Thunderstorm
                                "cloudy" -> Icons.Default.Cloud
                                else -> Icons.Default.WbSunny
                            },
                            contentDescription = day.condition,
                            tint = if (day.condition.contains("Sunny") || day.condition.contains("hot")) Color(0xFFFF9800) else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = day.desc,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${day.tempMax.toInt()}°",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${day.tempMin.toInt()}°",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ClimateAlertSimulator(viewModel: KrishiViewModel) {
    val simMode by viewModel.weatherSimulationMode.collectAsState()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("simulator_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Climate Alert Hub Simulator",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = "Trigger severe conditions to test real-time push notification banners and advisory tips immediately:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val currentMode = simMode ?: "NORMAL"
                
                SimOptionButton(
                    label = "Normal Weather",
                    isSelected = currentMode == "NORMAL",
                    color = Color(0xFF4CAF50),
                    onClick = { viewModel.triggerWeatherSimulation(null) },
                    tag = "sim_normal"
                )

                SimOptionButton(
                    label = "Extreme Heat Stress",
                    isSelected = currentMode == "HEAT",
                    color = Color(0xFFE53935),
                    onClick = { viewModel.triggerWeatherSimulation("HEAT") },
                    tag = "sim_heat"
                )

                SimOptionButton(
                    label = "Monsoon Flood",
                    isSelected = currentMode == "RAIN",
                    color = Color(0xFF1E88E5),
                    onClick = { viewModel.triggerWeatherSimulation("RAIN") },
                    tag = "sim_rain"
                )

                SimOptionButton(
                    label = "Severe Windy Gale",
                    isSelected = currentMode == "WIND",
                    color = Color(0xFF8E24AA),
                    onClick = { viewModel.triggerWeatherSimulation("WIND") },
                    tag = "sim_wind"
                )
            }
        }
    }
}

@Composable
fun SimOptionButton(
    label: String,
    isSelected: Boolean,
    color: Color,
    onClick: () -> Unit,
    tag: String
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) color else MaterialTheme.colorScheme.surface,
            contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = if (isSelected) 4.dp else 1.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        modifier = Modifier
            .height(48.dp)
            .testTag(tag)
    ) {
        Text(text = label, fontWeight = FontWeight.Bold, fontSize = 11.sp)
    }
}

private fun fetchAndStoreLocation(context: Context, viewModel: KrishiViewModel) {
    if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    ) {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location: Location? ->
                if (location != null) {
                    Log.d("WeatherView", "Fused location successfully retrieved: ${location.latitude}, ${location.longitude}")
                    viewModel.updateProfileLocation(location.latitude, location.longitude)
                } else {
                    try {
                        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                        val providers = locationManager.getProviders(true)
                        var bestLocation: Location? = null
                        for (provider in providers) {
                            val l = locationManager.getLastKnownLocation(provider) ?: continue
                            if (bestLocation == null || l.accuracy < bestLocation.accuracy) {
                                bestLocation = l
                            }
                        }
                        if (bestLocation != null) {
                            Log.d("WeatherView", "LocationManager location retrieved: ${bestLocation.latitude}, ${bestLocation.longitude}")
                            viewModel.updateProfileLocation(bestLocation.latitude, bestLocation.longitude)
                        } else {
                            Log.w("WeatherView", "No location providers had standard location state available.")
                        }
                    } catch (e: SecurityException) {
                        Log.e("WeatherView", "LocationManager security exception", e)
                    } catch (e: Exception) {
                        Log.e("WeatherView", "LocationManager failed to fetch", e)
                    }
                }
            }
            .addOnFailureListener { e ->
                Log.e("WeatherView", "FusedLocationClient failure, trying LocationManager", e)
                try {
                    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                    val providers = locationManager.getProviders(true)
                    var bestLocation: Location? = null
                    for (provider in providers) {
                        val l = locationManager.getLastKnownLocation(provider) ?: continue
                        if (bestLocation == null || l.accuracy < bestLocation.accuracy) {
                            bestLocation = l
                        }
                    }
                    if (bestLocation != null) {
                        viewModel.updateProfileLocation(bestLocation.latitude, bestLocation.longitude)
                    }
                } catch (ex: Exception) {
                    Log.e("WeatherView", "Fallback LocationManager failure", ex)
                }
            }
    }
}
