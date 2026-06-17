package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AlertEntity

@Composable
fun AdminView(viewModel: KrishiViewModel) {
    val activeFarmers by viewModel.adminActiveFarmers.collectAsState()
    val conversionRate by viewModel.adminConversionRate.collectAsState()
    val alertOpenByUsers by viewModel.adminAlertOpenRate.collectAsState()
    val questionsToday by viewModel.adminTotalQuestionsToday.collectAsState()
    val allAlerts by viewModel.alertsList.collectAsState()

    // Broadcasting Alert Form State
    var alertTitle by remember { mutableStateOf("") }
    var alertMessage by remember { mutableStateOf("") }
    var alertSeverity by remember { mutableStateOf("critical") } // "critical", "warning", "info"
    var alertType by remember { mutableStateOf("disease") } // "disease", "heat_stress", "heavy_rain", "price"

    var showBroadcastSuccess by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- Static Greeting ---
        item {
            Column {
                Text(
                    text = "Admin Console",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
                Text(
                    text = "System health, subscriptions & regional severe alert templates",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // --- System KPI Metrics Grid ---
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
                    color = MaterialTheme.colorScheme.primary
                )
                AdminMetricCard(
                    modifier = Modifier.weight(1f),
                    label = "Queries Today",
                    value = questionsToday.toString(),
                    icon = Icons.Default.QuestionAnswer,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminMetricCard(
                    modifier = Modifier.weight(1f),
                    label = "Premium Conv.",
                    value = "%.1f%%".format(conversionRate),
                    icon = Icons.Default.TrendingUp,
                    color = Color(0xFF0F9D58)
                )
                AdminMetricCard(
                    modifier = Modifier.weight(1f),
                    label = "Alert Open Rate",
                    value = "$alertOpenByUsers%",
                    icon = Icons.Default.Checklist,
                    color = Color(0xFF1E88E5)
                )
            }
        }

        // --- Severe Alert Broadcaster form ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Severe Weather & Disease Broadcaster",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Push real-time warnings directly into the farmer's notification registry. Fully simulated local SQLite dispatching.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = alertTitle,
                        onValueChange = { alertTitle = it },
                        label = { Text("Alert Title") },
                        placeholder = { Text("e.g. Swarm Pest sighting in Vidarbha") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("admin_alert_title"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = alertMessage,
                        onValueChange = { alertMessage = it },
                        label = { Text("Advisory Message Content") },
                        placeholder = { Text("Write detailed instructions for moisture, soil or chemical safety...") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("admin_alert_body")
                    )

                    // Severity Selector Chips
                    Column {
                        Text(
                            text = "Set Advisory Severity:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = alertSeverity == "critical",
                                onClick = { alertSeverity = "critical" },
                                label = { Text("Critical (Red)") }
                            )
                            FilterChip(
                                selected = alertSeverity == "warning",
                                onClick = { alertSeverity = "warning" },
                                label = { Text("Warning (Gold)") }
                            )
                            FilterChip(
                                selected = alertSeverity == "info",
                                onClick = { alertSeverity = "info" },
                                label = { Text("Info (Green)") }
                            )
                        }
                    }

                    // Alert Type Selector Chips
                    Column {
                        Text(
                            text = "Select Category:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = alertType == "disease",
                                onClick = { alertType = "disease" },
                                label = { Text("Disease") }
                            )
                            FilterChip(
                                selected = alertType == "heat_stress",
                                onClick = { alertType = "heat_stress" },
                                label = { Text("Heat") }
                            )
                            FilterChip(
                                selected = alertType == "heavy_rain",
                                onClick = { alertType = "heavy_rain" },
                                label = { Text("Rain") }
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (alertTitle.trim().isNotEmpty() && alertMessage.trim().isNotEmpty()) {
                                viewModel.insertCustomAlert(alertType, alertTitle, alertMessage, alertSeverity)
                                alertTitle = ""
                                alertMessage = ""
                                showBroadcastSuccess = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("btn_broadcast_alert"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(imageVector = Icons.Default.Campaign, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Broadcast severe alert now", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // --- Alert Dispatcher Log ---
        item {
            Text(
                text = "Dispatched Alerts Registry (${allAlerts.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        if (allAlerts.isEmpty()) {
            item {
                Text(
                    text = "No active notifications dispatched.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(allAlerts) { alert ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = alert.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = alert.message,
                                fontSize = 11.sp,
                                maxLines = 1,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { viewModel.deleteAlertItem(alert) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Remove alert log",
                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showBroadcastSuccess) {
        AlertDialog(
            onDismissRequest = { showBroadcastSuccess = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Campaign, contentDescription = null, tint = Color(0xFFC62828))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Alert Dispatched!")
                }
            },
            text = {
                Text("Your agricultural warn template has been pushed to the Sqlite Database successfully. All active farmer interfaces will instantly display this alert on their feeds.")
            },
            confirmButton = {
                Button(onClick = { showBroadcastSuccess = false }) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
fun AdminMetricCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
                Icon(imageVector = icon, contentDescription = label, tint = color, modifier = Modifier.size(16.dp))
            }
            Text(text = value, fontSize = 24.sp, fontWeight = FontWeight.Black, color = color)
        }
    }
}
