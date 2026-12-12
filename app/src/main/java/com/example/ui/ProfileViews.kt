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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import com.example.R
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Brush
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ProfileEntity
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileView(viewModel: KrishiViewModel) {
    val currentProfile by viewModel.activeProfile.collectAsState()
    val isPremium by viewModel.isPremium.collectAsState()
    val syncStatus by viewModel.syncServerStatus.collectAsState()

    var showEditDialog by remember { mutableStateOf(false) }
    var showRazorpayDialog by remember { mutableStateOf(false) }
    var isSimultaneousGsignin by remember { mutableStateOf(false) }
    var gSignInUser by remember { mutableStateOf<String?>("Rajesh Kumar (Google Authenticated)") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- Header Section ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_farm_profile_bg_1782302546427),
                        contentDescription = "Farm Profile Background",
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
                                        Color.Black.copy(alpha = 0.75f)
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
                            text = "Member Center",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Manage rural profile, land details & subscriptions",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        // --- User Account & Auth Banner ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Avatar
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentProfile?.fullName ?: "Rajesh Kumar",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Phone: ${currentProfile?.phone ?: "+91 9876543210"}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(Color(0xFF4CAF50), CircleShape)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = syncStatus,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        IconButton(onClick = { showEditDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Profile",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                    Spacer(modifier = Modifier.height(12.dp))

                    // Regional details
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        ProfileMetadataChip("Village", currentProfile?.village ?: "Umred")
                        ProfileMetadataChip("District", currentProfile?.district ?: "Nagpur")
                        ProfileMetadataChip("Region", currentProfile?.state ?: "Maharashtra")
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        ProfileMetadataChip(
                            "Language Preference",
                            when (currentProfile?.language) {
                                "hi" -> "हिन्दी (Hindi)"
                                "mr" -> "मराठी (Marathi)"
                                "te" -> "తెలుగు (Telugu)"
                                else -> "English"
                            }
                        )
                        ProfileMetadataChip("Telemetry Coordinates", "${currentProfile?.latitude ?: 20.85}, ${currentProfile?.longitude ?: 79.32}")
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    
                    val profileContext = LocalContext.current
                    val profileLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.RequestMultiplePermissions()
                    ) { permissions ->
                        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
                        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
                        if (fineGranted || coarseGranted) {
                            fetchAndStoreProfileLocation(profileContext, viewModel)
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            val listToRequest = mutableListOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                listToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            profileLauncher.launch(listToRequest.toTypedArray())
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sync_gps_button"),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Detect Current GPS Location", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // --- Google Sign-in Firebase Auth Action ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Secure Account Backup (Firebase Active)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            isSimultaneousGsignin = true
                            gSignInUser = "Rajesh Kumar (rajesh.kumar@gmail.com)"
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        elevation = ButtonDefaults.buttonElevation(1.dp),
                        modifier = Modifier.fillMaxWidth().testTag("google_auth_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudSync,
                            contentDescription = "Google ID",
                            tint = Color(0xFFEA4335),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(gSignInUser ?: "Backup via Google Auth", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // --- Subscription Comparer Panel ---
        item {
            Text(
                text = "KrishiMitra Subscription Plans",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("pricing_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isPremium) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface
                )
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Premium Field Master",
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Unlock the full power of agricultural AI",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "₹499/Year",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    FeatureCompareRow(isPremium, "Unlimited advisory AI inquiries (Free limited to 3)", true)
                    FeatureCompareRow(isPremium, "Disease & Pest diagnostic models (gemini-3.1-pro-preview High Thinking)", true)
                    FeatureCompareRow(isPremium, "Regional Agri-Officer Direct Consultation trigger assistance", true)
                    FeatureCompareRow(isPremium, "Advanced local weather warnings (Heat stress alerts & Water logging tips)", true)
                    FeatureCompareRow(isPremium, "Priority Offline-to-Cloud sync capabilities (Firestore backend)", true)

                    Spacer(modifier = Modifier.height(20.dp))

                    if (isPremium) {
                        Button(
                            onClick = { viewModel.downgradeToFree() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("cancel_sub_btn")
                        ) {
                            Text("Revert to Free Plan Sandbox", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = { showRazorpayDialog = true },
                            modifier = Modifier.fillMaxWidth().testTag("upgrade_sub_btn")
                        ) {
                            Icon(Icons.Default.WorkspacePremium, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Upgrade via Razorpay Secure", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // --- Profile Editing Dialog ---
    if (showEditDialog && currentProfile != null) {
        var name by remember { mutableStateOf(currentProfile!!.fullName) }
        var phone by remember { mutableStateOf(currentProfile!!.phone) }
        var selectedLanguage by remember { mutableStateOf(currentProfile!!.language) }
        var state by remember { mutableStateOf(currentProfile!!.state) }
        var district by remember { mutableStateOf(currentProfile!!.district) }
        var village by remember { mutableStateOf(currentProfile!!.village) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Update Farmer Profile") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full Name") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("edit_name"),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone Number") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("edit_phone"),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = village,
                        onValueChange = { village = it },
                        label = { Text("Village (गांव)") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("edit_village"),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = district,
                        onValueChange = { district = it },
                        label = { Text("District (जिला)") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("edit_district"),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = state,
                        onValueChange = { state = it },
                        label = { Text("State (राज्य)") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("edit_state"),
                        singleLine = true
                    )

                    // Compact lang choice
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        LanguageCompactButton("hi", "हिन्दी", selectedLanguage) { selectedLanguage = "hi" }
                        LanguageCompactButton("en", "English", selectedLanguage) { selectedLanguage = "en" }
                        LanguageCompactButton("mr", "मराठी", selectedLanguage) { selectedLanguage = "mr" }
                        LanguageCompactButton("te", "తెలుగు", selectedLanguage) { selectedLanguage = "te" }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateProfileInfo(name, phone, selectedLanguage, state, district, village)
                        showEditDialog = false
                    },
                    modifier = Modifier.testTag("save_profile_btn")
                ) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Discard")
                }
            }
        )
    }

    // --- Razorpay Payment simulation Popup ---
    if (showRazorpayDialog) {
        var isPaying by remember { mutableStateOf(false) }
        var paymentStatusText by remember { mutableStateOf("Awaiting checkout selection") }
        val orderId = remember { "order_KM_" + UUID.randomUUID().toString().take(8).uppercase() }

        AlertDialog(
            onDismissRequest = { if (!isPaying) showRazorpayDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CurrencyRupee,
                        contentDescription = null,
                        tint = Color(0xFF0F9D58)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Razorpay Secure Checkout", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "KrishiMitra Premium Annual Membership",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "₹499.00",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    Box(
                        modifier = Modifier
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant,
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Order ID: $orderId",
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (isPaying) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = paymentStatusText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Text(
                            text = "Choose a simulated payment option to complete your test purchase securely through Razorpay APIs:",
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = {
                if (!isPaying) {
                    Button(
                        onClick = {
                            isPaying = true
                            paymentStatusText = "Simulating Razorpay network handshake..."
                            viewModel.triggerRazorpayUpgrade { success ->
                                isPaying = false
                                showRazorpayDialog = false
                            }
                        },
                        modifier = Modifier.testTag("razorpay_success_mock")
                    ) {
                        Text("Pay via Mock UPI")
                    }
                }
            },
            dismissButton = {
                if (!isPaying) {
                    TextButton(onClick = { showRazorpayDialog = false }) {
                        Text("Cancel")
                    }
                }
            }
        )
    }
}

@Composable
fun ProfileMetadataChip(label: String, value: String) {
    Box(
        modifier = Modifier
            .background(
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Column {
            Text(text = label, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
            Text(text = value, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
fun FeatureCompareRow(isActive: Boolean, featureText: String, isSupportedInPremium: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (isSupportedInPremium) Icons.Default.CheckCircle else Icons.Default.Cancel,
            contentDescription = null,
            tint = if (isSupportedInPremium) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = featureText,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun LanguageCompactButton(langId: String, text: String, current: String, onClick: () -> Unit) {
    val active = langId == current
    Box(
        modifier = Modifier
            .background(
                if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                RoundedCornerShape(8.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun fetchAndStoreProfileLocation(context: Context, viewModel: KrishiViewModel) {
    if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    ) {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location: Location? ->
                if (location != null) {
                    Log.d("ProfileView", "Fused location loaded in profile: ${location.latitude}, ${location.longitude}")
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
                            Log.d("ProfileView", "LocationManager location loaded in profile: ${bestLocation.latitude}, ${bestLocation.longitude}")
                            viewModel.updateProfileLocation(bestLocation.latitude, bestLocation.longitude)
                        }
                    } catch (e: Exception) {
                        Log.e("ProfileView", "LocationManager failed in profile", e)
                    }
                }
            }
            .addOnFailureListener { e ->
                Log.e("ProfileView", "Fused location failed, trying fallback LocationManager", e)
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
                    Log.e("ProfileView", "Fallback LocationManager failure", ex)
                }
            }
    }
}
