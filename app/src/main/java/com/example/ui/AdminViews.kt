package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AlertEntity
import com.example.data.ProfileEntity
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AdminView(viewModel: KrishiViewModel) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabTitles = listOf("Engagement Metrics", "Products & Inventory", "Customer Inquiries", "Crop Advisories", "Yield & Seasons")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // --- Custom App Bar Header ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Krishi Administrator",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "System health, live farmer engagement & advisories",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            edgePadding = 16.dp,
            modifier = Modifier.fillMaxWidth().testTag("admin_tabrow")
        ) {
            tabTitles.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    modifier = Modifier.testTag("admin_tab_$index"),
                    text = {
                        Text(
                            text = title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = when (index) {
                                0 -> Icons.Default.BarChart
                                1 -> Icons.Default.Inventory
                                2 -> Icons.Default.ChatBubbleOutline
                                3 -> Icons.Default.Campaign
                                else -> Icons.Default.ShowChart
                            },
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (selectedTab) {
                0 -> EngagementMetricsTab(viewModel)
                1 -> ProductsAndInventoryTab(viewModel)
                2 -> CustomerInquiriesTab(viewModel)
                3 -> CropAdvisoriesTab(viewModel)
                4 -> YieldAndSeasonsTab()
            }
        }
    }
}

@Composable
fun EngagementMetricsTab(viewModel: KrishiViewModel) {
    val activeFarmers by viewModel.adminActiveFarmers.collectAsState()
    val conversionRate by viewModel.adminConversionRate.collectAsState()
    val alertOpenByUsers by viewModel.adminAlertOpenRate.collectAsState()
    val questionsToday by viewModel.adminTotalQuestionsToday.collectAsState()
    val allProfiles by viewModel.allProfilesList.collectAsState()

    // Mock trend history over the past 7 days 
    val queryTrendData = remember { listOf(320, 354, 410, 390, 442, 451, 482) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // KPI Grid Row 1
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminMetricCard(
                    modifier = Modifier.weight(1f),
                    label = "Active Farmers",
                    value = activeFarmers.toString(),
                    icon = Icons.Default.Groups,
                    color = MaterialTheme.colorScheme.primary,
                    description = "Monthly active accounts"
                )
                AdminMetricCard(
                    modifier = Modifier.weight(1f),
                    label = "Inquiries Today",
                    value = questionsToday.toString(),
                    icon = Icons.Default.QuestionAnswer,
                    color = MaterialTheme.colorScheme.secondary,
                    description = "Total AI model consults"
                )
            }
        }

        // KPI Grid Row 2
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminMetricCard(
                    modifier = Modifier.weight(1f),
                    label = "Conversion Rate",
                    value = "%.1f%%".format(conversionRate),
                    icon = Icons.Default.TrendingUp,
                    color = Color(0xFF2E7D32),
                    description = "Premium plan upgrades"
                )
                AdminMetricCard(
                    modifier = Modifier.weight(1f),
                    label = "Alert Read Rate",
                    value = "$alertOpenByUsers%",
                    icon = Icons.Default.Checklist,
                    color = Color(0xFF1565C0),
                    description = "Read of severe warnings"
                )
            }
        }

        // Canvas Line Trend Chart
        item {
            EngagementTrendChart(queryTrendData)
        }

        // Geographic footprint bar
        item {
            RegionalDistributionCard()
        }

        // Shop Performance Statistics
        item {
            val orders by viewModel.ordersList.collectAsState()
            val totalOrders = orders.size
            val totalRevenue = orders.sumOf { it.totalAmount }
            
            Card(
                modifier = Modifier.fillMaxWidth().testTag("admin_shop_performance_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Krishi Market Live Activity",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Aggregated checkout activity, system orders, and gross merchandise volume (GMV).",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Market Orders", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "$totalOrders orders",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Calculated GMV", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "₹${String.format(Locale.US, "%,.2f", totalRevenue)}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF2E7D32)
                                )
                            }
                        }
                    }
                }
            }
        }

        // User Engagement Profile Directory
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Live Farmers Registry (${allProfiles.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Tap block to switch VIP status",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (allProfiles.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.PersonOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No profiles found in SQLite database",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(allProfiles) { profile ->
                FarmerRegistryItem(
                    profile = profile,
                    onTogglePlan = { viewModel.toggleFarmerPlan(profile.id, profile.plan) }
                )
            }
        }
    }
}

