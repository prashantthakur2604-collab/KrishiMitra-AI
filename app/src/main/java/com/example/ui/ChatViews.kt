package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChatMessageEntity
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatView(viewModel: KrishiViewModel) {
    val messages by viewModel.chatHistory.collectAsState()
    val isComputing by viewModel.isComputingAi.collectAsState()
    val aiMode by viewModel.aiSelectionMode.collectAsState()
    val isPremium by viewModel.isPremium.collectAsState()
    val dailyCount by viewModel.dailyQueryCount.collectAsState()
    
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    
    var inputText by remember { mutableStateOf("") }

    // Auto scroll to bottom when new message arrives
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // --- Header Mode Selector ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "AI Advisor: $aiMode Mode",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (aiMode == "Standard") "Uses gemini-3.5-flash with Google Grounding" else "Uses gemini-3.1-pro-preview with HIGH Thinking",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = { viewModel.toggleAiMode() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (aiMode == "Standard") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(34.dp).testTag("mode_toggle")
                    ) {
                        Text("Switch", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Sub Info & Daily Gating Progress Bar
                if (!isPremium) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Free Daily Questions: $dailyCount / 3",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Upgrade for unlimited chats",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { dailyCount.toFloat() / 3f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .clip(CircleShape),
                        color = if (dailyCount >= 3) Color.Red else MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                } else {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Premium Activated",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Premium Plan: Unlimited advisory & Diagnostics active",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // --- Stream Indicator Sync Panel ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(Color(0xFF4CAF50), CircleShape)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Offline-first synced",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // --- Chat Thread ---
        if (messages.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Agriculture,
                        contentDescription = "Farm Assistant",
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Ask KrishiMitra",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Ask about soybean leaf rust, pest control, weather guidelines, soil nutrition or harvesting windows.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SuggestionChip(
                            onClick = { inputText = "What fertilizer is best for soybean in Kharif?" },
                            label = { Text("Soybean Fertilizer") }
                        )
                        SuggestionChip(
                            onClick = { inputText = "How do I control Fall Armyworm pest?" },
                            label = { Text("FAW Pest Control") }
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(messages) { msg ->
                    ChatBubbleItem(msg)
                }

                if (isComputing) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "KrishiMitra is analyzing field data...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // --- Chat Controls ---
        Card(
            modifier = Modifier
                .fillMaxWidth(),
            elevation = CardDefaults.cardElevation(2.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.clearChatHistory() },
                    colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Clear Chat"
                    )
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Ask KrishiMitra...", fontSize = 14.sp) },
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp)
                        .testTag("chat_input"),
                    textStyle = TextStyle(fontSize = 14.sp),
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    )
                )

                FloatingActionButton(
                    onClick = {
                        if (inputText.trim().isNotEmpty()) {
                            viewModel.sendFarmerMessage(inputText)
                            inputText = ""
                            focusManager.clearFocus()
                        }
                    },
                    modifier = Modifier
                        .size(42.dp)
                        .testTag("send_button"),
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    elevation = FloatingActionButtonDefaults.elevation(0.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send Message",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ChatBubbleItem(message: ChatMessageEntity) {
    val isUser = message.role == "user"
    val alignment = if (isUser) Alignment.End else Alignment.Start
    val containerBg = if (isUser) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
    }
    val contentColor = if (isUser) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    val bubbleShape = if (isUser) {
        RoundedCornerShape(16.dp, 16.dp, 2.dp, 16.dp)
    } else {
        RoundedCornerShape(16.dp, 16.dp, 16.dp, 2.dp)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 2.dp)
        ) {
            Icon(
                imageVector = if (isUser) Icons.Default.Person else Icons.Default.Agriculture,
                contentDescription = null,
                tint = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (isUser) "Farmer" else "KrishiMitra AI",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
            if (!isUser && message.modelName.isNotEmpty()) {
                Spacer(modifier = Modifier.width(6.dp))
                Badge(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.scale(0.85f)
                ) {
                    Text(if (message.modelName.contains("pro")) "Deep Diagnostic" else "Standard")
                }
            }
        }

        Box(
            modifier = Modifier
                .widthIn(max = 290.dp)
                .background(containerBg, bubbleShape)
                .padding(12.dp)
        ) {
            Column {
                if (isUser) {
                    Text(
                        text = message.content,
                        color = contentColor,
                        fontSize = 14.sp,
                        lineHeight = 18.sp
                    )
                } else {
                    FormattedAiAnswer(message.content, contentColor)
                }

                // Show source links if grounding was used
                if (!isUser && message.usedGrounding && message.rawSearchSuggestions.isNotEmpty()) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = "Search",
                            tint = Color(0xFF1E88E5),
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "Sources: ${message.rawSearchSuggestions}",
                            fontSize = 10.sp,
                            color = Color(0xFF1E88E5),
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
        
        Text(
            text = formatTime(message.timestamp),
            style = MaterialTheme.typography.labelSmall,
            fontSize = 9.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier.padding(top = 2.dp, start = 4.dp)
        )
    }
}

@Composable
fun FormattedAiAnswer(content: String, contentColor: Color) {
    val lines = content.split("\n")
    
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        var currentSection = ""
        var bufferSectionText = StringBuilder()

        for (line in lines) {
            val isHeader = line.contains("Problem") || line.contains("समस्या") ||
                           line.contains("Likely reason") || line.contains("संभावित कारण") ||
                           line.contains("What to do") || line.contains("अभी क्या करें") ||
                           line.contains("What to monitor") || line.contains("आगे क्या निगरानी करें") ||
                           line.startsWith("1.") || line.startsWith("2.") || line.startsWith("3.") || line.startsWith("4.")

            if (isHeader) {
                if (bufferSectionText.isNotEmpty()) {
                    SectionCard(currentSection, bufferSectionText.toString().trim(), contentColor)
                    bufferSectionText = StringBuilder()
                }
                currentSection = line
            } else {
                if (line.trim().isNotEmpty()) {
                    bufferSectionText.append(line).append("\n")
                }
            }
        }

        // Flush remaining buffer
        if (bufferSectionText.isNotEmpty() || currentSection.isNotEmpty()) {
            val title = if (currentSection.isNotEmpty()) currentSection else "General Guidance"
            SectionCard(title, bufferSectionText.toString().trim(), contentColor)
        }
    }
}

@Composable
fun SectionCard(header: String, text: String, color: Color) {
    val (icon, tint) = when {
        header.contains("1") || header.contains("Problem") || header.contains("समस्या") -> {
            Icons.Default.Warning to MaterialTheme.colorScheme.error
        }
        header.contains("2") || header.contains("reason") || header.contains("कारण") -> {
            Icons.Default.HelpCenter to Color(0xFFE65100)
        }
        header.contains("3") || header.contains("do now") || header.contains("क्या करें") -> {
            Icons.Default.Agriculture to Color(0xFF2E7D32)
        }
        header.contains("4") || header.contains("monitor") || header.contains("निगरानी") -> {
            Icons.Default.Visibility to Color(0xFF1565C0)
        }
        else -> {
            Icons.Default.Info to MaterialTheme.colorScheme.secondary
        }
    }

    Column(modifier = Modifier.padding(vertical = 2.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 2.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = header.replace(Regex("^[1-4]\\.\\s*"), ""),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = tint
            )
        }
        Text(
            text = text,
            fontSize = 13.sp,
            color = color,
            lineHeight = 17.sp,
            modifier = Modifier.padding(start = 22.dp)
        )
    }
}

fun formatTime(timestamp: Long): String {
    return SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(timestamp))
}

// Utility extension for local component scaling
fun Modifier.scale(scale: Float): Modifier = this.then(Modifier.size((16 * scale).dp))
