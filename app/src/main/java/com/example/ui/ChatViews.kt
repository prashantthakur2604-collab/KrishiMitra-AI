package com.example.ui

import com.example.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChatMessageEntity
import androidx.compose.foundation.BorderStroke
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

    // Sub-tab selection state
    var activeChatSubTab by remember { mutableStateOf(0) }
    val chatSubTabs = listOf("Krishi AI Chat", "Krishi Mandi", "Sarkari Yojana")
    val subTabIcons = listOf(Icons.Default.ChatBubble, Icons.Default.TrendingUp, Icons.Default.AccountBalance)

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
        // --- Tab Row Selector ---
        TabRow(
            selectedTabIndex = activeChatSubTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth().testTag("chat_dashboard_tabrow")
        ) {
            chatSubTabs.forEachIndexed { index, title ->
                Tab(
                    selected = activeChatSubTab == index,
                    onClick = { activeChatSubTab = index },
                    icon = {
                        Icon(
                            imageVector = subTabIcons[index],
                            contentDescription = title,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    text = { 
                        Text(
                            text = title, 
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ) 
                    },
                    modifier = Modifier.testTag("chat_sub_tab_$index")
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (activeChatSubTab) {
                0 -> {
                    Column(modifier = Modifier.fillMaxSize()) {
        // --- Header Mode Selector ---
        val aiGradient = if (aiMode == "Standard") {
            Brush.linearGradient(
                colors = listOf(
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f),
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                )
            )
        }
        val cardBorderColor = if (aiMode == "Standard") MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f)

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, cardBorderColor)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(aiGradient)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Circular Avatar of friendly Krishi Advisor
                            Image(
                                painter = painterResource(id = R.drawable.img_krishi_advisor_1782302530301),
                                contentDescription = "Friendly Krishi Advisor",
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(10.dp))

                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(
                                                if (aiMode == "Standard") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                                                CircleShape
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "AI Advisor: $aiMode Mode",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = if (aiMode == "Standard") "Uses gemini-3.5-flash with Google Grounding" else "Uses gemini-3.1-pro-preview with HIGH Thinking",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 10.sp,
                                    lineHeight = 12.sp
                                )
                            }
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

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Chat Language (संवाद भाषा)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                val activeProfile by viewModel.activeProfile.collectAsState()
                val currentLang = activeProfile?.language ?: "en"
                val langOptions = listOf(
                    "en" to "English",
                    "hi" to "हिन्दी (Hindi)",
                    "mr" to "मराठी (Marathi)",
                    "te" to "తెలుగు (Telugu)",
                    "ta" to "தமிழ் (Tamil)"
                )
                val selectedLabel = langOptions.find { it.first == currentLang }?.second ?: "English"
                var expanded by remember { mutableStateOf(false) }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("language_dropdown_container")
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expanded = true }
                            .testTag("language_dropdown_trigger"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Translate,
                                    contentDescription = "Select Language",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = selectedLabel,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Icon(
                                imageVector = if (expanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                                contentDescription = "Dropdown Indicator",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .background(MaterialTheme.colorScheme.surface)
                    ) {
                        langOptions.forEach { (langCode, langLabel) ->
                            val isSelected = currentLang == langCode
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = langLabel,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                            fontSize = 13.sp
                                        )
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Selected",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                },
                                onClick = {
                                    expanded = false
                                    activeProfile?.let { p ->
                                        viewModel.updateProfileInfo(
                                            fullName = p.fullName,
                                            phone = p.phone,
                                            language = langCode,
                                            state = p.state,
                                            district = p.district,
                                            village = p.village
                                        )
                                    }
                                },
                                modifier = Modifier.testTag("lang_option_$langCode")
                            )
                        }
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
            val scrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // --- Visual Farm Header ---
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_weather_farm_1782302513054),
                            contentDescription = "Farm Background",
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
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            val activeProfile by viewModel.activeProfile.collectAsState()
                            val currentLang = activeProfile?.language ?: "en"

                            Text(
                                text = when (currentLang) {
                                    "hi" -> "कृषिमित्र AI सलाहकार"
                                    "mr" -> "कृषिमित्र AI सल्लागार"
                                    "te" -> "కృషిమిత్ర AI సలహాదారు"
                                    "ta" -> "கிருஷ்மித்ரா AI ஆலோசகர்"
                                    else -> "KrishiMitra AI Advisor"
                                },
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = when (currentLang) {
                                    "hi" -> "फसल स्वास्थ्य, कीट निदान और उन्नत कृषि पद्धतियों के बारे में पूछें।"
                                    "mr" -> "पीक आरोग्य, कीड नियंत्रण आणि प्रगत कृषी पद्धतींविषयी विचारून पहा।"
                                    "te" -> "పంట ఆరోగ్యం, పురుగుల నివారణ మరియు ఆధునిక వ్యవసాయ పద్ధతుల గురించి అడగండి."
                                    "ta" -> "பயிர் ஆரோக்கியம், பூச்சி கட்டுப்பாடு மற்றும் நவீன விவசாய முறைகள் பற்றி கேளுங்கள்."
                                    else -> "Ask about crop health, pest diagnostics & advanced farming practices."
                                },
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.85f),
                                lineHeight = 14.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- Weather Forecast Widget ---
                WeatherForecastWidget(viewModel)

                Spacer(modifier = Modifier.height(16.dp))

                val activeProfile by viewModel.activeProfile.collectAsState()
                val currentLang = activeProfile?.language ?: "en"

                // --- Section 1: Crop Health ---
                Text(
                    text = when (currentLang) {
                        "hi" -> "फसल स्वास्थ्य और रोग निदान"
                        "mr" -> "पीक आरोग्य आणि रोग निदान"
                        "te" -> "పంట ఆరోగ్యం & వ్యాధి నిర్ధారణ"
                        "ta" -> "பயிர் ஆரோக்கியம் & நோய் கண்டறிதல்"
                        else -> "Crop Health & Diagnostics"
                    },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.Start).padding(start = 4.dp, bottom = 8.dp)
                )

                // 3 Cards for Crop Health
                val cropHealthCards = when (currentLang) {
                    "hi" -> listOf(
                        Triple("कीट और कीड़े", "फॉल आर्मीवर्म या तना छेदक कीटों को कैसे पहचानें और नियंत्रित करें?", Icons.Default.BugReport),
                        Triple("पत्ती रोग और धब्बे", "सोयाबीन की पत्तियों पर पीले धब्बे या जंग रोग का इलाज क्या है?", Icons.Default.Eco),
                        Triple("पोषक तत्वों की कमी", "पत्तियों के रंग से नाइट्रोजन, फॉस्फोरस या जिंक की कमी कैसे पहचानें?", Icons.Default.Science)
                    )
                    "mr" -> listOf(
                        Triple("कीड आणि रोग", "लष्करी अळी किंवा खोडकिडा कीड कशी ओळखावी व नियंत्रण करावे?", Icons.Default.BugReport),
                        Triple("तांबेरा आणि ठिपके", "सोयाबीनच्या पानांवरील पिवळे ठिपके किंवा तांबेरा रोगाचे उपाय काय आहेत?", Icons.Default.Eco),
                        Triple("अन्नाची कमतरता", "पानांच्या रंगावरून नायट्रोजन, फॉस्फरस किंवा जस्तची कमतरता कशी ओळखावी?", Icons.Default.Science)
                    )
                    "te" -> listOf(
                        Triple("తెగుళ్లు & పురుగులు", "కత్తెర పురుగు లేదా కాండం తొలిచే పురుగును ఎలా గుర్తించి నివారించాలి?", Icons.Default.BugReport),
                        Triple("ఆకు మచ్చలు & తెగుళ్లు", "సోయాబీన్ ఆకులపై పసుపు మచ్చలు లేదా తుప్పు తెగుళ్లకు నివారణ ఏమిటి?", Icons.Default.Eco),
                        Triple("పోషకాల లోపం", "ఆకుల రంగు ఆధారంగా నైట్రోజన్, ఫాస్ఫరస్ లేదా జింక్ లోపాలను ఎలా గుర్తించాలి?", Icons.Default.Science)
                    )
                    "ta" -> listOf(
                        Triple("பூச்சிகள் & புழுக்கள்", "படைப்புழு அல்லது தண்டு துளைப்பான் பூச்சிகளை எவ்வாறு கண்டறிந்து கட்டுப்படுத்துவது?", Icons.Default.BugReport),
                        Triple("இலை நோய்கள் & புள்ளிகள்", "சோயாபீன் இலைகளில் மஞ்சள் புள்ளிகள் அல்லது துரு நோய் சிகிச்சை என்ன?", Icons.Default.Eco),
                        Triple("ஊட்டச்சத்து குறைபாடு", "இலை நிறம் மூலம் நைட்ரஜன், பாஸ்பரஸ் அல்லது துத்தநாக குறைபாட்டை எவ்வாறு கண்டறிவது?", Icons.Default.Science)
                    )
                    else -> listOf(
                        Triple("Pests & Insects", "How do I identify and manage Fall Armyworm or stem borer pests?", Icons.Default.BugReport),
                        Triple("Leaf Diseases & Rust", "What is the treatment for yellow mosaic spots or leaf rust on soybeans?", Icons.Default.Eco),
                        Triple("Nutrient Deficiencies", "How do I diagnose Nitrogen, Phosphorus, or Zinc deficiency from leaf color?", Icons.Default.Science)
                    )
                }

                cropHealthCards.forEach { (title, prompt, icon) ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                            .clickable { inputText = prompt }
                            .testTag("suggestion_card_${title.replace(" ", "_").lowercase()}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = title,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = prompt,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 14.sp
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Ask",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- Section 2: Farming Practices ---


                // --- Section 2: Farming Practices ---
                Text(
                    text = when (currentLang) {
                        "hi" -> "उन्नत कृषि पद्धतियाँ"
                        "mr" -> "प्रगत कृषी पद्धती"
                        "te" -> "ఆధునిక వ్యవసాయ పద్ధతులు"
                        "ta" -> "நவீன விவசாய முறைகள்"
                        else -> "Modern Farming Practices"
                    },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.align(Alignment.Start).padding(start = 4.dp, bottom = 8.dp)
                )

                // 3 Cards for Farming Practices
                val farmingCards = when (currentLang) {
                    "hi" -> listOf(
                        Triple("उर्वरक एवं खाद योजना", "सोयाबीन फसल के लिए सबसे अच्छा एनपीके (NPK) उर्वरक अनुपात और समय-सारणी क्या है?", Icons.Default.WaterDrop),
                        Triple("फसल चक्र चक्र", "मिट्टी की उर्वरता बढ़ाने के लिए सोयाबीन के बाद बोने के लिए सबसे अच्छी फसलें कौन सी हैं?", Icons.Default.Autorenew),
                        Triple("जैविक खाद और कंपोस्ट", "मैं अपने खेत पर घर बैठे अच्छी गुणवत्ता वाली जैविक खाद या केंचुआ खाद कैसे तैयार कर सकता हूँ?", Icons.Default.WbSunny)
                    )
                    "mr" -> listOf(
                        Triple("खत नियोजन मार्गदर्शक", "सोयाबीन पिकासाठी खतांचे सर्वोत्तम एनपीके (NPK) प्रमाण आणि देण्याची वेळ कोणती आहे?", Icons.Default.WaterDrop),
                        Triple("पीक फेरपालट पद्धती", "जमिनीचा कस वाढवण्यासाठी सोयाबीन काढणीनंतर कोणती पिके घ्यावीत?", Icons.Default.Autorenew),
                        Triple("सेंद्रिय कंपोस्ट खत", "माझ्या शेतात उत्कृष्ट दर्जाचे सेंद्रिय कंपोस्ट किंवा गांडूळ खत बनवण्याची सोपी पद्धत सांगा.", Icons.Default.WbSunny)
                    )
                    "te" -> listOf(
                        Triple("ఎరువుల ప్రణాళిక", "సోయాబీన్ పంటకు ఉత్తమమైన ఎన్‌పికె (NPK) ఎరువుల మోతాదు మరియు విత్తే సమయం ఎంత?", Icons.Default.WaterDrop),
                        Triple("పంట మార్పిడి విధానం", "నేల సారాన్ని పెంచడానికి సోయాబీన్ తర్వాత సాగు చేయదగిన ఉత్తమ పంటలు ఏవి?", Icons.Default.Autorenew),
                        Triple("సేంద్రీయ ఎరువుల తయారీ", "నా పొలంలో నాణ్యమైన సేంద్రీయ ఎరువులు లేదా కంపోస్ట్ తయారు చేయడానికి సులభమైన పద్ధతి ఏమిటి?", Icons.Default.WbSunny)
                    )
                    "ta" -> listOf(
                        Triple("உரம் இடுதல் திட்டம்", "சோயாபீன் பயிருக்கு சிறந்த என்.பி.கே (NPK) உர அளவு மற்றும் அட்டவணை என்ன?", Icons.Default.WaterDrop),
                        Triple("பயிர் சுழற்சி முறை", "மண் வளத்தை மேம்படுத்த சோயாபீனுக்கு பின் பயிரிட சிறந்த பயிர்கள் யாவை?", Icons.Default.Autorenew),
                        Triple("இயற்கை உரம் தயாரித்தல்", "என் பண்ணையில் உயர்தர இயற்கை உரம் அல்லது மண்புழு உரம் தயாரிக்கும் எளிய முறை எது?", Icons.Default.WbSunny)
                    )
                    else -> listOf(
                        Triple("Fertilizer Schedule", "What is the best NPK fertilizer ratio and schedule for Kharif soybean?", Icons.Default.WaterDrop),
                        Triple("Crop Rotation Guide", "What are the optimal crops to rotate after soybean to improve soil nitrogen and health?", Icons.Default.Autorenew),
                        Triple("Organic Composting", "How do I prepare high-quality organic compost or vermicompost step-by-step on my farm?", Icons.Default.WbSunny)
                    )
                }

                farmingCards.forEach { (title, prompt, icon) ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                            .clickable { inputText = prompt }
                            .testTag("suggestion_card_${title.replace(" ", "_").lowercase()}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = title,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = prompt,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 14.sp
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Ask",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- Section 3: Quick Questions ---
                Text(
                    text = when (currentLang) {
                        "hi" -> "त्वरित प्रश्न"
                        "mr" -> "त्वरित प्रश्न"
                        "te" -> "త్వరిత ప్రశ్నలు"
                        "ta" -> "விரைவான கேள்விகள்"
                        else -> "Quick Questions"
                    },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.align(Alignment.Start).padding(start = 4.dp, bottom = 8.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val localizedSuggestions = when (currentLang) {
                        "hi" -> listOf(
                            "सोयाबीन फसल के लिए सबसे अच्छा उर्वरक क्या है?" to "सोयाबीन उर्वरक",
                            "तंबाकू की इल्ली का नियंत्रण कैसे करें?" to "कीट नियंत्रण",
                            "सोयाबीन की पत्तियों पर पीले धब्बे क्यों होते हैं?" to "पीला पत्ता धब्बा",
                            "घर पर जैविक खाद बनाने की सबसे अच्छा विधि क्या है?" to "जैविक खाद"
                        )
                        "mr" -> listOf(
                            "सोयाबीन पिकासाठी सर्वात चांगले खत कोणते आहे?" to "सोयाबीन खत नियोजन",
                            "लष्करी अळीचे नियंत्रण कसे करावे?" to "कीड नियंत्रण",
                            "सोयाबीनची पाने पिवळी पडण्याची कारणे काय आहेत?" to "पिवळी पाने",
                            "घरच्या घरी सेंद्रिय खत बनवण्याची सोपी पद्धत कोणती?" to "सेंद्रिय खत"
                        )
                        "te" -> listOf(
                            "సోయాబీన్ పంటకు ఏ ఎరువులు ఉత్తమం?" to "సోయాబీన్ ఎరువులు",
                            "లద్దె పురుగు నివారణ ఎలా చేయాలి?" to "కీటక నివారణ",
                            "సోయాబీన్ ఆకులు పసుపు రంగులోకి మారడానికి కారణం ఏమిటి?" to "పసుపు ఆకు మచ్చలు",
                            "సేంద్రీయ ఎరువుల తయారీ విధానం ఏమిటి?" to "సేంద్రీయ ఎరువులు"
                        )
                        "ta" -> listOf(
                            "சோயாபீனுக்கு என்ன உரம் சிறந்தது?" to "சோயாபீன் உரம்",
                            "படைப்புழு தாக்குதலை எவ்வாறு கட்டுப்படுத்துவது?" to "பூச்சி கட்டுப்பாடு",
                            "சோயாபீன் இலைகளில் மஞ்சள் புள்ளிகள் ஏன் ஏற்படுகின்றன?" to "இலைப்புள்ளி நோய்",
                            "இயற்கை உரம் தயாரிக்கும் சிறந்த முறை எது?" to "இயற்கை உரம்"
                        )
                        else -> listOf(
                            "What fertilizer is best for soybean in Kharif?" to "Soybean Fertilizer",
                            "How do I control Fall Armyworm pest?" to "FAW Pest Control",
                            "Why are there yellow spots on soybean leaves?" to "Yellow Leaf Spots",
                            "What is the best method for crop rotation after soybean?" to "Crop Rotation Plan"
                        )
                    }

                    localizedSuggestions.forEach { (promptText, displayLabel) ->
                        SuggestionChip(
                            onClick = { inputText = promptText },
                            label = { Text(displayLabel, fontSize = 12.sp) },
                            modifier = Modifier.testTag("suggestion_${displayLabel.replace(" ", "_").replace("(", "").replace(")", "").lowercase(java.util.Locale.ROOT)}")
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
                1 -> {
                    KrishiMandiView(viewModel)
                }
                2 -> {
                    SarkariYojanaView(viewModel)
                }
            }
        }
    }
}

@Composable
fun ChatBubbleItem(message: ChatMessageEntity) {
    val coroutineScope = rememberCoroutineScope()
    var isTranslating by remember { mutableStateOf(false) }
    var translatedText by remember { mutableStateOf<String?>(null) }
    var selectedTransLang by remember { mutableStateOf<String?>(null) }
    var showTransMenu by remember { mutableStateOf(false) }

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
                    if (translatedText != null) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                                    .padding(vertical = 4.dp, horizontal = 8.dp)
                                    .padding(bottom = 6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Translate,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(10.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Translated (अनुवादित): $selectedTransLang",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(
                                        text = "Original",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.clickable {
                                            translatedText = null
                                            selectedTransLang = null
                                        }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            FormattedAiAnswer(translatedText!!, contentColor)
                        }
                    } else {
                        FormattedAiAnswer(message.content, contentColor)
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalDivider(color = contentColor.copy(alpha = 0.1f))
                    Spacer(modifier = Modifier.height(4.dp))

                    if (isTranslating) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(12.dp),
                                strokeWidth = 1.5.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Translating with Gemini...",
                                fontSize = 10.sp,
                                color = contentColor.copy(alpha = 0.7f)
                            )
                        }
                    } else {
                        Box {
                            Row(
                                modifier = Modifier
                                    .clickable { showTransMenu = true }
                                    .padding(vertical = 2.dp)
                                    .testTag("translate_trigger_${message.id}"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Translate,
                                    contentDescription = "Translate advice",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Translate Advice (अनुवाद)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            DropdownMenu(
                                expanded = showTransMenu,
                                onDismissRequest = { showTransMenu = false }
                            ) {
                                val targetLangs = listOf(
                                    Triple("hi", "Hindi (हिन्दी)", "हिन्दी"),
                                    Triple("mr", "Marathi (मराठी)", "मराठी"),
                                    Triple("te", "Telugu (తెలుగు)", "తెలుగు"),
                                    Triple("ta", "Tamil (தமிழ்)", "தமிழ்")
                                )
                                targetLangs.forEach { (langCode, langName, shortLabel) ->
                                    DropdownMenuItem(
                                        text = { Text(langName, fontSize = 13.sp) },
                                        onClick = {
                                            showTransMenu = false
                                            isTranslating = true
                                            selectedTransLang = shortLabel
                                            coroutineScope.launch {
                                                try {
                                                    val result = com.example.network.GeminiService.translateText(
                                                        text = message.content,
                                                        targetLanguageCode = langCode
                                                    )
                                                    translatedText = result
                                                } catch (e: Exception) {
                                                    translatedText = "Error during translation: ${e.localizedMessage}"
                                                } finally {
                                                    isTranslating = false
                                                }
                                            }
                                        },
                                        modifier = Modifier.testTag("translate_to_$langCode")
                                    )
                                }
                            }
                        }
                    }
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

// ==========================================
// --- KRISHI MANDI & APMC INTELLIGENCE ---
// ==========================================

data class MandiRate(
    val cropName: String,
    val avgPrice: Double,
    val minPrice: Double,
    val maxPrice: Double,
    val trend: Double,
    val unit: String = "Quintal"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KrishiMandiView(viewModel: KrishiViewModel) {
    val apmcData = remember {
        mapOf(
            "Nagpur APMC, Maharashtra" to listOf(
                MandiRate("Soybean (सोयाबीन)", 5200.0, 4900.0, 5450.0, 150.0),
                MandiRate("Cotton (कपास)", 6900.0, 6600.0, 7150.0, -100.0),
                MandiRate("Wheat (गेहूं)", 2550.0, 2400.0, 2680.0, 40.0),
                MandiRate("Paddy (धान)", 2180.0, 2050.0, 2250.0, 80.0),
                MandiRate("Gram (चना)", 4900.0, 4750.0, 5050.0, -20.0)
            ),
            "Pune APMC, Maharashtra" to listOf(
                MandiRate("Soybean (सोयाबीन)", 5350.0, 5000.0, 5550.0, 180.0),
                MandiRate("Cotton (कपास)", 7050.0, 6750.0, 7300.0, -50.0),
                MandiRate("Wheat (गेहूं)", 2620.0, 2450.0, 2750.0, 60.0),
                MandiRate("Paddy (धान)", 2250.0, 2100.0, 2350.0, 110.0),
                MandiRate("Gram (चना)", 5050.0, 4800.0, 5200.0, 10.0)
            ),
            "Guntur APMC, Andhra Pradesh" to listOf(
                MandiRate("Soybean (सोयाबीन)", 5100.0, 4850.0, 5300.0, 110.0),
                MandiRate("Cotton (कपास)", 7100.0, 6800.0, 7400.0, 20.0),
                MandiRate("Wheat (गेहूं)", 2480.0, 2350.0, 2600.0, 20.0),
                MandiRate("Paddy (धान)", 2300.0, 2150.0, 2420.0, 150.0),
                MandiRate("Gram (चना)", 4850.0, 4600.0, 4980.0, -40.0)
            ),
            "Indore APMC, Madhya Pradesh" to listOf(
                MandiRate("Soybean (सोयाबीन)", 5400.0, 5100.0, 5650.0, 210.0),
                MandiRate("Cotton (कपास)", 6850.0, 6500.0, 7050.0, -120.0),
                MandiRate("Wheat (गेहूं)", 2500.0, 2380.0, 2620.0, 50.0),
                MandiRate("Paddy (धान)", 2120.0, 1980.0, 2200.0, 30.0),
                MandiRate("Gram (चना)", 4950.0, 4700.0, 5100.0, -10.0)
            )
        )
    }

    var selectedMandi by remember { mutableStateOf(apmcData.keys.first()) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCropForAdvice by remember { mutableStateOf<MandiRate?>(null) }
    
    // Revenue Calculator State
    var acreageInput by remember { mutableStateOf("") }
    var yieldPerAcreInput by remember { mutableStateOf("") }
    var calculatorSelectedRate by remember { mutableStateOf<Double?>(null) }

    val activeProfile by viewModel.activeProfile.collectAsState()
    val currentLang = activeProfile?.language ?: "en"

    // Market Advisor AI State
    val isGeneratingMandiAdvice by viewModel.isGeneratingMandiAdvice.collectAsState()
    val mandiAdviceResult by viewModel.mandiAdviceResult.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Nagpur / Pune / Indore / Guntur Selector Dropdown Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = when (currentLang) {
                            "hi" -> "निकटतम कृषि मंडी (एपीएमसी) चुनें"
                            "mr" -> "जवळची कृषी बाजार समिती (APMC) निवडा"
                            "te" -> "సమీప వ్యవసాయ మార్కెట్ (APMC) ఎంచుకోండి"
                            "ta" -> "அருகிலுள்ள ஒழுங்குமுறை விற்பனைக்கூடத்தைத் தேர்ந்தெடுக்கவும்"
                            else -> "Select Mandi (APMC Market)"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    var expanded by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expanded = true }
                                .testTag("mandi_selector_dropdown"),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Map,
                                        contentDescription = "Mandi Location",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = selectedMandi,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                                Icon(
                                    imageVector = if (expanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                                    contentDescription = "Expand Menu",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            modifier = Modifier.fillMaxWidth(0.9f)
                        ) {
                            apmcData.keys.forEach { mandi ->
                                DropdownMenuItem(
                                    text = { Text(mandi, fontWeight = FontWeight.Medium, fontSize = 14.sp) },
                                    onClick = {
                                        selectedMandi = mandi
                                        expanded = false
                                        selectedCropForAdvice = null
                                        calculatorSelectedRate = null
                                    },
                                    modifier = Modifier.testTag("mandi_option_${mandi.replace(" ", "_")}")
                                )
                            }
                        }
                    }
                }
            }
        }

        // Search Bar & Rates List Card
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { 
                    Text(
                        text = when (currentLang) {
                            "hi" -> "फसल का नाम खोजें (उदा. सोयाबीन)..."
                            "mr" -> "पीक शोधा (उदा. सोयाबीन)..."
                            "te" -> "పంట పేరును శోధించండి..."
                            "ta" -> "பயிரின் பெயரைத் தேடவும்..."
                            else -> "Search crop rates (e.g. Soybean)..."
                        }
                    ) 
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mandi_search_input"),
                shape = RoundedCornerShape(24.dp),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )
        }

        // List of crops
        val rates = apmcData[selectedMandi] ?: emptyList()
        val filteredRates = rates.filter { it.cropName.contains(searchQuery, ignoreCase = true) }

        if (filteredRates.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("No matching crop found in $selectedMandi.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            items(filteredRates) { crop ->
                val isSelected = selectedCropForAdvice?.cropName == crop.cropName
                val trendColor = if (crop.trend >= 0) Color(0xFF4CAF50) else Color(0xFFE51C23)
                val trendIcon = if (crop.trend >= 0) Icons.Default.TrendingUp else Icons.Default.TrendingDown

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedCropForAdvice = crop
                            calculatorSelectedRate = crop.avgPrice
                        }
                        .testTag("mandi_crop_card_${crop.cropName.split(" ").first().lowercase()}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1.5f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = crop.cropName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Avg: ₹${String.format("%,.0f", crop.avgPrice)} / ${crop.unit}",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Range: ₹${String.format("%,.0f", crop.minPrice)} - ₹${String.format("%,.0f", crop.maxPrice)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Sparkline Chart (Visual regression & dashboard quality element)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val path = Path()
                                val points = if (crop.trend >= 0) listOf(10f, 18f, 15f, 25f, 20f, 32f, 30f) else listOf(30f, 25f, 28f, 18f, 20f, 15f, 8f)
                                val xStep = size.width / (points.size - 1)
                                val yMax = size.height
                                path.moveTo(0f, yMax - (points[0] / 35f) * yMax)
                                for (i in 1 until points.size) {
                                    path.lineTo(i * xStep, yMax - (points[i] / 35f) * yMax)
                                }
                                drawPath(
                                    path = path,
                                    color = trendColor,
                                    style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round)
                                )
                            }
                        }

                        // Trend pill
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = trendColor.copy(alpha = 0.15f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = trendIcon,
                                    contentDescription = "Trend Indicator",
                                    tint = trendColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${if (crop.trend >= 0) "+" else ""}₹${crop.trend.toInt()}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = trendColor
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- INTERACTIVE REVENUE ESTIMATOR CALCULATOR ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Calculate,
                            contentDescription = "Calculator",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (currentLang) {
                                "hi" -> "मंडी फसल राजस्व कैलकुलेटर"
                                "mr" -> "उत्पन्न अंदाज कॅल्क्युलेटर"
                                "te" -> "పంట రాబడి కాలిక్యులేటర్"
                                "ta" -> "வருவாய் கணக்கீட்டுக் கருவி"
                                else -> "Harvest Revenue Estimator"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = acreageInput,
                            onValueChange = { acreageInput = it },
                            placeholder = { Text("e.g. 5") },
                            label = { Text("Land (Acres)") },
                            modifier = Modifier.weight(1f).testTag("mandi_acreage_input"),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                            )
                        )
                        OutlinedTextField(
                            value = yieldPerAcreInput,
                            onValueChange = { yieldPerAcreInput = it },
                            placeholder = { Text("e.g. 8") },
                            label = { Text("Yield / Acre (Qtl)") },
                            modifier = Modifier.weight(1f).testTag("mandi_yield_input"),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                            )
                        )
                    }

                    val rateUsed = calculatorSelectedRate ?: (filteredRates.firstOrNull()?.avgPrice ?: 5000.0)
                    val cropUsedName = selectedCropForAdvice?.cropName ?: (filteredRates.firstOrNull()?.cropName ?: "Soybean")

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Calculating based on $cropUsedName @ ₹${String.format("%,.0f", rateUsed)}/Qtl",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                    )

                    val acres = acreageInput.toDoubleOrNull() ?: 0.0
                    val yieldPerAcre = yieldPerAcreInput.toDoubleOrNull() ?: 0.0
                    val totalYield = acres * yieldPerAcre
                    val grossRevenue = totalYield * rateUsed

                    if (totalYield > 0) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Estimated Crop Volume:", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("${String.format("%.2f", totalYield)} Quintal", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Est. Gross Revenue:", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Text(
                                        text = "₹${String.format("%,.0f", grossRevenue)}",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- GEMINI MARKET SENTIMENT INTELLIGENCE ---
        item {
            val cropSelected = selectedCropForAdvice ?: filteredRates.firstOrNull()
            if (cropSelected != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "Gemini",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Gemini Market Advice",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (mandiAdviceResult != null) {
                                IconButton(onClick = { viewModel.clearMandiAdvice() }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Clear", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Get crop market forecasting, holding recommendations, and selling timeline suggestions.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                viewModel.generateMandiAdvisory(
                                    mandiName = selectedMandi,
                                    cropName = cropSelected.cropName,
                                    currentPrice = cropSelected.avgPrice
                                )
                            },
                            enabled = !isGeneratingMandiAdvice,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mandi_get_ai_advice_btn"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (isGeneratingMandiAdvice) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Analyzing Market Sentiments...")
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Analyze Market Price for ${cropSelected.cropName.split(" ").first()}")
                                }
                            }
                        }

                        if (mandiAdviceResult != null) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = mandiAdviceResult ?: "",
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// --- SARKARI YOJANA & POLICY INTELLIGENCE ---
// ==========================================

data class GovernmentScheme(
    val id: String,
    val name: String,
    val dept: String,
    val benefit: String,
    val eligibilityText: String,
    val category: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SarkariYojanaView(viewModel: KrishiViewModel) {
    val schemes = remember {
        listOf(
            GovernmentScheme(
                "pmkisan",
                "PM-KISAN (PM Kisan Samman Nidhi)",
                "Ministry of Agriculture & Farmers Welfare",
                "₹6,000 per year directly to bank account in 3 equal installments of ₹2,000.",
                "Small & marginal farmers owning cultivable agricultural land holding up to 2 Hectares.",
                "Grains"
            ),
            GovernmentScheme(
                "pmfby",
                "Pradhan Mantri Fasal Bima Yojana (PMFBY)",
                "Ministry of Agriculture & Farmers Welfare",
                "Crop insurance shield with low crop premium: Kharif 2%, Rabi 1.5%, Commercial/Horticulture 5%.",
                "All farmers including sharecroppers & tenant farmers growing notified crops in notified areas.",
                "Oilseeds"
            ),
            GovernmentScheme(
                "kcc",
                "Kisan Credit Card (KCC) Subvention",
                "National Bank for Agriculture and Rural Development",
                "Flexible credit limit up to ₹3 Lakhs with effective interest rate down to 4% upon timely payments.",
                "All agricultural farmers, joint borrowers, tenant farmers, self-help groups.",
                "Commercial"
            ),
            GovernmentScheme(
                "pmksy",
                "PM Krishi Sinchayee Yojana (PMKSY Drip Subsidy)",
                "Ministry of Agriculture & Farmers Welfare",
                "Up to 80% - 90% government subsidy on establishing micro-irrigation systems (drip/sprinkler).",
                "Cultivators owning agricultural land with access to water sources. High support for small/marginal.",
                "Horticulture"
            ),
            GovernmentScheme(
                "pmkmy",
                "PM Kisan Maandhan Yojana (PM-KMY)",
                "Ministry of Agriculture / LIC of India",
                "Assured minimum pension of ₹3,000 per month after reaching the age of 60 years.",
                "Small & marginal farmers between 18 to 40 years of age with cultivable land up to 2 Hectares.",
                "Grains"
            )
        )
    }

    var searchQuery by remember { mutableStateOf("") }
    var expandedSchemeId by remember { mutableStateOf<String?>(null) }

    // Eligibility Checker Fields
    var selectedLandSize by remember { mutableStateOf("Small (1-2 Hectares)") }
    val landSizeOptions = listOf("Marginal (<1 Hectare)", "Small (1-2 Hectares)", "Medium (2-5 Hectares)", "Large (>5 Hectares)")
    
    var selectedState by remember { mutableStateOf("Maharashtra") }
    val stateOptions = listOf("Maharashtra", "Madhya Pradesh", "Andhra Pradesh", "Uttar Pradesh", "Tamil Nadu", "Karnataka", "Punjab")

    var selectedCropCategory by remember { mutableStateOf("Oilseeds (सोयाबीन/कपास)") }
    val cropOptions = listOf("Oilseeds (सोयाबीन/कपास)", "Grains (गेहूं/धान)", "Horticulture (फल/सब्जी)", "Commercial (गन्ना)")

    var annualIncomeRange by remember { mutableStateOf("Under ₹1.5 Lakhs") }
    val incomeOptions = listOf("Under ₹1.5 Lakhs", "₹1.5L - ₹3 Lakhs", "₹3L - ₹5 Lakhs", "Over ₹5 Lakhs")

    val isCheckingScheme by viewModel.isCheckingScheme.collectAsState()
    val schemeEligibilityResult by viewModel.schemeEligibilityResult.collectAsState()

    val activeProfile by viewModel.activeProfile.collectAsState()
    val currentLang = activeProfile?.language ?: "en"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- MULTI-STEP ELIGIBILITY ADVISOR CARD ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Eligibility Advisor",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (currentLang) {
                                "hi" -> "योजना पात्रता कैलकुलेटर (एआई)"
                                "mr" -> "योजना पात्रता तपासणी (AI)"
                                "te" -> "పథక అర్హత క్యాలిక్యులేటర్"
                                "ta" -> "அரசுத் திட்ட தகுதி சரிபார்ப்பு"
                                else -> "AI Scheme Eligibility Advisor"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    // 1. State Selection Dropdown
                    var stateExpanded by remember { mutableStateOf(false) }
                    Text("Select Farm State", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { stateExpanded = true }.testTag("state_selector_trigger"),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(selectedState, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                        DropdownMenu(expanded = stateExpanded, onDismissRequest = { stateExpanded = false }, modifier = Modifier.fillMaxWidth(0.85f)) {
                            stateOptions.forEach { st ->
                                DropdownMenuItem(
                                    text = { Text(st, fontSize = 13.sp) },
                                    onClick = { selectedState = st; stateExpanded = false }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 2. Land Size Selector
                    var landExpanded by remember { mutableStateOf(false) }
                    Text("Landholding Category", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { landExpanded = true }.testTag("land_selector_trigger"),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(selectedLandSize, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                        DropdownMenu(expanded = landExpanded, onDismissRequest = { landExpanded = false }, modifier = Modifier.fillMaxWidth(0.85f)) {
                            landSizeOptions.forEach { ls ->
                                DropdownMenuItem(
                                    text = { Text(ls, fontSize = 13.sp) },
                                    onClick = { selectedLandSize = ls; landExpanded = false }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 3. Crop Selection Selector
                    var cropCategoryExpanded by remember { mutableStateOf(false) }
                    Text("Primary Crop Class", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { cropCategoryExpanded = true }.testTag("crop_cat_selector_trigger"),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(selectedCropCategory, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                        DropdownMenu(expanded = cropCategoryExpanded, onDismissRequest = { cropCategoryExpanded = false }, modifier = Modifier.fillMaxWidth(0.85f)) {
                            cropOptions.forEach { cr ->
                                DropdownMenuItem(
                                    text = { Text(cr, fontSize = 13.sp) },
                                    onClick = { selectedCropCategory = cr; cropCategoryExpanded = false }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 4. Annual Income Range Selector
                    var incomeExpanded by remember { mutableStateOf(false) }
                    Text("Annual Household Income", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { incomeExpanded = true }.testTag("income_selector_trigger"),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(annualIncomeRange, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                        DropdownMenu(expanded = incomeExpanded, onDismissRequest = { incomeExpanded = false }, modifier = Modifier.fillMaxWidth(0.85f)) {
                            incomeOptions.forEach { inc ->
                                DropdownMenuItem(
                                    text = { Text(inc, fontSize = 13.sp) },
                                    onClick = { annualIncomeRange = inc; incomeExpanded = false }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            viewModel.checkGovernmentSchemeEligibility(
                                landHolding = selectedLandSize,
                                state = selectedState,
                                cropCategory = selectedCropCategory,
                                income = annualIncomeRange
                            )
                        },
                        enabled = !isCheckingScheme,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("scheme_check_eligibility_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isCheckingScheme) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Calculating Policy Eligibility...")
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Check Eligible Schemes with Gemini")
                            }
                        }
                    }

                    if (schemeEligibilityResult != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        val focus = LocalFocusManager.current
                        val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
                        
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Policy Eligibility Report", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                                    Row {
                                        IconButton(
                                            onClick = {
                                                clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(schemeEligibilityResult ?: ""))
                                            },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        IconButton(
                                            onClick = { viewModel.clearSchemeEligibility() },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Clear", modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = schemeEligibilityResult ?: "",
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- SCHEMES KNOWLEDGE DIRECTORY LIST ---
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { 
                    Text(
                        text = when (currentLang) {
                            "hi" -> "सरकारी योजना खोजें (उदा. PM-KISAN)..."
                            "mr" -> "शासकीय योजना शोधा (उदा. किसान)..."
                            "te" -> "పథకాల డైరెక్టరీని శోధించండి..."
                            "ta" -> "அரசு நலத்திட்டங்களைத் தேடவும்..."
                            else -> "Search schemes (e.g. PM-KISAN)..."
                        }
                    ) 
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("scheme_search_input"),
                shape = RoundedCornerShape(24.dp),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )
        }

        val filteredSchemes = schemes.filter { 
            it.name.contains(searchQuery, ignoreCase = true) || 
            it.benefit.contains(searchQuery, ignoreCase = true) 
        }

        items(filteredSchemes) { scheme ->
            val isExpanded = expandedSchemeId == scheme.id

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandedSchemeId = if (isExpanded) null else scheme.id }
                    .testTag("scheme_card_${scheme.id}"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = scheme.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = scheme.dept,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                            contentDescription = "Expand details",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Benefit: ${scheme.benefit}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    if (isExpanded) {
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Text(
                            text = "Primary Eligibility Criteria:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = scheme.eligibilityText,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "How to apply:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Prepare standard documents: Aadhaar card, Land holding record (7/12, Khatauni), active bank account passbook. Visit your nearest Common Service Center (CSC), Aaple Sarkar Seva Kendra, or apply directly on the official scheme portal online.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WeatherForecastWidget(viewModel: KrishiViewModel) {
    val weatherData by viewModel.currentWeather.collectAsState()
    val activeProfile by viewModel.activeProfile.collectAsState()
    val currentLang = activeProfile?.language ?: "en"

    val titleText = when (currentLang) {
        "hi" -> "मौसम पूर्वानुमान एवं चेतावनी"
        "mr" -> "हवामान अंदाज आणि इशारे"
        "te" -> "వాతావరణ సూచన & హెచ్చరికలు"
        "ta" -> "வானிலை முன்னறிவிப்பு & எச்சரிக்கைகள்"
        else -> "Live Weather & Alerts"
    }

    val forecastTitle = when (currentLang) {
        "hi" -> "5-दिवसीय पूर्वानुमान"
        "mr" -> "५-दिवसीय अंदाज"
        "te" -> "5 రోజుల వాతావరణం"
        "ta" -> "5 நாள் முன்னறிவிப்பு"
        else -> "5-Day Forecast"
    }

    val alertTitle = when (currentLang) {
        "hi" -> "सक्रिय चेतावनी"
        "mr" -> "सक्रिय इशारे"
        "te" -> "ప్రస్తుత హెచ్చరికలు"
        "ta" -> "செயலில் உள்ள எச்சரிக்கைகள்"
        else -> "Active Weather Alerts"
    }

    val noAlertsText = when (currentLang) {
        "hi" -> "कोई सक्रिय चेतावनी नहीं • कृषि कार्यों के लिए अनुकूल"
        "mr" -> "कोणताही इशारा नाही • शेतीच्या कामांसाठी अनुकूल"
        "te" -> "ఎలాంటి హెచ్చరికలు లేవు • వ్యవసాయ పనులకు అనుకూలం"
        "ta" -> "எச்சரிக்கைகள் ஏதுமில்லை • விவசாய பணிகளுக்கு சாதகமானது"
        else -> "No active warnings • Safe for field activities"
    }

    val viewMoreText = when (currentLang) {
        "hi" -> "विस्तृत रिपोर्ट देखें"
        "mr" -> "सविस्तर अहवाल पहा"
        "te" -> "పూర్తి विवरण చూడండి"
        "ta" -> "முழு விவரங்களை காண்க"
        else -> "View Detailed Weather"
    }

    val locationText = "${activeProfile?.village ?: "Umred"}, ${activeProfile?.district ?: "Nagpur"}"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .testTag("dashboard_weather_widget"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Row with Location and Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Cloud,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = titleText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = locationText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                weatherData?.let { data ->
                    Text(
                        text = "${data.temp.toInt()}°C",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Real-time Weather Alerts Block
            val alerts = weatherData?.activeAlerts ?: emptyList()
            if (alerts.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Alert",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = alertTitle,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                    alerts.forEach { alert ->
                        Text(
                            text = "• [${alert.severity}] ${alert.title}: ${alert.message}",
                            fontSize = 10.5.sp,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            lineHeight = 14.sp
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = Color(0xFFE8F5E9),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Safe",
                        tint = Color(0xFF2E7D32),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = noAlertsText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF1B5E20)
                    )
                }
            }

            // 5-Day Outlook Header
            Text(
                text = forecastTitle,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )

            // 5-Day Outlook Grid
            val forecasts = weatherData?.dailyForecast?.take(5) ?: emptyList()
            if (forecasts.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    forecasts.forEach { daily ->
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 2.dp)
                                .testTag("widget_daily_forecast_${daily.day.lowercase()}"),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                            ),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = daily.day,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Icon(
                                    imageVector = when (daily.condition.lowercase()) {
                                        "rainy", "monsoon storm", "thunderstorm", "rain" -> Icons.Default.Thunderstorm
                                        "cloudy", "cloud" -> Icons.Default.Cloud
                                        else -> Icons.Default.WbSunny
                                    },
                                    contentDescription = daily.condition,
                                    tint = if (daily.condition.lowercase().contains("rain") || daily.condition.lowercase().contains("cloud")) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        Color(0xFFFF9100)
                                    },
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "${daily.tempMax.toInt()}°",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${daily.tempMin.toInt()}°",
                                    fontSize = 9.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else {
                // If weather data is loading, show placeholder loading row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                }
            }

            // CTA Button to View Detailed report
            Button(
                onClick = { viewModel.requestTabSwitch(1) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .testTag("widget_view_detailed_weather_btn"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                contentPadding = PaddingValues(0.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = viewMoreText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}