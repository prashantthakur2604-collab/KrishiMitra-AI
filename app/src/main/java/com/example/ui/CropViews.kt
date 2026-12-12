package com.example.ui

import com.example.R
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserCropEntity
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CropView(viewModel: KrishiViewModel) {
    val crops by viewModel.cropsList.collectAsState()
    val activeProfile by viewModel.activeProfile.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    
    // Sub-navigation tabs for the Crop Advisory Dashboard
    var selectedSubTab by remember { mutableStateOf(0) }
    val subTabs = listOf("My Crops", "Seasonal Advisories", "Soil & Suitability", "Rotation & Pests", "Disease Detector", "AI Advisor")

    // Determine default locations for advice UI
    val regionText = activeProfile?.let { "${it.village}, ${it.district}, ${it.state}" } ?: "Umred, Nagpur, Maharashtra"
    val isMaharashtra = activeProfile?.state?.lowercase()?.contains("maharashtra") ?: true

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // --- Dashboard Navigation Tabs ---
        val primaryColor = MaterialTheme.colorScheme.primary
        val onSurfaceColor = MaterialTheme.colorScheme.onSurface
        
        ScrollableTabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = primaryColor,
            edgePadding = 16.dp,
            modifier = Modifier.fillMaxWidth().testTag("crop_dashboard_tabrow")
        ) {
            subTabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedSubTab == index,
                    onClick = { selectedSubTab = index },
                    text = { 
                        Text(
                            text = title, 
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ) 
                    },
                    modifier = Modifier.testTag("crop_sub_tab_$index")
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (selectedSubTab) {
                0 -> MyCropsTabContent(
                    crops = crops,
                    onAddClick = { showAddDialog = true },
                    onDeleteCrop = { viewModel.deleteUserCrop(it) },
                    regionText = regionText
                )
                1 -> SeasonalAdvisoriesTabContent(
                    crops = crops,
                    regionText = regionText,
                    isMaharashtra = isMaharashtra
                )
                2 -> SoilSuitabilityTabContent(
                    regionText = regionText,
                    isMaharashtra = isMaharashtra
                )
                3 -> RotationAndPestsTabContent(viewModel)
                4 -> DiseaseDetectorTab(viewModel)
                5 -> CropAdvisoryTab(viewModel)
            }

            // Floating action button for adding crops (only show in "My Crops" tab)
            if (selectedSubTab == 0) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .navigationBarsPadding()
                        .padding(bottom = 24.dp, end = 16.dp)
                        .testTag("fab_add_crop"),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Crop")
                }
            }
        }

        if (showAddDialog) {
            AddCropDialog(
                onDismiss = { showAddDialog = false },
                onAdd = { name, sowing, stage, season, acres ->
                    viewModel.addUserCrop(name, sowing, stage, season, acres)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun MyCropsTabContent(
    crops: List<UserCropEntity>,
    onAddClick: () -> Unit,
    onDeleteCrop: (UserCropEntity) -> Unit,
    regionText: String
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_farm_landscape_1782302489753),
                        contentDescription = "My Farm Landscape",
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
                                        Color.Black.copy(alpha = 0.8f)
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
                        Text(
                            text = "My Active Land Holdings",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Farm profiles & sowing timelines in $regionText",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        if (crops.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Park,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No active crops registered",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Register crops to track seasonal moisture, growth milestones, and fetch specialized agro-climatic advisories.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onAddClick,
                            modifier = Modifier.testTag("add_crop_empty_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Crop Now")
                        }
                    }
                }
            }
        } else {
            items(crops) { crop ->
                CropListItem(crop = crop, onDelete = { onDeleteCrop(crop) })
            }
        }

        // --- Regional Agronomic Alert Indicator ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Tips",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Acreage Summary Insight",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    val totalAcreage = crops.sumOf { it.acreage }
                    val cropSummaryText = if (crops.isNotEmpty()) {
                        "You currently manage $totalAcreage acres of cultivated land containing ${crops.size} registered crop profiles. Use the tabs above to access real-time seasonal advisories and regional crop suitability matrix guides."
                    } else {
                        "Register crop species and sow dates to calculate soil health recommendations, seed germination timelines, and region-customized organic fertilization schedules."
                    }
                    
                    Text(
                        text = cropSummaryText,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun SeasonalAdvisoriesTabContent(
    crops: List<UserCropEntity>,
    regionText: String,
    isMaharashtra: Boolean
) {
    var activeStageIndex by remember { mutableStateOf(0) } // Sowing, Vegetative, Flowering, Harvesting
    val stages = listOf("Sowing / Land Prep", "Vegetative Growth", "Flowering / Pod", "Harvesting")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Dynamic Season Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(Color(0xFF4CAF50), RoundedCornerShape(5.dp))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "MONSOON / KHARIF SEASON",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF2E7D32)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "June - October Cycle",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Active Now",
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Current regional conditions indicate stable monsoon entry in $regionText. Sowing and seedling protection should be prioritized to maximize subsequent crop yield.",
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Seasonal Progress indicator
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Sowing (June)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("Growth (Aug)", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Flowering (Sep)", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Harvest (Nov)", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { 0.25f },
                            modifier = Modifier.fillMaxWidth().height(6.dp),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                        )
                    }
                }
            }
        }

        // Sub-tabs for growth stages
        item {
            Column {
                Text(
                    text = "Interactive Advisory Selector",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    stages.forEachIndexed { index, name ->
                        FilterChip(
                            selected = activeStageIndex == index,
                            onClick = { activeStageIndex = index },
                            label = { Text(name, fontSize = 11.sp) },
                            leadingIcon = if (activeStageIndex == index) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(12.dp)) }
                            } else null
                        )
                    }
                }
            }
        }

        // Customized Tips matching selected stage
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val stageTitle = stages[activeStageIndex]
                    Text(
                        text = "$stageTitle - Critical Tips",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    val tips = getTipsForStage(activeStageIndex, isMaharashtra)
                    tips.forEachIndexed { i, tip ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(16.dp)
                                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = (i + 1).toString(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = tip.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = tip.desc,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (i < tips.size - 1) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f),
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Region Specific Soil chemistry Tips
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.15f))
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Science,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Regional Soil Chemistry Notes",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = if (isMaharashtra) {
                                "The Nagpur district and wider Vidarbha region contain deep regur (black cotton) soils with alkaline pH (7.5-8.3). Limit calcium carbonate usage. Apply organic compost alongside zinc sulphate to avoid micro-nutrient immobilization."
                            } else {
                                "Indo-Gangetic alluvial fields feature highly breathable neutral-to-acidic loam. Ensure high phosphorus top-dressings (Single Super Phosphate) to boost structural grain density during vegetative cycles."
                            },
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SoilSuitabilityTabContent(
    regionText: String,
    isMaharashtra: Boolean
) {
    var activeSubMode by remember { mutableStateOf(0) } // 0 = Regional Suitability, 1 = Soil Test Advisor, 2 = Fertilizer Calculator

    // Mode 0 parameters
    var selectedSoilState by remember { mutableStateOf(0) } // Black, Alluvial, Red Sandy, Clayey
    val soils = listOf("Black Cotton / Regur", "Alluvial / Loam", "Red Sandy Soil", "Clayey Loam")

    var selectedIrrigationState by remember { mutableStateOf(0) } // Monsoon, Tubewell, Canal, Drip
    val irrigations = listOf("Rainfed / Monsoon", "Tubewell / Well", "Canal Supply", "Drip System")

    // Mode 1 parameters
    val crops = listOf("Soybean", "Cotton", "Wheat", "Rice", "Sugarcane", "Mustard", "Chickpea")
    var targetCrop by remember { mutableStateOf("Soybean") }
    var phVal by remember { mutableStateOf(6.8f) }
    var nVal by remember { mutableStateOf(260f) }
    var pVal by remember { mutableStateOf(14f) }
    var kVal by remember { mutableStateOf(135f) }
    var showCropDropdown by remember { mutableStateOf(false) }

    var advisoryLoading by remember { mutableStateOf(false) }
    var advisoryResult by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()

    // Mode 2 (Fertilizer Calculator) parameters
    val calcCrops = listOf("Soybean", "Cotton", "Wheat", "Rice", "Sugarcane", "Mustard", "Chickpea", "Maize", "Potato", "Tomato")
    var selectedCalcCrop by remember { mutableStateOf("Soybean") }
    var showCalcCropDropdown by remember { mutableStateOf(false) }
    var areaInput by remember { mutableStateOf("1.0") }
    var areaUnit by remember { mutableStateOf("Acres") } // "Acres" or "Hectares"
    var selectedSourceCombo by remember { mutableStateOf(0) } // 0 = Urea + DAP + MOP, 1 = Urea + SSP + MOP

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Toggle Buttons at the Top
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        Pair(0, "Compatibility"),
                        Pair(1, "Soil Advisor"),
                        Pair(2, "NPK Calc")
                    ).forEach { (mode, label) ->
                        val isSelected = activeSubMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { activeSubMode = mode }
                                .padding(vertical = 10.dp)
                                .testTag("soil_sub_mode_$mode"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        if (activeSubMode == 0) {
            // Content for Mode 0 (Compatibility Checker)
            item {
                Column {
                    Text(
                        text = "Regional Crop Suitability Calculator",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Interactive expert model configured for $regionText",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Soil Selection Grid
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "1. Select Farm Soil Texture",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            soils.chunked(2).forEachIndexed { rowIndex, pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    pair.forEach { soilName ->
                                        val ind = soils.indexOf(soilName)
                                        val isSelected = selectedSoilState == ind
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .background(
                                                    if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .clickable { selectedSoilState = ind }
                                                .padding(vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = soilName,
                                                fontSize = 11.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Irrigation selector
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "2. Select Irrigation Logistics",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            irrigations.chunked(2).forEachIndexed { rowIndex, pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    pair.forEach { irrName ->
                                        val ind = irrigations.indexOf(irrName)
                                        val isSelected = selectedIrrigationState == ind
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .background(
                                                    if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .clickable { selectedIrrigationState = ind }
                                                .padding(vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = irrName,
                                                fontSize = 11.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Yield & Match Index results
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Calculated Regional Crop Compatibility",
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Match index based on seasonal parameters, soil retention rates, and historic regional data.",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        val computedScores = getCompatibilityScores(selectedSoilState, selectedIrrigationState)
                        computedScores.forEachIndexed { index, scoreData ->
                            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = scoreData.icon,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = scoreData.cropName,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Text(
                                        text = "${scoreData.percentage}% Match",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (scoreData.percentage >= 85) Color(0xFF2E7D32) else if (scoreData.percentage >= 60) Color(0xFFFF9800) else Color(0xFFD32F2F)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { scoreData.percentage / 100f },
                                    modifier = Modifier.fillMaxWidth().height(4.dp),
                                    color = if (scoreData.percentage >= 85) Color(0xFF4CAF50) else if (scoreData.percentage >= 60) Color(0xFFFFB300) else Color(0xFFEF5350),
                                    trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = scoreData.advisory,
                                    fontSize = 10.sp,
                                    lineHeight = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (index < computedScores.size - 1) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f),
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        } else if (activeSubMode == 1) {
            // Soil Test Advisor Mode
            item {
                Column {
                    Text(
                        text = "Soil Health & Fertilizer Advisor",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Enter soil attributes to calculate ideal nutrient dosages & schedules.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Quick Presets Box (Pure visual convenience)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Interactive Soil Presets:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                Triple("Nitrogen Deficient", 6.2f, Pair(120f, Pair(18f, 135f))),
                                Triple("Highly Alkaline", 8.4f, Pair(350f, Pair(12f, 140f))),
                                Triple("Highly Acidic", 5.1f, Pair(220f, Pair(8f, 110f))),
                                Triple("Optimal Soil", 6.8f, Pair(390f, Pair(28f, 210f)))
                            ).forEach { (presetName, presetPH, presetNPK) ->
                                AssistChip(
                                    onClick = {
                                        phVal = presetPH
                                        nVal = presetNPK.first
                                        pVal = presetNPK.second.first
                                        kVal = presetNPK.second.second
                                    },
                                    label = { Text(presetName, fontSize = 10.sp) },
                                    modifier = Modifier.testTag("preset_$presetName")
                                )
                            }
                        }
                    }
                }
            }

            // Parameter Form Box
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(
                            text = "Adjust Soil Attributes",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        // Target Crop Dropdown trigger
                        Column {
                            Text(
                                text = "Target Sowing Crop:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showCropDropdown = true },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = targetCrop, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Icon(
                                            imageVector = Icons.Default.ArrowDropDown,
                                            contentDescription = "Select Crop"
                                        )
                                    }
                                }

                                DropdownMenu(
                                    expanded = showCropDropdown,
                                    onDismissRequest = { showCropDropdown = false },
                                    modifier = Modifier.fillMaxWidth(0.8f)
                                ) {
                                    crops.forEach { cropItem ->
                                        DropdownMenuItem(
                                            text = { Text(cropItem, fontSize = 13.sp) },
                                            onClick = {
                                                targetCrop = cropItem
                                                showCropDropdown = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // pH Slider
                        Column {
                            val pHLabel = when {
                                phVal < 6.0f -> "Acidic (needs lime)"
                                phVal > 7.5f -> "Alkaline (needs gypsum)"
                                else -> "Optimal (ideal)"
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Soil pH (Acid-Alkaline index):",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${String.format("%.1f", phVal)} - $pHLabel",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (phVal in 6.0f..7.5f) Color(0xFF2E7D32) else Color(0xFFD32F2F)
                                )
                            }
                            Slider(
                                value = phVal,
                                onValueChange = { phVal = it },
                                valueRange = 4.0f..10.0f,
                                modifier = Modifier.testTag("slider_ph")
                            )
                        }

                        // Nitrogen Slider
                        Column {
                            val nLabel = when {
                                nVal < 280f -> "Deficient (Low)"
                                nVal > 560f -> "Abundant (High)"
                                else -> "Moderate (Medium)"
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Available Nitrogen (N):",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${nVal.toInt()} kg/ha ($nLabel)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (nVal < 280f) Color(0xFFD32F2F) else if (nVal > 560f) Color(0xFF2E7D32) else Color(0xFFFF9800)
                                )
                            }
                            Slider(
                                value = nVal,
                                onValueChange = { nVal = it },
                                valueRange = 50f..600f,
                                modifier = Modifier.testTag("slider_n")
                            )
                        }

                        // Phosphorus Slider
                        Column {
                            val pLabel = when {
                                pVal < 10f -> "Deficient (Low)"
                                pVal > 25f -> "Abundant (High)"
                                else -> "Moderate (Medium)"
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Available Phosphorus (P):",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${pVal.toInt()} kg/ha ($pLabel)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (pVal < 10f) Color(0xFFD32F2F) else if (pVal > 25f) Color(0xFF2E7D32) else Color(0xFFFF9800)
                                )
                            }
                            Slider(
                                value = pVal,
                                onValueChange = { pVal = it },
                                valueRange = 2f..120f,
                                modifier = Modifier.testTag("slider_p")
                            )
                        }

                        // Potassium Slider
                        Column {
                            val kLabel = when {
                                kVal < 108f -> "Deficient (Low)"
                                kVal > 280f -> "Abundant (High)"
                                else -> "Moderate (Medium)"
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Available Potassium (K):",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${kVal.toInt()} kg/ha ($kLabel)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (kVal < 108f) Color(0xFFD32F2F) else if (kVal > 280f) Color(0xFF2E7D32) else Color(0xFFFF9800)
                                )
                            }
                            Slider(
                                value = kVal,
                                onValueChange = { kVal = it },
                                valueRange = 10f..450f,
                                modifier = Modifier.testTag("slider_k")
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Submit Button
                        Button(
                            onClick = {
                                advisoryLoading = true
                                coroutineScope.launch {
                                    advisoryResult = null
                                    try {
                                        val result = com.example.network.GeminiService.queryFertilizerAdvisory(
                                            cropName = targetCrop,
                                            pH = phVal.toDouble(),
                                            nValue = nVal.toDouble(),
                                            pValue = pVal.toDouble(),
                                            kValue = kVal.toDouble(),
                                            locationText = regionText
                                        )
                                        advisoryResult = result
                                    } catch (e: Exception) {
                                        advisoryResult = "Error building prescription: ${e.localizedMessage}"
                                    } finally {
                                        advisoryLoading = false
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("btn_get_soil_advisory"),
                            enabled = !advisoryLoading,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Science,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (advisoryLoading) "Analyzing with Gemini..." else "Calculate Personalized Advice",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }

            // Advisory Result display
            if (advisoryLoading) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(36.dp),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Formulating nutrient plans with Gemini...",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Calculating Urea splits, phosphate counts and biological soil inputs.",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }

            advisoryResult?.let { advice ->
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("soil_advisory_result_card"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Personalized Prescription",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(
                                    onClick = { advisoryResult = null },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear result",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Spacer(modifier = Modifier.height(12.dp))

                            // Display markdown advisory formatted answers
                            FormattedAiAnswer(advice, MaterialTheme.colorScheme.onSurface)

                            Spacer(modifier = Modifier.height(16.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Recommendations are calculated live. Soil dynamics should be validated with local KVK guidelines.",
                                        fontSize = 9.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Fertilizer Calculator Mode (activeSubMode == 2)
            item {
                Column {
                    Text(
                        text = "NPK Nutrient & Fertilizer Calculator",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Calculate exact NPK requirements and the commercial fertilizer bags needed for your farm area.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Interactive Form Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("fertilizer_calc_form_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // 1. Crop Selection
                        Column {
                            Text(
                                text = "Select Sowing Crop:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showCalcCropDropdown = true }
                                        .testTag("fertilizer_calc_crop_trigger"),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = selectedCalcCrop,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Icon(
                                            imageVector = Icons.Default.ArrowDropDown,
                                            contentDescription = "Select Crop"
                                        )
                                    }
                                }

                                DropdownMenu(
                                    expanded = showCalcCropDropdown,
                                    onDismissRequest = { showCalcCropDropdown = false },
                                    modifier = Modifier.fillMaxWidth(0.8f)
                                ) {
                                    calcCrops.forEach { cropItem ->
                                        DropdownMenuItem(
                                            text = { Text(cropItem, fontSize = 13.sp) },
                                            onClick = {
                                                selectedCalcCrop = cropItem
                                                showCalcCropDropdown = false
                                            },
                                            modifier = Modifier.testTag("fertilizer_calc_crop_option_$cropItem")
                                        )
                                    }
                                }
                            }
                        }

                        // 2. Farm Area Size & Unit Selector
                        Column {
                            Text(
                                text = "Enter Farm Area Size:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = areaInput,
                                    onValueChange = { newVal ->
                                        if (newVal.isEmpty() || newVal.toDoubleOrNull() != null || newVal == ".") {
                                            areaInput = newVal
                                        }
                                    },
                                    placeholder = { Text("1.0", fontSize = 13.sp) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("fertilizer_calc_area_input"),
                                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                )

                                // Unit Selector Toggle
                                Row(
                                    modifier = Modifier
                                        .background(
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .padding(2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    listOf("Acres", "Hectares").forEach { unit ->
                                        val isSelected = areaUnit == unit
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                    shape = RoundedCornerShape(6.dp)
                                                )
                                                .clickable { areaUnit = unit }
                                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                                .testTag("fertilizer_calc_unit_$unit"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = unit,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 3. Fertilizer Source Combos Tab
                        Column {
                            Text(
                                text = "Preferred Fertilizer Sources:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf("Urea + DAP + MOP", "Urea + SSP + MOP").forEachIndexed { index, combo ->
                                    val isSelected = selectedSourceCombo == index
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .background(
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                shape = RoundedCornerShape(6.dp)
                                            )
                                            .clickable { selectedSourceCombo = index }
                                            .padding(vertical = 8.dp)
                                            .testTag("fertilizer_calc_combo_$index"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = combo,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Calculation Results
            val areaVal = areaInput.toDoubleOrNull() ?: 1.0
            val (reqN, reqP, reqK) = when (selectedCalcCrop) {
                "Soybean" -> Triple(12.0, 32.0, 16.0)
                "Cotton" -> Triple(48.0, 24.0, 24.0)
                "Wheat" -> Triple(48.0, 24.0, 16.0)
                "Rice" -> Triple(40.0, 20.0, 20.0)
                "Sugarcane" -> Triple(100.0, 32.0, 32.0)
                "Chickpea" -> Triple(8.0, 16.0, 12.0)
                "Mustard" -> Triple(32.0, 16.0, 16.0)
                "Maize" -> Triple(48.0, 24.0, 16.0)
                "Potato" -> Triple(60.0, 40.0, 50.0)
                "Tomato" -> Triple(40.0, 30.0, 30.0)
                else -> Triple(20.0, 20.0, 20.0)
            }

            val areaFactor = if (areaUnit == "Hectares") 2.471 else 1.0
            val totalAcres = areaVal * areaFactor

            // NPK Totals in kg
            val totalN = reqN * totalAcres
            val totalP = reqP * totalAcres
            val totalK = reqK * totalAcres

            item {
                Text(
                    text = "Calculated Nutrient Requirements",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Metric Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Nitrogen
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("fertilizer_calc_metric_n"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "NITROGEN (N)",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${String.format("%.1f", totalN)} kg",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Rate: ${reqN.toInt()} kg/ac",
                                fontSize = 9.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Phosphorus
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("fertilizer_calc_metric_p"),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "PHOSPHORUS (P)",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE65100)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${String.format("%.1f", totalP)} kg",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Rate: ${reqP.toInt()} kg/ac",
                                fontSize = 9.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Potassium
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("fertilizer_calc_metric_k"),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F2F1))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "POTASSIUM (K)",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF00796B)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${String.format("%.1f", totalK)} kg",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Rate: ${reqK.toInt()} kg/ac",
                                fontSize = 9.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Fertilizer Equivalents & Bag counts
            val (ureaKg, sspOrDapKg, mopKg) = if (selectedSourceCombo == 0) {
                // Combo 1: Urea + DAP + MOP
                val dapKgVal = totalP / 0.46
                val nFromDap = dapKgVal * 0.18
                val remN = if (totalN > nFromDap) totalN - nFromDap else 0.0
                val ureaKgVal = remN / 0.46
                val mopKgVal = totalK / 0.60
                Triple(ureaKgVal, dapKgVal, mopKgVal)
            } else {
                // Combo 2: Urea + SSP + MOP
                val sspKgVal = totalP / 0.16
                val ureaKgVal = totalN / 0.46
                val mopKgVal = totalK / 0.60
                Triple(ureaKgVal, sspKgVal, mopKgVal)
            }

            // Bags Calculations (Urea = 45 kg, DAP = 50 kg, SSP = 50 kg, MOP = 50 kg)
            val ureaBags = ureaKg / 45.0
            val sspOrDapBags = sspOrDapKg / 50.0
            val mopBags = mopKg / 50.0

            val secondaryName = if (selectedSourceCombo == 0) "DAP" else "SSP"
            val secondaryColor = if (selectedSourceCombo == 0) Color(0xFFE65100) else Color(0xFF388E3C)

            item {
                Text(
                    text = "Commercial Fertilizer Recommendation",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("fertilizer_calc_bags_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Commercial Source breakdown
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Urea Card
                            Card(
                                modifier = Modifier.weight(1f),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                                border = androidx.compose.foundation.BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Agriculture,
                                        contentDescription = "Urea",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "UREA",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${String.format("%.1f", ureaKg)} kg",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "~${String.format("%.1f", ureaBags)} Bags\n(45kg/bag)",
                                        fontSize = 9.sp,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                            }

                            // DAP/SSP Card
                            Card(
                                modifier = Modifier.weight(1f),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                                border = androidx.compose.foundation.BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Science,
                                        contentDescription = secondaryName,
                                        tint = secondaryColor,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = secondaryName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${String.format("%.1f", sspOrDapKg)} kg",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp,
                                        color = secondaryColor
                                    )
                                    Text(
                                        text = "~${String.format("%.1f", sspOrDapBags)} Bags\n(50kg/bag)",
                                        fontSize = 9.sp,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                            }

                            // MOP Card
                            Card(
                                modifier = Modifier.weight(1f),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                                border = androidx.compose.foundation.BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Spa,
                                        contentDescription = "MOP",
                                        tint = Color(0xFF00796B),
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "MOP (Potash)",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${String.format("%.1f", mopKg)} kg",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp,
                                        color = Color(0xFF00796B)
                                    )
                                    Text(
                                        text = "~${String.format("%.1f", mopBags)} Bags\n(50kg/bag)",
                                        fontSize = 9.sp,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        // Smart application splits guidelines
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "Advice",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Nutrient Application & Split Schedule:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            val adviceSplit1 = "• Basal Dressing (At sowing): Apply full calculated dose of $secondaryName and MOP, plus 1/3 of the Urea."
                            val adviceSplit2 = "• Top Dressing 1 (30 days post-sowing): Apply 1/3 of Urea during active weeding/vegetative phase."
                            val adviceSplit3 = "• Top Dressing 2 (60 days post-sowing / pre-flowering): Apply the remaining 1/3 of Urea."

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(text = adviceSplit1, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurface, lineHeight = 14.sp)
                                Text(text = adviceSplit2, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurface, lineHeight = 14.sp)
                                Text(text = adviceSplit3, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurface, lineHeight = 14.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// Support Structs & Helpers for static advice calculation
data class StageTip(val title: String, val desc: String)

fun getTipsForStage(stage: Int, isMaharashtra: Boolean): List<StageTip> {
    return when (stage) {
        0 -> listOf(
            StageTip(
                "Optimal Seed Spacing", 
                "Soybean seeds require 30x10 cm row spacing in black soil. Cotton requires larger 90x60 cm grids."
            ),
            StageTip(
                "Deep Ploughing Prep", 
                "Incorporate organic green manure (Dhaincha or Sunnhemp) during tillage. Allows high moisture retention."
            ),
            StageTip(
                "Bio-Fungicide Treatment", 
                "Treat seeds with Trichoderma viride or Carboxin powder to minimize early-stage seedling damping off."
            )
        )
        1 -> listOf(
            StageTip(
                "Moisture Preservation Interculture", 
                "Perform hand-hoeing at Day 25 to clip competitive weed networks and improve subsoil aerations."
            ),
            StageTip(
                "Nitrogen Split Spraying", 
                "Apply split dose of Urea top-dressing after light rainfall showers. Avoid dry-soil chemical layouts."
            ),
            StageTip(
                "Micro-Nutrient Balancing", 
                "Foliar spray of Magnesium Sulphate (0.5%) prevents premature yellowing in heavy rain regions."
            )
        )
        2 -> listOf(
            StageTip(
                "Critical Moisture Locking", 
                "Flowering is highly critical. If irrigation facilities exist, give light waterings to avoid blossom pod drop."
            ),
            StageTip(
                "Pest Canopy Scouting", 
                "Check for pink bollworm in cotton (yellowish leaves). Deploy pheromone traps at 4 units per acre."
            ),
            StageTip(
                "Boron Spray (0.1%)", 
                "Apply Boron spray on flowers to enhance pollen tube development and maximize grain pod counting indices."
            )
        )
        else -> listOf(
            StageTip(
                "Optimal Maturity Check", 
                "Harvest Kharif crops when seed pods are fully golden and rattle when shaken. Avoid moist threshing."
            ),
            StageTip(
                "Dry Post-Harvest Sacking", 
                "Ensure sun-drying of yields until grain moisture falls below 11% to reduce storage rot and molds."
            ),
            StageTip(
                "Next Cycle Rabi Prep", 
                "Incorporate seedbeds immediately post-harvest to capture residual subsoil moisture for rabi chickpea sowing."
            )
        )
    }
}

data class SuitabilityScore(val cropName: String, val percentage: Int, val advisory: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

fun getCompatibilityScores(soilType: Int, irrigation: Int): List<SuitabilityScore> {
    // soilType: 0=Black, 1=Alluvial, 2=Red Sandy, 3=Clayey Loam
    // irrigation: 0=Rainfed, 1=Tubewell, 2=Canal, 3=Drip

    val list = mutableListOf<SuitabilityScore>()

    // Cotton calculations
    val cottonScore = when (soilType) {
        0 -> if (irrigation == 3) 98 else if (irrigation == 0) 80 else 90
        1 -> 75
        2 -> 45
        else -> 82
    }
    val cottonAdvisory = when {
        cottonScore >= 90 -> "Deep cotton roots leverage clay capillary retention perfectly. Best with spacing metrics."
        cottonScore >= 70 -> "Acceptable performance. Drainage configurations must be kept clean to stop water logs."
        else -> "Unrecommended soil density. Poor water retention might cause plant heat stresses."
    }
    list.add(SuitabilityScore("Cotton / Kapas", cottonScore, cottonAdvisory, Icons.Default.Eco))

    // Soybean calculations
    val soyScore = when (soilType) {
        0 -> if (irrigation == 0) 85 else 90
        1 -> 95
        2 -> 55
        else -> 88
    }
    val soyAdvisory = when {
        soyScore >= 85 -> "Highly optimal. Sowing dates should correspond with stable monsoon downpours."
        soyScore >= 60 -> "Viable. Keep organic manure volumes high to shield delicate seedling roots."
        else -> "Risky. Soil drainage is insufficient for delicate seed coatings."
    }
    list.add(SuitabilityScore("Soybean", soyScore, soyAdvisory, Icons.Default.Grass))

    // Paddy calculations
    val paddyScore = when (soilType) {
        1 -> if (irrigation == 2 || irrigation == 1) 98 else 60
        3 -> if (irrigation != 0) 90 else 55
        0 -> 72
        else -> 35
    }
    val paddyAdvisory = when {
        paddyScore >= 85 -> "Excellent alluvium conditions. Maintain 4-5 cm stagnant pond level during vegetative phases."
        paddyScore >= 55 -> "Requires supplemental irrigation. Sowing on pure rainfed models is highly vulnerable."
        else -> "Incompatible logic. Sandy layers suffer heavy leaching of nutrients."
    }
    list.add(SuitabilityScore("Paddy / Rice", paddyScore, paddyAdvisory, Icons.Default.Grain))

    // Sugarcane calculations
    val caneScore = if (irrigation == 3 || irrigation == 2) {
        when (soilType) {
            0 -> 94
            1 -> 92
            3 -> 88
            else -> 40
        }
    } else {
        when (soilType) {
            0 -> 65
            1 -> 60
            else -> 25
        }
    }
    val caneAdvisory = when {
        caneScore >= 85 -> "Excellent setup. Plan split Nitrogen schedules (total 150kg/hectare) for thick stalks."
        caneScore >= 55 -> "Yields might be impacted. Requires consistent moisture; avoid prolonged dry cracks."
        else -> "Incompatible. High water runoffs or shallow soil profile leads to severe root lodging."
    }
    list.add(SuitabilityScore("Sugarcane", caneScore, caneAdvisory, Icons.Default.Park))

    return list.sortedByDescending { it.percentage }
}

@Composable
fun CropAdvisoryTab(viewModel: KrishiViewModel) {
    val advisoryResult by viewModel.advisoryResult.collectAsState()
    val isGenerating by viewModel.isGeneratingAdvisory.collectAsState()
    val activeProfile by viewModel.activeProfile.collectAsState()

    var cropInput by remember { mutableStateOf("") }
    var soilTypeInput by remember { mutableStateOf("") }
    var phValue by remember { mutableFloatStateOf(6.5f) }
    var selectedWaterSource by remember { mutableStateOf("Rainfed (Barish)") }
    var selectedSeason by remember { mutableStateOf("Kharif (Monsoon)") }

    val cropsOptions = listOf("Soybean", "Cotton", "Sugarcane", "Wheat", "Mustard", "Rice")
    val soilOptions = listOf("Heavy Black", "Sandy Loam", "Clay Loam", "Silt Alluvial")
    val waterOptions = listOf("Rainfed (Barish)", "Drip System", "Borewell Flood", "Sprinkler")
    val seasonOptions = listOf("Kharif (Monsoon)", "Rabi (Winter)", "Zaid (Summer)")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (advisoryResult == null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("advisory_input_form"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Science,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "AI Soil & Crop Diagnostic Tool",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Text(
                            text = "Provide your farm's parameters to obtain a precision agro-chemistry and sowing advisory plan:",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Crop input
                        Column {
                            Text(
                                text = "Target Crop Name",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = cropInput,
                                onValueChange = { cropInput = it },
                                placeholder = { Text("E.g. Soybean, Cotton, Wheat") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("advisory_crop_input"),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                cropsOptions.forEach { opt ->
                                    SuggestionChip(
                                        onClick = { cropInput = opt },
                                        label = { Text(opt) }
                                    )
                                }
                            }
                        }

                        // Soil type input
                        Column {
                            Text(
                                text = "Soil Type (मृदा का प्रकार)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = soilTypeInput,
                                onValueChange = { soilTypeInput = it },
                                placeholder = { Text("E.g. Heavy Black Clay, Sandy Loam") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("advisory_soil_input"),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                soilOptions.forEach { opt ->
                                    SuggestionChip(
                                        onClick = { soilTypeInput = opt },
                                        label = { Text(opt) }
                                    )
                                }
                            }
                        }

                        // pH Slider
                        Column {
                            val pHLabel = when {
                                phValue < 5.5f -> "Highly Acidic (अम्लीय)"
                                phValue in 5.5f..7.5f -> "Ideal Neutral (संतुलित)"
                                else -> "Alkaline / Saline (क्षारीय)"
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Soil pH Level",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = String.format(Locale.US, "%.1f pH - %s", phValue, pHLabel),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (phValue in 5.5f..7.5f) MaterialTheme.colorScheme.primary else Color(0xFFE65100)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Slider(
                                value = phValue,
                                onValueChange = { phValue = it },
                                valueRange = 4.0f..9.0f,
                                steps = 49,
                                colors = SliderDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.primary,
                                    activeTrackColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag("advisory_ph_slider")
                            )
                        }

                        // Water system selection
                        Column {
                            Text(
                                text = "Irrigation Logistics",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                waterOptions.forEach { opt ->
                                    val isSelected = opt == selectedWaterSource
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .clickable { selectedWaterSource = opt }
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = opt,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // Season selection
                        Column {
                            Text(
                                text = "Target Farming Cycle",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                seasonOptions.forEach { opt ->
                                    val isSelected = opt == selectedSeason
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .clickable { selectedSeason = opt }
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = opt,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Submit Button
                        Button(
                            onClick = {
                                viewModel.generateCropAdvisory(
                                    cropName = cropInput.ifEmpty { "Soybean" },
                                    soilType = soilTypeInput.ifEmpty { "Heavy Black" },
                                    ph = phValue.toDouble(),
                                    irrigation = selectedWaterSource,
                                    season = selectedSeason
                                )
                            },
                            enabled = !isGenerating,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("generate_advisory_btn")
                        ) {
                            if (isGenerating) {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Analyzing Land Factors...")
                            } else {
                                Icon(imageVector = Icons.Default.Science, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Analyze & Generate Advisory")
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Land Diagnosis Report",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    TextButton(
                        onClick = { viewModel.clearAdvisoryResult() },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New Diagnosis", fontSize = 12.sp)
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("advisory_result_card"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = cropInput.ifEmpty { "Soybean" }.uppercase(Locale.ROOT),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Target Zone: ${activeProfile?.village ?: "Umred"}, ${activeProfile?.district ?: "Nagpur"}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Badge(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Verified Model")
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                        Spacer(modifier = Modifier.height(16.dp))

                        // Parse the generated result
                        FormattedAdvisoryAnswer(content = advisoryResult!!)
                    }
                }
            }
        }
    }
}

@Composable
fun FormattedAdvisoryAnswer(content: String) {
    val lines = content.split("\n")
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        var currentSection = ""
        var bufferText = StringBuilder()

        for (line in lines) {
            val isHeader = line.contains("1. SOIL SUITABILITY") || line.contains("SOIL SUITABILITY & NUTRITION") ||
                           line.contains("2. SEASON SOWING") || line.contains("SEASON SOWING & SPACING") ||
                           line.contains("3. WATER & IRRIGATION") || line.contains("WATER & IRRIGATION PROTOCOLS") ||
                           line.contains("4. PEST & WEED") || line.contains("PEST & WEED PREVENTION") ||
                           line.contains("LOCAL ADVISORY")

            if (isHeader) {
                if (bufferText.isNotEmpty()) {
                    AdvisorySectionCard(currentSection, bufferText.toString().trim())
                    bufferText = StringBuilder()
                }
                currentSection = line
            } else {
                if (line.trim().isNotEmpty()) {
                    bufferText.append(line).append("\n")
                }
            }
        }

        // Flush remaining buffer
        if (bufferText.isNotEmpty() || currentSection.isNotEmpty()) {
            val title = if (currentSection.isNotEmpty()) currentSection else "General Agronomy Guidance"
            AdvisorySectionCard(title, bufferText.toString().trim())
        }
    }
}

@Composable
fun AdvisorySectionCard(header: String, text: String) {
    val cleanHeader = header.replace(Regex("^[1-5]\\.\\s*"), "").replace(Regex("^[\uD83C\uDF31🌱\\[\\]]+"), "").trim()
    val isSystemOverview = header.contains("LOCAL")
    
    val (icon, tint, containerBg) = when {
        isSystemOverview -> {
            Triple(Icons.Default.Info, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f))
        }
        header.contains("1") || header.contains("SOIL") || header.contains("मृदा") -> {
            Triple(Icons.Default.Eco, Color(0xFF2E7D32), Color(0xFFE8F5E9))
        }
        header.contains("2") || header.contains("SEASON") || header.contains("बुवाई") -> {
            Triple(Icons.Default.GridOn, Color(0xFF1565C0), Color(0xFFE3F2FD))
        }
        header.contains("3") || header.contains("WATER") || header.contains("जल") -> {
            Triple(Icons.Default.WaterDrop, Color(0xFF00838F), Color(0xFFE0F7FA))
        }
        header.contains("4") || header.contains("PEST") || header.contains("कीट") -> {
            Triple(Icons.Default.BugReport, Color(0xFFC62828), Color(0xFFFFEBEE))
        }
        else -> {
            Triple(Icons.Default.Psychology, MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.2f))
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth().testTag("advisory_section_card"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = containerBg)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = cleanHeader,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = tint
                )
            }
            Text(
                text = text,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
fun CropListItem(crop: UserCropEntity, onDelete: () -> Unit) {
    val growthPercent = when (crop.growthStage.lowercase()) {
        "sowing" -> 0.2f
        "vegetative" -> 0.45f
        "flowering" -> 0.7f
        "pod development", "fruiting", "pod/grain fill" -> 0.85f
        "harvested", "harvesting" -> 1.0f
        else -> 0.5f
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            // Left color strip indicating agriculture growth
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .align(Alignment.CenterVertically)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.secondary
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (crop.cropName.lowercase()) {
                                    "soybean" -> Icons.Default.Grass
                                    "cotton" -> Icons.Default.Eco
                                    "sugarcane" -> Icons.Default.Park
                                    else -> Icons.Default.Grain
                                },
                                contentDescription = crop.cropName,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = crop.cropName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${crop.season} Season • ${crop.acreage} Acres",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete Crop",
                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Growth Milestone Progress Bar
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Growth Stage: ${crop.growthStage}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${(growthPercent * 100).toInt()}% Mature",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { growthPercent },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.outlineVariant
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Sowing Date tag
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Sown on ${crop.sowingDate}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun CropDetailItem(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.width(135.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text(
                text = label,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
            Text(
                text = value,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCropDialog(onDismiss: () -> Unit, onAdd: (String, String, String, String, Double) -> Unit) {
    var cropName by remember { mutableStateOf("") }
    var selectedStage by remember { mutableStateOf("Sowing") }
    var selectedSeason by remember { mutableStateOf("Kharif") }
    var acreageText by remember { mutableStateOf("") }
    
    val stages = listOf("Sowing", "Vegetative", "Flowering", "Pod/Grain Fill", "Harvesting")
    val seasons = listOf("Kharif", "Rabi", "Zaid")

    var dateText by remember {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        mutableStateOf(formatter.format(Date()))
    }

    var expandedStage by remember { mutableStateOf(false) }
    var expandedSeason by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Register Crop Profile") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = cropName,
                    onValueChange = { cropName = it },
                    label = { Text("Crop Name (e.g., Soybean)") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("crop_name_field"),
                    singleLine = true
                )

                // Date Picker (simple input for compatibility)
                OutlinedTextField(
                    value = dateText,
                    onValueChange = { dateText = it },
                    label = { Text("Sowing Date (YYYY-MM-DD)") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("sowing_date_field"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = acreageText,
                    onValueChange = { acreageText = it },
                    label = { Text("Farm Size (Acreage)") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("acreage_field"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )

                // Dropdown mock for Stage
                ExposedDropdownMenuBox(
                    expanded = expandedStage,
                    onExpandedChange = { expandedStage = !expandedStage },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = selectedStage,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Growth Stage") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedStage) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = expandedStage,
                        onDismissRequest = { expandedStage = false }
                    ) {
                        stages.forEach { stage ->
                            DropdownMenuItem(
                                text = { Text(stage) },
                                onClick = {
                                    selectedStage = stage
                                    expandedStage = false
                                }
                            )
                        }
                    }
                }

                // Dropdown mock for Season
                ExposedDropdownMenuBox(
                    expanded = expandedSeason,
                    onExpandedChange = { expandedSeason = !expandedSeason },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = selectedSeason,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Crop Season") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedSeason) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = expandedSeason,
                        onDismissRequest = { expandedSeason = false }
                    ) {
                        seasons.forEach { rSeason ->
                            DropdownMenuItem(
                                text = { Text(rSeason) },
                                onClick = {
                                    selectedSeason = rSeason
                                    expandedSeason = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalAcres = acreageText.toDoubleOrNull() ?: 1.0
                    if (cropName.trim().isNotEmpty()) {
                        onAdd(cropName, dateText, selectedStage, selectedSeason, finalAcres)
                    }
                },
                modifier = Modifier.testTag("submit_crop_btn")
            ) {
                Text("Add Profile")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// ==========================================
// CROP ROTATION AND PEST MANAGEMENT ADVISORY MODULE
// ==========================================

@Composable
fun RotationAndPestsTabContent(viewModel: KrishiViewModel) {
    val userCrops by viewModel.cropsList.collectAsState()
    val weatherState by viewModel.currentWeather.collectAsState()
    val activeProfile by viewModel.activeProfile.collectAsState()

    // Determine the user's focus crop
    val initialCrop = userCrops.firstOrNull()?.cropName ?: "Soybean"
    var selectedCropName by remember { mutableStateOf(initialCrop) }
    
    val cropsList = listOf("Soybean", "Cotton", "Wheat", "Rice", "Sugarcane", "Mustard", "Chickpea")
    val displayCrop = if (cropsList.contains(selectedCropName)) selectedCropName else "Soybean"

    val regionText = activeProfile?.let { "${it.village}, ${it.district}, ${it.state}" } ?: "Vidarbha, Maharashtra"
    val isMaharashtra = activeProfile?.state?.lowercase()?.contains("maharashtra") ?: true

    // Dynamic weather data
    val currentTemp = weatherState?.temp ?: 29.5
    val currentHum = weatherState?.humidity ?: 78
    val weatherCond = weatherState?.condition ?: "Sunny"

    // Dynamic calculation of insect & disease risk percentages based on sensor/station weather
    val (fungalRisk, suckingRisk, chewingRisk) = remember(currentTemp, currentHum, weatherCond) {
        // Rust/Blight risk: hum > 70% is main accelerator
        val fVal = when {
            currentHum >= 80 -> 0.88f
            currentHum >= 65 -> 0.60f
            else -> 0.25f
        }
        // Sapsuckers risk: hot + dry conditions speed up lifecycle of aphids, thrips
        val sVal = when {
            currentTemp >= 35.0 && currentHum <= 55 -> 0.85f
            currentTemp >= 30.0 && currentHum <= 70 -> 0.55f
            else -> 0.30f
        }
        // Chewing risk: ideal warm zone (22-31C) with ambient humidity
        val cVal = when {
            currentTemp in 23.0..32.0 && currentHum >= 60 -> 0.78f
            else -> 0.40f
        }
        Triple(fVal, sVal, cVal)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("rotation_pests_tab"),
        contentPadding = PaddingValues(top = 16.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Dynamic Rotation & IPM Advisory",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Real-time crop-health scheduling customized for $regionText based on current weather conditions.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        // Live Weather Context Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.WbCloudy,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Current Regional Weather Context",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF4CAF50).copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Station Linked",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Temp Box
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Column {
                                Icon(Icons.Default.Thermostat, contentDescription = null, tint = Color(0xFFE57373), modifier = Modifier.size(16.dp))
                                Text("Temperature", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("$currentTemp°C", fontWeight = FontWeight.Black, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                        
                        // Humid Box
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Column {
                                Icon(Icons.Default.WaterDrop, contentDescription = null, tint = Color(0xFF64B5F6), modifier = Modifier.size(16.dp))
                                Text("Humidity", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("$currentHum%", fontWeight = FontWeight.Black, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }

                        // Cond Box
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Column {
                                Icon(Icons.Default.WbCloudy, contentDescription = null, tint = Color(0xFFFFB74D), modifier = Modifier.size(16.dp))
                                Text("Climate", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(weatherCond, fontWeight = FontWeight.Black, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // Selected Crop Selector
        item {
            Column {
                Text(
                    text = "Select Crop to Diagnose",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    cropsList.forEach { crop ->
                        val isSelected = crop == selectedCropName
                        val hasUserRegistered = userCrops.any { it.cropName.lowercase().trim() == crop.lowercase().trim() }
                        
                        Box(
                            modifier = Modifier
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                    RoundedCornerShape(20.dp)
                                )
                                .clickable { selectedCropName = crop }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .border(
                                    1.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    RoundedCornerShape(20.dp)
                                )
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = crop,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                if (hasUserRegistered) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                                CircleShape
                                            )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 1: Dynamic Crop Rotation Planner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Sustainable Crop Rotation Cycle",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Soil Fixer",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "To preserve trace minerals and break endemic pest pupae in $regionText, we advise against continuous monoculture. Pivot to this cycle:",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 15.sp
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Rotation Timeline
                    val rotationSteps = when (displayCrop) {
                        "Soybean" -> listOf(
                            RotationStep("Current (Kharif)", "Soybean", "Primary legume crop fixing low-intensity natural nitrogen."),
                            RotationStep("Next (Rabi)", "Wheat / Chickpea", "Chickpea maximizes nitrogen build, Wheat utilizes deep roots."),
                            RotationStep("Zaid (Summer)", "Green Gram (Mung)", "Green manure restores rich organic carbon and soft crumbs.")
                        )
                        "Cotton" -> listOf(
                            RotationStep("Current (Kharif)", "Cotton", "Deep feeder depletes major macro elements from the soil."),
                            RotationStep("Next (Rabi)", "Gram (Harbhara) / Mustard", "Gram acts as legume breaking high bollworm spores."),
                            RotationStep("Zaid (Summer)", "Sesbania (Dhaincha)", "Cover crop protects topsoil from heat dehydration and cracking.")
                        )
                        "Wheat" -> listOf(
                            RotationStep("Current (Rabi)", "Wheat", "Heavy grass requiring high nitrogen and phosphorous levels."),
                            RotationStep("Next (Zaid/Kharif)", "Mungbean / Soybean", "Legume restores loose structure and organic nitrogen complexes."),
                            RotationStep("Phase 3", "Sesame / Pearl Millet", "Breaks grassy weed cycles like Phalaris minor.")
                        )
                        "Rice" -> listOf(
                            RotationStep("Current (Kharif)", "Rice (Wet Paddy)", "Heavy clay flood crop compromising oxygen flow."),
                            RotationStep("Next (Rabi)", "Linseed / Black Gram", "Urd dal utilizes residual sub-surface moisture efficiently."),
                            RotationStep("Zaid (Summer)", "Sudan Grass / Fallow", "Allows soil aeration and structural micro-fracturing.")
                        )
                        "Sugarcane" -> listOf(
                            RotationStep("Current (Annual)", "Sugarcane", "12-18 month high-intensity carbon extractor."),
                            RotationStep("Next cycle", "Cowpea / Sunn Hemp", "Suppresses ratoon soil toxicity & parasitic root nematodes."),
                            RotationStep("Phase 3", "Wheat / Potato", "Aerate the hard clay pan through diverse organic root systems.")
                        )
                        "Mustard" -> listOf(
                            RotationStep("Current (Rabi)", "Mustard", "Deep taproot sulfur feeder, breaks weed lifecycles."),
                            RotationStep("Next (Zaid)", "Pigeon Pea (Arhar)", "Restores soil phosphate availability through organic exudates."),
                            RotationStep("Next (Kharif)", "Pearl Millet (Bajra)", "High biomass crop rebuilding soil structure.")
                        )
                        else -> listOf(
                            RotationStep("Current (Rabi)", "Chickpea (Gram)", "Nitrogen-generating winter legume."),
                            RotationStep("Next (Zaid)", "Summer Maize", "Utilizes stored Nitrogen, breaks crop diseases."),
                            RotationStep("Next (Kharif)", "Sorghum (Jowar)", "Deep structural roots gather subterranean nutrients.")
                        )
                    }

                    rotationSteps.forEachIndexed { i, step ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.width(28.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .background(
                                            if (i == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = (i + 1).toString(),
                                        color = if (i == 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (i < rotationSteps.size - 1) {
                                    Box(
                                        modifier = Modifier
                                            .width(2.dp)
                                            .height(38.dp)
                                            .background(MaterialTheme.colorScheme.outlineVariant)
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.width(12.dp))
                            
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = step.crop,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = step.phase,
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = step.description,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 14.sp,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Nitrogen / Carbon benefit badge
                    val rotationBenefit = when (displayCrop) {
                        "Soybean", "Chickpea" -> "Estimated Benefit: Saves up to 25% of synthetic Nitrogen requirements for subsequent Rabi cereal crops."
                        "Cotton" -> "Estimated Benefit: Sowing gram breaks the pink-bollworm life cycle by removing continuous winter grub feed."
                        "Rice" -> "Estimated Benefit: Rabi pulses utilize residual soil humidity, reducing pump electricity costs by 4,500 INR/hectare."
                        else -> "Estimated Benefit: Rotational tap-root variance increases overall loam aeration indices by 15-20%."
                    }
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = rotationBenefit,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // Section 2: Real-time Pest Vulnerability Risk Index Map
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Live Pest Risk Diagnostics",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.errorContainer, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            val generalAlert = if (currentHum >= 75) "High Spore Risk" else "Aggressive Sap Sucking"
                            Text(
                                text = generalAlert,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Dynamic pest infestation probability derived from current sensor parameters ($currentTemp°C & $currentHum% RH):",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 15.sp
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))

                    // Gauge 1: Fungal Spores / Blights
                    val fungalRiskPercent = (fungalRisk * 100).toInt()
                    val fungalColor = if (fungalRisk >= 0.7f) Color(0xFFD32F2F) else if (fungalRisk >= 0.45f) Color(0xFFFBC02D) else Color(0xFF388E3C)
                    val fungalText = if (fungalRisk >= 0.7f) "Critical spore spread risk" else if (fungalRisk >= 0.45f) "Moderate humidity alert" else "Low risk"
                    
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Fungal spores & Mycelium blights", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("$fungalRiskPercent% ($fungalText)", color = fungalColor, fontWeight = FontWeight.Black, fontSize = 11.sp)
                        }
                        LinearProgressIndicator(
                            progress = { fungalRisk },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = fungalColor,
                            trackColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Gauge 2: Sucking Pests (thrips/aphids)
                    val suckingRiskPercent = (suckingRisk * 100).toInt()
                    val suckingColor = if (suckingRisk >= 0.7f) Color(0xFFD32F2F) else if (suckingRisk >= 0.45f) Color(0xFFFBC02D) else Color(0xFF388E3C)
                    val suckingText = if (suckingRisk >= 0.7f) "Critical hot-dry swarming" else if (suckingRisk >= 0.45f) "Mild reproduction" else "Slow propagation"

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Aphids, Thrips & Whiteflies risk", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("$suckingRiskPercent% ($suckingText)", color = suckingColor, fontWeight = FontWeight.Black, fontSize = 11.sp)
                        }
                        LinearProgressIndicator(
                            progress = { suckingRisk },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = suckingColor,
                            trackColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Gauge 3: Chewing Caterpillars (Spodoptera / Armyworm / Bollworm)
                    val chewingRiskPercent = (chewingRisk * 100).toInt()
                    val chewingColor = if (chewingRisk >= 0.7f) Color(0xFFD32F2F) else if (chewingRisk >= 0.45f) Color(0xFFFBC02D) else Color(0xFF388E3C)
                    val chewingText = if (chewingRisk >= 0.7f) "Severe larval hatching" else if (chewingRisk >= 0.45f) "Active feeding" else "Dormant"

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Bollworms & Larval Armyworms", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("$chewingRiskPercent% ($chewingText)", color = chewingColor, fontWeight = FontWeight.Black, fontSize = 11.sp)
                        }
                        LinearProgressIndicator(
                            progress = { chewingRisk },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = chewingColor,
                            trackColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                }
            }
        }

        // Section 3: Actionable Integrated Pest Management Strategies
        item {
            Column {
                Text(
                    text = "Integrated Pest Management (IPM) for $displayCrop",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                val strategies = when (displayCrop) {
                    "Soybean" -> listOf(
                        IPMStrategy("Cultural / Mechanical Strategy", "Sow 20 yellow sticky traps per acre around row edges to capture whitefly adults. Remove self-sown weed hosts like Parthenium immediately.", Icons.Default.Info),
                        IPMStrategy("Organic / Biological Defense", "Spray Neem seed kernel extract (NSKE 5%) or cold-pressed Neem Oil (10,000 ppm) @ 2.5 ml/Liter during sunrise. Boosts natural predatory ladybird larvae.", Icons.Default.Check),
                        IPMStrategy("Safe Chemical Top-Dress", "If leaf damage exceeds 10%, apply Chlorantraniliprole 18.5% SC @ 150ml in 200 Liters of water per acre. Spray only when wind speeds run below 15 km/h.", Icons.Default.Warning)
                    )
                    "Cotton" -> listOf(
                        IPMStrategy("Cultural / Mechanical Strategy", "Deploy pink bollworm pheromone traps (5 per acre) when crop reaches flowering. Hand-pick flared squares and infested rosetted buds.", Icons.Default.Info),
                        IPMStrategy("Organic / Biological Defense", "Introduce Trichogramma bactrae parasites (@ 50,000 eggs/acre). Spray Beauveria bassiana fungi bio-pesticide during mild humid evenings.", Icons.Default.Check),
                        IPMStrategy("Safe Chemical Top-Dress", "For whitefly outbreaks, spray Diafenthiuron 50% WP @ 250g per acre. Avoid repetitive synthetic pyrethroid sprays to dodge resurgence issues.", Icons.Default.Warning)
                    )
                    "Wheat" -> listOf(
                        IPMStrategy("Cultural / Mechanical Strategy", "Avoid excessive pre-sowing nitrogen top-dress. Keep drainage outlets unblocked to avoid waterlogged root rotting.", Icons.Default.Info),
                        IPMStrategy("Organic / Biological Defense", "Treat seed stock with Trichoderma viride powder @ 10g/kg of seed to protect roots against soilborn Fusarium rust spores.", Icons.Default.Check),
                        IPMStrategy("Safe Chemical Top-Dress", "For severe rust infections (golden powder coats), apply Propiconazole 25% EC @ 1ml/Liter. Discontinue chemical treatments 30 days prior to kernel harvesting.", Icons.Default.Warning)
                    )
                    "Rice" -> listOf(
                        IPMStrategy("Cultural / Mechanical Strategy", "Maintain alternative wetting and drying (AWD) intervals rather than full deep flood lines, reducing stem borer moths.", Icons.Default.Info),
                        IPMStrategy("Organic / Biological Defense", "Erect owl perches (10/acre) to establish chemical-free rat control. Spray Pseudomonas fluorescens @ 5g/L for leaf blast immunity.", Icons.Default.Check),
                        IPMStrategy("Safe Chemical Top-Dress", "Control BPH (Brown Plant Hopper) outbreaks via Pymetrozine 50% WDG @ 120g/acre. Direct the sprayer nozzle directly at structural plant bases.", Icons.Default.Warning)
                    )
                    "Sugarcane" -> listOf(
                        IPMStrategy("Cultural / Mechanical Strategy", "Aerate the ratoon plots by periodic trash mulching. De-trash lower leaves (5th to 8th month) to arrest woolly aphid spread.", Icons.Default.Info),
                        IPMStrategy("Organic / Biological Defense", "Utilize predatory moths (Epiricania melanoleuca) to naturally cleanse woolly aphid colonies. Ensures robust trace mineral counts.", Icons.Default.Check),
                        IPMStrategy("Safe Chemical Top-Dress", "Exterminate continuous micro-borers using Chlorantraniliprole 0.4% Granules @ 7.5 kg/acre applied deep at the watering root level.", Icons.Default.Warning)
                    )
                    "Mustard" -> listOf(
                        IPMStrategy("Cultural / Mechanical Strategy", "Sow early (before late October) to escape critical winter aphid swarms. Remove aphid-colonized terminal twigs manually.", Icons.Default.Info),
                        IPMStrategy("Organic / Biological Defense", "Apply Verticillium lecanii bio-formulations @ 5g/Liter in overcast conditions. Highly effective in damp, humid micro-climates.", Icons.Default.Check),
                        IPMStrategy("Safe Chemical Top-Dress", "In case of severe aphid colony growth (>50 insects/twig), spray Dimethoate 30% EC @ 2ml/L. Refrain from spraying during active daytime bee pollination.", Icons.Default.Warning)
                    )
                    else -> listOf(
                        IPMStrategy("Cultural / Mechanical Strategy", "Maintain deep lines. Hand-pull major root-rot wilt spots immediately to block contiguous block transmissions.", Icons.Default.Info),
                        IPMStrategy("Organic / Biological Defense", "Incorporate Trichoderma-enriched vermicompost during land preparation. Spray Metarhizium anisopliae spore suspensions @ 4g/Liter.", Icons.Default.Check),
                        IPMStrategy("Safe Chemical Top-Dress", "Rescue pod borer swarms with Emamectin Benzoate 5% SG @ 80 grams per acre. Treat at early dawn or twilight hours.", Icons.Default.Warning)
                    )
                }

                strategies.forEach { strategy ->
                    val color = when (strategy.title) {
                        "Cultural / Mechanical Strategy" -> MaterialTheme.colorScheme.primary
                        "Organic / Biological Defense" -> Color(0xFF2E7D32)
                        else -> Color(0xFFC62828)
                    }
                    val bg = when (strategy.title) {
                        "Cultural / Mechanical Strategy" -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
                        "Organic / Biological Defense" -> Color(0xFFE8F5E9)
                        else -> Color(0xFFFFEBEE)
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .testTag("ipm_card_${strategy.title.replace(" ", "_")}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = bg)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(color.copy(alpha = 0.12f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = strategy.icon,
                                    contentDescription = null,
                                    tint = color,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            
                            Spacer(modifier = Modifier.width(12.dp))
                            
                            Column {
                                Text(
                                    text = strategy.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = color
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = strategy.message,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Dynamic Warning footer
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "STARK IPM SAFETY WARNING",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = "Chemical chemical names and concentrations listed correspond to CIBRC standard guides. ALWAYS wear defensive goggles and long gloves while spraying pesticides. Never deploy chemicals within 2 weeks of predicted rain to avoid runoffs.",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 13.sp
                    )
                }
            }
        }
    }
}

data class RotationStep(
    val phase: String,
    val crop: String,
    val description: String
)

data class IPMStrategy(
    val title: String,
    val message: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)