@Composable
fun FarmerRegistryItem(
    profile: ProfileEntity,
    onTogglePlan: () -> Unit
) {
    val isPremium = profile.plan == "premium"
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onTogglePlan() }
            .testTag("farmer_row_${profile.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPremium) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        if (isPremium) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        else MaterialTheme.colorScheme.surfaceVariant,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPremium) Icons.Default.Verified else Icons.Default.Person,
                    contentDescription = null,
                    tint = if (isPremium) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = profile.fullName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .background(
                                if (isPremium) Color(0xFF2E7D32) else Color.Gray.copy(alpha = 0.6f),
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = profile.plan.uppercase(Locale.ROOT),
                            color = Color.White,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${profile.phone} • ${profile.village}, ${profile.district}, ${profile.state}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Default.SwapHoriz,
                contentDescription = "Toggle status",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun CropAdvisoriesTab(viewModel: KrishiViewModel) {
    val allAlerts by viewModel.alertsList.collectAsState()

    // Form fields
    var alertTitle by remember { mutableStateOf("") }
    var alertMessage by remember { mutableStateOf("") }
    var selectedCrop by remember { mutableStateOf("General") }
    var alertSeverity by remember { mutableStateOf("info") } // "info", "warning", "critical"
    var alertType by remember { mutableStateOf("advisory") } // "heat_stress", "heavy_rain", "high_winds", "disease", "advisory"

    val cropChoices = listOf("General", "Soybean", "Cotton", "Rice", "Wheat", "Sugarcane")
    val severityChoices = listOf("info" to "Minor (Green)", "warning" to "Advisory (Orange)", "critical" to "Severe (Red)")
    val typeChoices = listOf(
        "advisory" to "Crop Advisory",
        "disease" to "Pest Breakout",
        "heat_stress" to "Extreme Heat",
        "heavy_rain" to "Floods & Rain",
        "high_winds" to "High Gusts"
    )

    var showSuccessMessage by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Publish Crop Advisory or Weather Warning",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Dispatched notifications appear directly in farmer dashboards, push warning banners, and customized seasonal feeds based on target indices.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = alertTitle,
                        onValueChange = { alertTitle = it },
                        label = { Text("Title") },
                        placeholder = { Text("e.g. Swarm Pest Sighting in Vidarbha") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("admin_alert_title"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = alertMessage,
                        onValueChange = { alertMessage = it },
                        label = { Text("Advisory Instructions & Advice Details") },
                        placeholder = { Text("Write precise steps for dynamic trenching, chemical spray dosage, or field irrigation...") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("admin_alert_body")
                    )

                    // Target Crop Selector
                    Column {
                        Text(
                            text = "Target Specific Crop Category:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            cropChoices.forEach { crop ->
                                val isSelected = selectedCrop == crop
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedCrop = crop },
                                    label = { Text(crop, fontSize = 11.sp) }
                                )
                            }
                        }
                    }

                    // Alert Category Type Selector
                    Column {
                        Text(
                            text = "Advisory Bulletin Category:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            typeChoices.forEach { (typeCode, label) ->
                                val isSelected = alertType == typeCode
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { alertType = typeCode },
                                    label = { Text(label, fontSize = 11.sp) }
                                )
                            }
                        }
                    }

                    // Advisory Severity Choice Row
                    Column {
                        Text(
                            text = "Hazard Severity Classification:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            severityChoices.forEach { (severityCode, label) ->
                                val isSelected = alertSeverity == severityCode
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(
                                            if (isSelected) {
                                                when (severityCode) {
                                                    "critical" -> Color(0xFFC62828)
                                                    "warning" -> Color(0xFFEF6C00)
                                                    else -> Color(0xFF2E7D32)
                                                }
                                            } else {
                                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                            },
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { alertSeverity = severityCode }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label.substringBefore(" ("),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (alertTitle.trim().isNotEmpty() && alertMessage.trim().isNotEmpty()) {
                                val formattedTitle = if (selectedCrop != "General") "[$selectedCrop] $alertTitle" else alertTitle
                                viewModel.insertCustomAlert(alertType, formattedTitle, alertMessage, alertSeverity)
                                alertTitle = ""
                                alertMessage = ""
                                selectedCrop = "General"
                                showSuccessMessage = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("btn_broadcast_alert"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when (alertSeverity) {
                                "critical" -> Color(0xFFC62828)
                                "warning" -> Color(0xFFEF6C00)
                                else -> MaterialTheme.colorScheme.primary
                            }
                        )
                    ) {
                        Icon(imageVector = Icons.Default.Campaign, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Broadcast bulletin template now", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Registry Log List Header
        item {
            Text(
                text = "Dispatched Advisories Registry (${allAlerts.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (allAlerts.isEmpty()) {
            item {
                Text(
                    text = "No active warning advisories has been published yet.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(allAlerts) { alert ->
                AdvisoryRegistryCard(
                    alert = alert,
                    onDelete = { viewModel.deleteAlertItem(alert) }
                )
            }
        }
    }

    if (showSuccessMessage) {
        AlertDialog(
            onDismissRequest = { showSuccessMessage = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Bulletin Broadcaster Success")
                }
            },
            text = {
                Text("Your customized agricultural alert / crop advisory sheet has been written to the local SQLite tables successfully. User feed screens will reload automatically.")
            },
            confirmButton = {
                Button(onClick = { showSuccessMessage = false }) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
fun AdvisoryRegistryCard(
    alert: AlertEntity,
    onDelete: () -> Unit
) {
    val chipColor = when (alert.severity) {
        "critical" -> Color(0xFFC62828)
        "warning" -> Color(0xFFEF6C00)
        else -> Color(0xFF2E7D32)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(chipColor, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = alert.severity.uppercase(Locale.ROOT),
                            color = Color.White,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = alert.type.uppercase(Locale.ROOT),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = alert.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = alert.message,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 15.sp
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove bulletin from sqlite log",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun EngagementTrendChart(queryHistory: List<Int>) {
    val labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val maxVal = (queryHistory.maxOrNull() ?: 500).toFloat().coerceAtLeast(100f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_trend_chart"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Assistant Consultation Trend (Past 7 Days)",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .padding(horizontal = 8.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height
                    val spacing = width / (queryHistory.size - 1).coerceAtLeast(1)

                    // Draw grid lines
                    val gridLines = 3
                    for (i in 0..gridLines) {
                        val y = height * (i.toFloat() / gridLines)
                        drawLine(
                            color = Color.LightGray.copy(alpha = 0.25f),
                            start = Offset(0f, y),
                            end = Offset(width, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Build line chart points
                    val points = queryHistory.mapIndexed { idx, value ->
                        val x = idx * spacing
                        val y = height - (value.toFloat() / maxVal) * (height - 20.dp.toPx()) - 10.dp.toPx()
                        Offset(x, y)
                    }

                    // Draw connections
                    for (i in 0 until points.size - 1) {
                        drawLine(
                            color = Color(0xFF2E7D32), // Green layout accent
                            start = points[i],
                            end = points[i + 1],
                            strokeWidth = 2.5f.dp.toPx()
                        )
                    }

                    // Draw dots with glowing outlines
                    points.forEach { pt ->
                        drawCircle(
                            color = Color(0xFF4CAF50),
                            radius = 5.dp.toPx(),
                            center = pt
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 2.5f.dp.toPx(),
                            center = pt
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                labels.forEach { label ->
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun RegionalDistributionCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_regional_dist"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Platform Core Footprint (Regional Splices)",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Stacked colorful progress bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(RoundedCornerShape(8.dp))
            ) {
                Box(modifier = Modifier.fillMaxHeight().weight(0.65f).background(Color(0xFF2E7D32))) // Maharashtra
                Box(modifier = Modifier.fillMaxHeight().weight(0.23f).background(Color(0xFF1565C0))) // Bihar
                Box(modifier = Modifier.fillMaxHeight().weight(0.12f).background(Color(0xFFE65100))) // Others
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                LegendItem(color = Color(0xFF2E7D32), label = "Maharashtra (65%)")
                LegendItem(color = Color(0xFF1565C0), label = "Bihar (23%)")
                LegendItem(color = Color(0xFFE65100), label = "Others (12%)")
            }
        }
    }
}

@Composable
fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).background(color, CircleShape))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun AdminMetricCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    description: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = color,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = value,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = color
            )
            Text(
                text = description,
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}

// --- Data Structures for Admin Dashboard ---
data class YieldPoint(
    val year: String,
    val yield: Float,
    val rainfall: Int,
    val growthRate: Float
)

data class SeasonalMetric(
    val season: String,
    val averageYield: Float,
    val optimalTemp: String,
    val wateringFrequency: String
)

// --- Tab Composable ---
@Composable
fun YieldAndSeasonsTab() {
    var selectedCrop by remember { mutableStateOf("Soybean") }
    val crops = listOf("Soybean", "Cotton", "Wheat", "Rice")

    // Crop historical yield data
    val yieldData = remember(selectedCrop) {
        when (selectedCrop) {
            "Soybean" -> listOf(
                YieldPoint("2021", 8.2f, 850, 4.5f),
                YieldPoint("2022", 9.5f, 920, 15.8f),
                YieldPoint("2023", 7.8f, 710, -17.8f),
                YieldPoint("2024", 10.4f, 1050, 33.3f),
                YieldPoint("2025", 11.2f, 1120, 7.6f)
            )
            "Cotton" -> listOf(
                YieldPoint("2021", 6.8f, 720, 2.1f),
                YieldPoint("2022", 7.2f, 810, 5.8f),
                YieldPoint("2023", 5.5f, 610, -23.6f),
                YieldPoint("2024", 8.1f, 950, 47.2f),
                YieldPoint("2025", 8.9f, 980, 9.8f)
            )
            "Wheat" -> listOf(
                YieldPoint("2021", 14.5f, 450, 5.2f),
                YieldPoint("2022", 15.2f, 490, 4.8f),
                YieldPoint("2023", 13.8f, 380, -9.2f),
                YieldPoint("2024", 16.4f, 520, 18.8f),
                YieldPoint("2025", 17.1f, 540, 4.2f)
            )
            else -> listOf( // Rice
                YieldPoint("2021", 16.2f, 1200, 3.8f),
                YieldPoint("2022", 17.5f, 1350, 8.0f),
                YieldPoint("2023", 15.8f, 1110, -9.7f),
                YieldPoint("2024", 18.4f, 1420, 16.4f),
                YieldPoint("2025", 19.3f, 1480, 4.8f)
            )
        }
    }

    // Seasonal breakdown values
    val seasonalData = remember(selectedCrop) {
        when (selectedCrop) {
            "Soybean" -> listOf(
                SeasonalMetric("Kharif (Monsoon)", 9.8f, "24°-30°C", "Dependant"),
                SeasonalMetric("Rabi (Winter)", 2.1f, "15°-22°C", "High"),
                SeasonalMetric("Zaid (Summer)", 0.5f, "32°-40°C", "Very High")
            )
            "Cotton" -> listOf(
                SeasonalMetric("Kharif (Monsoon)", 8.5f, "25°-35°C", "Moderate"),
                SeasonalMetric("Rabi (Winter)", 1.2f, "18°-28°C", "High"),
                SeasonalMetric("Zaid (Summer)", 0.2f, "35°-43°C", "Critical")
            )
            "Wheat" -> listOf(
                SeasonalMetric("Kharif (Monsoon)", 0.8f, "26°-32°C", "Critical"),
                SeasonalMetric("Rabi (Winter)", 15.8f, "12°-18°C", "Controlled"),
                SeasonalMetric("Zaid (Summer)", 1.5f, "30°-38°C", "Very High")
            )
            else -> listOf( // Rice
                SeasonalMetric("Kharif (Monsoon)", 18.5f, "25°-33°C", "Flooded"),
                SeasonalMetric("Rabi (Winter)", 4.2f, "20°-26°C", "High"),
                SeasonalMetric("Zaid (Summer)", 2.1f, "32°-38°C", "Very High")
            )
        }
    }

    var activeYearIndex by remember { mutableStateOf(4) } // default to 2025 (latest)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section Header
        item {
            Column {
                Text(
                    text = "Historical Yield & Seasonal Performance",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Regional yield diagnostics, seasonality splices & rain indexes via SVG-equivalent Canvas rendering",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Horizontal Selection Chips for Crops
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                crops.forEach { crop ->
                    val isSelected = selectedCrop == crop
                    Button(
                        onClick = {
                            selectedCrop = crop
                            activeYearIndex = 4 // reset selection to newest year
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("crop_selector_$crop")
                    ) {
                        Text(
                            text = crop,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // Interactive Key Metrics Rows
        item {
            val selectedDataPoint = yieldData[activeYearIndex]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminMetricCard(
                    modifier = Modifier.weight(1f),
                    label = "Yield (${selectedDataPoint.year})",
                    value = "${selectedDataPoint.yield} Q/Ac",
                    icon = Icons.Default.Agriculture,
                    color = MaterialTheme.colorScheme.primary,
                    description = "Average weight harvested"
                )
                AdminMetricCard(
                    modifier = Modifier.weight(1f),
                    label = "Annual Monsoon",
                    value = "${selectedDataPoint.rainfall} mm",
                    icon = Icons.Default.WaterDrop,
                    color = Color(0xFF1565C0),
                    description = "Recorded moisture"
                )
            }
        }

        item {
            val selectedDataPoint = yieldData[activeYearIndex]
            val growthColor = if (selectedDataPoint.growthRate >= 0) Color(0xFF2E7D32) else Color(0xFFC62828)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminMetricCard(
                    modifier = Modifier.weight(1f),
                    label = "Yearly Delta",
                    value = (if (selectedDataPoint.growthRate >= 0) "+" else "") + "${selectedDataPoint.growthRate}%",
                    icon = if (selectedDataPoint.growthRate >= 0) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                    color = growthColor,
                    description = "Year-on-year conversion"
                )
                AdminMetricCard(
                    modifier = Modifier.weight(1f),
                    label = "Ideal Temperature",
                    value = seasonalData[0].optimalTemp,
                    icon = Icons.Default.Thermostat,
                    color = Color(0xFFEF6C00),
                    description = "Peak Kharif range"
                )
            }
        }

        // Recharts LineChart equivalent (The beautiful SVG-style Area Path chart in Native Canvas)
        item {
            YieldTrendAreaChart(
                yieldData = yieldData,
                selectedIndex = activeYearIndex,
                onIndexSelected = { activeYearIndex = it }
            )
        }

        // Seasonal Performance Bar Charts
        item {
            SeasonalPerformanceBarsCard(
                seasonalMetrics = seasonalData,
                cropName = selectedCrop
            )
        }

        // Insights Box
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("yield_insights_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = "Yield insight",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Admin Advisory Insight: $selectedCrop",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = when (selectedCrop) {
                                "Soybean" -> "Monsoon water retention directly affects seed size in mid-Kharif. Implement ridge-furrow planting to boost yields by 12% in waterlogged soils."
                                "Cotton" -> "High gusty wind indexes during final ball opening reduces staple length. Advance sowing to evade late Monsoon gale cycles."
                                "Wheat" -> "Rabi winter cold spells must match tillering. Standard pre-sowing soil moistures protect root crown indices effectively."
                                else -> "Deep water system management is crucial. Keep water levels at 5-10cm to restrict weed proliferation."
                            },
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }
    }
}

// --- Area Trend Chart using Native Canvas ---
@Composable
fun YieldTrendAreaChart(
    yieldData: List<YieldPoint>,
    selectedIndex: Int,
    onIndexSelected: (Int) -> Unit
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
    val maxYield = (yieldData.maxOf { it.yield }).coerceAtLeast(10f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("yield_trend_chart_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Historical Yield Trend (Quintals / Acre)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Touch columns of different years to drill down metric cards",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .background(primaryColor.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Interactive Area Mode",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Box wrapping Canvas and Click overlays
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                Canvas(
                    modifier = Modifier.fillMaxSize()
                ) {
                    val width = size.width
                    val height = size.height
                    
                    val marginBoundsLeft = 35.dp.toPx()
                    val marginBoundsRight = 15.dp.toPx()
                    val marginBoundsBottom = 25.dp.toPx()
                    val marginBoundsTop = 15.dp.toPx()
                    
                    val chartWidth = width - marginBoundsLeft - marginBoundsRight
                    val chartHeight = height - marginBoundsTop - marginBoundsBottom
                    val segmentWidth = chartWidth / (yieldData.size - 1).coerceAtLeast(1)

                    // 1. Draw horizontal grid lines
                    val lines = 3
                    for (i in 0..lines) {
                        val fraction = i.toFloat() / lines
                        val y = marginBoundsTop + chartHeight * fraction
                        drawLine(
                            color = gridColor,
                            start = Offset(marginBoundsLeft, y),
                            end = Offset(width - marginBoundsRight, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Calculate point offsets
                    val points = yieldData.mapIndexed { idx, item ->
                        val x = marginBoundsLeft + idx * segmentWidth
                        val scale = item.yield / maxYield
                        val y = marginBoundsTop + chartHeight * (1f - scale)
                        Offset(x, y)
                    }

                    // 2. Draw gradient area fill below line (Recharts Area style)
                    if (points.isNotEmpty()) {
                        val fillPath = Path().apply {
                            moveTo(points[0].x, points[0].y)
                            for (i in 1 until points.size) {
                                lineTo(points[i].x, points[i].y)
                            }
                            lineTo(points.last().x, marginBoundsTop + chartHeight)
                            lineTo(points[0].x, marginBoundsTop + chartHeight)
                            close()
                        }
                        
                        val fillBrush = Brush.verticalGradient(
                            colors = listOf(
                                primaryColor.copy(alpha = 0.35f),
                                primaryColor.copy(alpha = 0.0f)
                            ),
                            startY = marginBoundsTop,
                            endY = marginBoundsTop + chartHeight
                        )
                        
                        drawPath(
                            path = fillPath,
                            brush = fillBrush
                        )
                    }

                    // 3. Draw trend connector line
                    if (points.size > 1) {
                        val path = Path().apply {
                            moveTo(points[0].x, points[0].y)
                            for (i in 1 until points.size) {
                                lineTo(points[i].x, points[i].y)
                            }
                        }
                        drawPath(
                            path = path,
                            color = primaryColor,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    // 4. Draw active selection dashed vertical cursor
                    if (selectedIndex in points.indices) {
                        val selectedPt = points[selectedIndex]
                        drawLine(
                            color = primaryColor.copy(alpha = 0.5f),
                            start = Offset(selectedPt.x, marginBoundsTop),
                            end = Offset(selectedPt.x, marginBoundsTop + chartHeight),
                            strokeWidth = 1.5.dp.toPx()
                        )
                        
                        // Circle highlight anchor
                        drawCircle(
                            color = primaryColor,
                            radius = 6.dp.toPx(),
                            center = selectedPt
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 3.dp.toPx(),
                            center = selectedPt
                        )
                    }
                }

                // Invisible overlay segment cells for easy tap targets
                Row(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Margin spacer left matching graph
                    Spacer(modifier = Modifier.width(35.dp))
                    yieldData.forEachIndexed { idx, point ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable { onIndexSelected(idx) }
                                .testTag("trend_click_cell_$idx")
                        )
                    }
                    Spacer(modifier = Modifier.width(15.dp))
                }
            }

            // X-Axis labels Row positioned perfectly underneath the chart
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 32.dp, end = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                yieldData.forEachIndexed { index, point ->
                    val isSelected = selectedIndex == index
                    Text(
                        text = point.year,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) primaryColor else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// --- Seasonal Performance Bar Graphic ---
@Composable
fun SeasonalPerformanceBarsCard(
    seasonalMetrics: List<SeasonalMetric>,
    cropName: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("seasonal_performance_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Seasonal Production Breakdown",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Comparing crop seasonal target yield profiles for $cropName",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            val maxVal = (seasonalMetrics.maxOf { it.averageYield }).coerceAtLeast(1f)

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                seasonalMetrics.forEachIndexed { index, item ->
                    val barWidthFraction = item.averageYield / maxVal
                    val barColor = when (index) {
                        0 -> Color(0xFF2E7D32) // Kharif - monsoon green
                        1 -> Color(0xFF1565C0) // Rabi - winter cool blue
                        else -> Color(0xFFE65100) // Zaid - summer orange
                    }

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.season,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${item.averageYield} Q/Ac Avg",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = barColor
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(16.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(barWidthFraction.coerceAtLeast(0.02f))
                                    .background(barColor, RoundedCornerShape(8.dp))
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Optimal Temp: ${item.optimalTemp}",
                                fontSize = 9.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Watering: ${item.wateringFrequency}",
                                fontSize = 9.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

data class AdminProductInfo(
    val id: String,
    val name: String,
    val category: String,
    val basePrice: Double,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
fun ProductsAndInventoryTab(viewModel: KrishiViewModel) {
    val productStock by viewModel.productStock.collectAsState()
    val customProductPrices by viewModel.customProductPrices.collectAsState()

    var editingProduct by remember { mutableStateOf<AdminProductInfo?>(null) }
    var newPriceInput by remember { mutableStateOf("") }

    val adminProducts = remember {
        listOf(
            AdminProductInfo("aeroponic_tower_stand", "Aeroponic Vertical Tower Stand", "Aeroponics", 3999.0, Icons.Default.VerticalShades),
            AdminProductInfo("submersible_mist_pump", "Submersible High-Pressure Mist Pump", "Aeroponics", 1500.0, Icons.Default.WaterDrop),
            AdminProductInfo("misting_nozzles_12", "Aeroponic Misting Nozzles (12 Pcs)", "Aeroponics", 399.0, Icons.Default.Grain),
            AdminProductInfo("hydroponic_net_pots", "Hydroponic Net Pots (50 Pcs, 2\")", "Aeroponics", 300.0, Icons.Default.GridOn),
            AdminProductInfo("liquid_nutrient_ab", "Premium Liquid Nutrient A & B (1L each)", "Aeroponics", 799.0, Icons.Default.Opacity),
            AdminProductInfo("flexible_hose_50", "Agri-Grade Flexible Hose Pipe (50m)", "Irrigation", 999.0, Icons.Default.RingVolume),
            AdminProductInfo("drip_lateral_100", "PVC Lateral Drip Irrigation Pipe (100m)", "Irrigation", 1199.0, Icons.Default.Waves),
            AdminProductInfo("digital_soil_tester", "3-in-1 pH & Moisture Soil Tester", "Tools", 900.0, Icons.Default.Science),
            AdminProductInfo("organic_vermicompost", "Organic Vermicompost booster (10 kg)", "Tools", 399.0, Icons.Default.Eco),
            AdminProductInfo("seed_sowing_machine", "Handheld Easy-Seed Sower", "Tools", 700.0, Icons.Default.Construction)
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Live Catalog & Inventory Manager",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Update real-time stock levels, adjust localized pricing matrices, and monitor threshold alerts.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(adminProducts) { product ->
            val stock = productStock[product.id] ?: 10
            val customPrice = customProductPrices[product.id]
            val activePrice = customPrice ?: product.basePrice

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_inventory_card_${product.id}"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Product Icon Box
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = product.icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Product Title and Category
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = product.category,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = product.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Price: ₹${String.format(Locale.US, "%,.2f", activePrice)}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (customPrice != null) Color(0xFFC62828) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (customPrice != null) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "(Adjusted)",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFC62828)
                                    )
                                }
                            }
                        }

                        // Stock Warning Badge
                        Box(
                            modifier = Modifier
                                .background(
                                    color = when {
                                        stock == 0 -> Color(0xFFFFEBEE)
                                        stock <= 10 -> Color(0xFFFFF3E0)
                                        else -> Color(0xFFE8F5E9)
                                    },
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = when {
                                    stock == 0 -> "OUT OF STOCK"
                                    stock <= 10 -> "LOW STOCK ($stock)"
                                    else -> "IN STOCK ($stock)"
                                },
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    stock == 0 -> Color(0xFFC62828)
                                    stock <= 10 -> Color(0xFFEF6C00)
                                    else -> Color(0xFF2E7D32)
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(10.dp))

                    // Controls Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Stock Adjuster
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Adjust Stock:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            FilledIconButton(
                                onClick = { viewModel.updateProductStock(product.id, stock - 1) },
                                modifier = Modifier.size(28.dp).testTag("btn_stock_minus_${product.id}"),
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrement stock", modifier = Modifier.size(16.dp))
                            }

                            Text(
                                text = stock.toString(),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.testTag("stock_text_${product.id}")
                            )

                            FilledIconButton(
                                onClick = { viewModel.updateProductStock(product.id, stock + 1) },
                                modifier = Modifier.size(28.dp).testTag("btn_stock_plus_${product.id}"),
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Increment stock", modifier = Modifier.size(16.dp))
                            }
                        }

                        // Price Edit Action Button
                        Button(
                            onClick = {
                                editingProduct = product
                                newPriceInput = activePrice.toString()
                            },
                            modifier = Modifier
                                .height(28.dp)
                                .testTag("btn_edit_price_${product.id}"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                                contentColor = MaterialTheme.colorScheme.secondary
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit Price", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (editingProduct != null) {
        val prod = editingProduct!!
        AlertDialog(
            onDismissRequest = { editingProduct = null },
            title = { Text("Set Custom Price", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Modify listing price for ${prod.name}. The catalog and farmer screens will immediately synchronize.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = newPriceInput,
                        onValueChange = { newPriceInput = it },
                        label = { Text("Price (₹)") },
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_price_field")
                    )
                    Row(
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextButton(
                            onClick = {
                                viewModel.updateProductPrice(prod.id, 0.0) // reset to base price
                                editingProduct = null
                            }
                        ) {
                            Text("Reset to Base", color = Color(0xFFC62828))
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val input = newPriceInput.toDoubleOrNull()
                        if (input != null && input >= 0) {
                            viewModel.updateProductPrice(prod.id, input)
                        }
                        editingProduct = null
                    },
                    modifier = Modifier.testTag("confirm_price_button")
                ) {
                    Text("Apply Price")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingProduct = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun CustomerInquiriesTab(viewModel: KrishiViewModel) {
    val inquiries by viewModel.customerInquiries.collectAsState()
    var expandedReplyInquiryId by remember { mutableStateOf<String?>(null) }
    var replyText by remember { mutableStateOf("") }

    val sdf = remember { java.text.SimpleDateFormat("dd MMM, hh:mm a", java.util.Locale.US) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Customer Inquiry Dispatch Log",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Respond directly to farmer product queries. Replies write instantly to farmer AI chat logs as Official Expert guidance.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (inquiries.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.QuestionAnswer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No customer inquiries recorded yet",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(inquiries) { inquiry ->
                val isPending = inquiry.status == "Pending"
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_inquiry_card_${inquiry.id}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isPending) {
                            MaterialTheme.colorScheme.surface
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        }
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isPending) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        } else {
                            Color.Transparent
                        }
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(
                                        color = if (isPending) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isPending) Icons.Default.ContactSupport else Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = if (isPending) MaterialTheme.colorScheme.primary else Color(0xFF2E7D32),
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = inquiry.farmerName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                color = if (isPending) Color(0xFFFFF3E0) else Color(0xFFE8F5E9),
                                                shape = RoundedCornerShape(4.dp)
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = inquiry.status.uppercase(java.util.Locale.ROOT),
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isPending) Color(0xFFE65100) else Color(0xFF2E7D32)
                                        )
                                    }
                                }

                                Text(
                                    text = "Product: ${inquiry.productName}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )

                                Text(
                                    text = inquiry.message,
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 15.sp
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = sdf.format(java.util.Date(inquiry.timestamp)),
                                    fontSize = 9.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                )
                            }
                        }

                        if (isPending) {
                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            Spacer(modifier = Modifier.height(8.dp))

                            if (expandedReplyInquiryId == inquiry.id) {
                                // Inline reply field
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = replyText,
                                        onValueChange = { replyText = it },
                                        placeholder = { Text("Write official expert reply...") },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth().testTag("reply_input_field"),
                                        maxLines = 4
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        TextButton(
                                            onClick = {
                                                expandedReplyInquiryId = null
                                                replyText = ""
                                            }
                                        ) {
                                            Text("Cancel")
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Button(
                                            onClick = {
                                                if (replyText.trim().isNotEmpty()) {
                                                    viewModel.replyToInquiry(inquiry.id, replyText)
                                                    expandedReplyInquiryId = null
                                                    replyText = ""
                                                }
                                            },
                                            modifier = Modifier.testTag("btn_submit_reply_${inquiry.id}"),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                                        ) {
                                            Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Send Official Reply", fontSize = 11.sp)
                                        }
                                    }
                                }
                            } else {
                                // Row of buttons to Reply or Resolve
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(
                                        onClick = { viewModel.resolveInquiry(inquiry.id) },
                                        modifier = Modifier.testTag("btn_resolve_${inquiry.id}")
                                    ) {
                                        Text("Mark Resolved", fontSize = 11.sp)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = {
                                            expandedReplyInquiryId = inquiry.id
                                            replyText = ""
                                        },
                                        modifier = Modifier.testTag("btn_expand_reply_${inquiry.id}"),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.Default.Reply, contentDescription = null, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Reply as Expert", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

