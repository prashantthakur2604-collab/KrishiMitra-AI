package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ProductOrderEntity
import com.example.data.ProductReviewEntity
import java.text.SimpleDateFormat
import java.util.*

// Local representation of a Shop Product
data class ShopProduct(
    val id: String,
    val name: String,
    val category: String,
    val marketPrice: Double,
    val krishiPrice: Double,
    val description: String,
    val icon: ImageVector,
    val rating: Float = 4.7f,
    val isAeroponic: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopView(viewModel: KrishiViewModel) {
    val orders by viewModel.ordersList.collectAsState()
    val activeProfile by viewModel.activeProfile.collectAsState()
    val discountedPrices by viewModel.discountedPrices.collectAsState()
    val productStock by viewModel.productStock.collectAsState()
    val customProductPrices by viewModel.customProductPrices.collectAsState()

    var activeSubSection by remember { mutableStateOf(0) } // 0 = Catalog, 1 = Cart, 2 = My Orders
    var selectedCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }

    // In-memory Cart state
    val cart = remember { mutableStateMapOf<String, Int>() } // productId -> quantity
    var detailedProduct by remember { mutableStateOf<ShopProduct?>(null) }

    val rawProducts = listOf(
        ShopProduct(
            id = "aeroponic_tower_stand",
            name = "Aeroponic Vertical Tower Stand",
            category = "Aeroponics",
            marketPrice = 4999.0,
            krishiPrice = 3999.0,
            description = "Advanced 5-tier modular space-saving vertical cultivation tower. Ideal for growing up to 40 leafy greens, herbs, and strawberries using minimal space.",
            icon = Icons.Default.VerticalShades,
            rating = 4.9f,
            isAeroponic = true
        ),
        ShopProduct(
            id = "submersible_mist_pump",
            name = "Submersible High-Pressure Mist Pump",
            category = "Aeroponics",
            marketPrice = 1875.0,
            krishiPrice = 1500.0,
            description = "12V DC high-pressure quiet submersible water pump optimized for reliable continuous misting in vertical aeroponic towers.",
            icon = Icons.Default.WaterDrop,
            rating = 4.8f,
            isAeroponic = true
        ),
        ShopProduct(
            id = "misting_nozzles_12",
            name = "Aeroponic Misting Nozzles (12 Pcs)",
            category = "Aeroponics",
            marketPrice = 499.0,
            krishiPrice = 399.0,
            description = "Super-fine 0.3mm brass/plastic high-density nozzles for optimal droplet size. Keeps roots aerated and perfectly hydrated.",
            icon = Icons.Default.Grain,
            rating = 4.6f,
            isAeroponic = true
        ),
        ShopProduct(
            id = "hydroponic_net_pots",
            name = "Hydroponic Net Pots (50 Pcs, 2\")",
            category = "Aeroponics",
            marketPrice = 375.0,
            krishiPrice = 300.0,
            description = "Slotted mesh design heavy-duty net pots for strong root development and easy cleaning. Durable, UV-stabilized plastic.",
            icon = Icons.Default.GridOn,
            rating = 4.7f,
            isAeroponic = true
        ),
        ShopProduct(
            id = "liquid_nutrient_ab",
            name = "Premium Liquid Nutrient A & B (1L each)",
            category = "Aeroponics",
            marketPrice = 999.0,
            krishiPrice = 799.0,
            description = "Balanced premium NPK liquid nutrients enriched with iron, calcium, and trace elements for vertical aeroponic & hydroponic setups.",
            icon = Icons.Default.Opacity,
            rating = 4.9f,
            isAeroponic = true
        ),
        ShopProduct(
            id = "flexible_hose_50",
            name = "Agri-Grade Flexible Hose Pipe (50m)",
            category = "Irrigation",
            marketPrice = 1249.0,
            krishiPrice = 999.0,
            description = "Heavy-duty 1/2 inch double-layered agricultural water delivery hose pipe. Anti-kink, UV-resistant, and high temperature proof.",
            icon = Icons.Default.RingVolume,
            rating = 4.5f
        ),
        ShopProduct(
            id = "drip_lateral_100",
            name = "PVC Lateral Drip Irrigation Pipe (100m)",
            category = "Irrigation",
            marketPrice = 1499.0,
            krishiPrice = 1199.0,
            description = "ISI certified 16mm drip lateral irrigation pipe. Smooth inner surface minimizes friction losses and prevents clogging.",
            icon = Icons.Default.Waves,
            rating = 4.7f
        ),
        ShopProduct(
            id = "digital_soil_tester",
            name = "3-in-1 pH & Moisture Soil Tester",
            category = "Tools",
            marketPrice = 1125.0,
            krishiPrice = 900.0,
            description = "Instant-read probe for Soil pH, Moisture, and Sunlight levels. Dual metallic probes - requires no batteries.",
            icon = Icons.Default.Science,
            rating = 4.8f
        ),
        ShopProduct(
            id = "organic_vermicompost",
            name = "Organic Vermicompost booster (10 kg)",
            category = "Tools",
            marketPrice = 499.0,
            krishiPrice = 399.0,
            description = "100% pure premium organic worm castings. Enriches soil structure, improves aeration, and stimulates healthy root systems.",
            icon = Icons.Default.Eco,
            rating = 4.8f
        ),
        ShopProduct(
            id = "seed_sowing_machine",
            name = "Handheld Easy-Seed Sower",
            category = "Tools",
            marketPrice = 875.0,
            krishiPrice = 700.0,
            description = "Ergonomic adjustable single-row manual precision seeder. Reduces back strain and spaces seeds evenly for all crops.",
            icon = Icons.Default.Construction,
            rating = 4.6f
        )
    )

    val products = rawProducts.map { product ->
        val customPrice = customProductPrices[product.id] ?: product.krishiPrice
        product.copy(krishiPrice = customPrice)
    }

    val categories = listOf("All", "Aeroponics", "Irrigation", "Tools")

    val totalItemsInCart = cart.values.sum()
    val totalKrishiPrice = cart.entries.sumOf { entry ->
        val product = products.find { it.id == entry.key }
        (product?.krishiPrice ?: 0.0) * entry.value
    }
    val totalMarketPrice = cart.entries.sumOf { entry ->
        val product = products.find { it.id == entry.key }
        (product?.marketPrice ?: 0.0) * entry.value
    }
    val totalSavings = totalMarketPrice - totalKrishiPrice

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // --- Inner Tab Headers ---
        TabRow(
            selectedTabIndex = activeSubSection,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth().testTag("shop_navigation_tab_row")
        ) {
            Tab(
                selected = activeSubSection == 0,
                onClick = { activeSubSection = 0 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Storefront, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Products", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                },
                modifier = Modifier.testTag("shop_tab_products")
            )
            Tab(
                selected = activeSubSection == 1,
                onClick = { activeSubSection = 1 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BadgedBox(
                            badge = {
                                if (totalItemsInCart > 0) {
                                    Badge(containerColor = MaterialTheme.colorScheme.error) {
                                        Text(totalItemsInCart.toString(), color = Color.White)
                                    }
                                }
                            }
                        ) {
                            Icon(imageVector = Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Cart", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                },
                modifier = Modifier.testTag("shop_tab_cart")
            )
            Tab(
                selected = activeSubSection == 2,
                onClick = { activeSubSection = 2 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("My Orders", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                },
                modifier = Modifier.testTag("shop_tab_orders")
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (activeSubSection) {
                0 -> {
                    // --- Product Catalog View ---
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Direct From Manufacturer Promo Banner
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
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
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalOffer,
                                        contentDescription = "Offer",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Direct-to-Farmer Support",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "All products listed are strictly 20% Cheaper than retail market rates. Save more, grow better!",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                        lineHeight = 15.sp
                                    )
                                }
                            }
                        }

                        // Search and Categories Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Search accessories...", fontSize = 13.sp) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("shop_search_input"),
                                shape = RoundedCornerShape(26.dp),
                                singleLine = true,
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(20.dp)) },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                )
                            )
                        }

                        // Horizontal Category Chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            categories.forEach { category ->
                                val isSelected = selectedCategory == category
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedCategory = category },
                                    label = { Text(category, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                                    modifier = Modifier.testTag("shop_chip_$category"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                )
                            }
                        }

                        // Filter product list
                        val filteredProducts = products.filter { product ->
                            (selectedCategory == "All" || product.category == selectedCategory) &&
                                    (searchQuery.isEmpty() || product.name.contains(searchQuery, ignoreCase = true) || product.description.contains(searchQuery, ignoreCase = true))
                        }

                        if (filteredProducts.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.SearchOff,
                                        contentDescription = null,
                                        modifier = Modifier.size(48.dp),
                                        tint = MaterialTheme.colorScheme.outline
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text("No matching agri products found.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(filteredProducts) { product ->
                                    ProductCatalogCard(
                                        product = product,
                                        quantity = cart[product.id] ?: 0,
                                        onAdd = {
                                            cart[product.id] = (cart[product.id] ?: 0) + 1
                                        },
                                        onRemove = {
                                            val current = cart[product.id] ?: 0
                                            if (current > 1) {
                                                cart[product.id] = current - 1
                                            } else {
                                                cart.remove(product.id)
                                            }
                                        },
                                        onCardClick = {
                                            detailedProduct = product
                                        },
                                        discountedPrice = discountedPrices[product.id],
                                        stock = productStock[product.id] ?: 10
                                    )
                                }
                            }
                        }
                    }
                }
                1 -> {
                    // --- Cart View ---
                    CartViewContent(
                        cart = cart,
                        products = products,
                        totalKrishiPrice = totalKrishiPrice,
                        totalMarketPrice = totalMarketPrice,
                        totalSavings = totalSavings,
                        activeProfile = activeProfile,
                        onClearCart = { cart.clear() },
                        onPlaceOrder = { address, paymentMethod ->
                            val itemsSummary = cart.entries.joinToString(", ") { entry ->
                                val prod = products.find { it.id == entry.key }
                                "${prod?.name ?: "Unknown"} x${entry.value}"
                            }
                            viewModel.placeOrder(
                                productsJson = itemsSummary,
                                totalAmount = totalKrishiPrice,
                                discountAmount = totalSavings,
                                shippingAddress = address,
                                paymentMethod = paymentMethod
                            )
                            cart.clear()
                            activeSubSection = 2 // Go to My Orders tab
                        }
                    )
                }
                2 -> {
                    // --- My Orders Section ---
                    MyOrdersViewContent(orders = orders)
                }
            }
        }
    }

    detailedProduct?.let { product ->
        ProductDetailDialog(
            viewModel = viewModel,
            product = product,
            quantity = cart[product.id] ?: 0,
            onAdd = {
                cart[product.id] = (cart[product.id] ?: 0) + 1
            },
            onRemove = {
                val current = cart[product.id] ?: 0
                if (current > 1) {
                    cart[product.id] = current - 1
                } else {
                    cart.remove(product.id)
                }
            },
            onDismiss = {
                detailedProduct = null
            }
        )
    }
}

@Composable
fun ProductCatalogCard(
    product: ShopProduct,
    quantity: Int,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
    onCardClick: () -> Unit,
    discountedPrice: Double? = null,
    stock: Int = 10
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() }
            .testTag("product_card_${product.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Icon representation instead of image loading (resilient)
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(
                            brush = Brush.linearGradient(
                                colors = if (product.isAeroponic) {
                                    listOf(Color(0xFF00796B), Color(0xFF4DB6AC))
                                } else {
                                    listOf(Color(0xFF388E3C), Color(0xFF81C784))
                                }
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = product.icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = product.category,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (product.isAeroponic) Color(0xFF00796B) else Color(0xFF388E3C)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(product.rating.toString(), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = product.name,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (stock <= 0) "Out of Stock" else if (stock <= 10) "Only $stock Left!" else "$stock in stock",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (stock <= 10) Color(0xFFC62828) else Color(0xFF2E7D32),
                            modifier = Modifier.testTag("product_stock_${product.id}")
                        )
                    }

                    // Market Price and Krishi Direct Price (exactly 20% Cheaper)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Market: ₹${String.format(Locale.US, "%,.2f", product.marketPrice)}",
                            style = MaterialTheme.typography.bodySmall.copy(textDecoration = TextDecoration.LineThrough),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            fontSize = 11.sp
                        )

                        val activePrice = discountedPrice ?: product.krishiPrice

                        if (discountedPrice != null) {
                            Text(
                                text = "₹${String.format(Locale.US, "%,.2f", product.krishiPrice)}",
                                style = MaterialTheme.typography.bodySmall.copy(textDecoration = TextDecoration.LineThrough),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                fontSize = 11.sp
                            )
                        }

                        Text(
                            text = "₹${String.format(Locale.US, "%,.2f", activePrice)}",
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            color = if (discountedPrice != null) Color(0xFFC62828) else Color(0xFF2E7D32)
                        )
                        Box(
                            modifier = Modifier
                                .background(if (discountedPrice != null) Color(0xFFFFEBEE) else Color(0xFFE8F5E9), RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (discountedPrice != null) "PRICE DROP" else "20% OFF",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                color = if (discountedPrice != null) Color(0xFFC62828) else Color(0xFF2E7D32)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = product.description,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val activePrice = discountedPrice ?: product.krishiPrice
                Text(
                    text = "Save ₹${String.format(Locale.US, "%,.0f", product.marketPrice - activePrice)} instantly",
                    fontSize = 11.sp,
                    color = Color(0xFF2E7D32),
                    fontWeight = FontWeight.Bold
                )

                if (quantity > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconButton(
                            onClick = onRemove,
                            modifier = Modifier
                                .size(32.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                .testTag("btn_remove_${product.id}")
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                        }

                        Text(
                            text = quantity.toString(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )

                        IconButton(
                            onClick = onAdd,
                            modifier = Modifier
                                .size(32.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                                .testTag("btn_add_more_${product.id}")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                } else {
                    Button(
                        onClick = onAdd,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("btn_add_to_cart_${product.id}"),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add to Cart", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun CartViewContent(
    cart: Map<String, Int>,
    products: List<ShopProduct>,
    totalKrishiPrice: Double,
    totalMarketPrice: Double,
    totalSavings: Double,
    activeProfile: com.example.data.ProfileEntity?,
    onClearCart: () -> Unit,
    onPlaceOrder: (address: String, paymentMethod: String) -> Unit
) {
    var deliveryAddress by remember {
        mutableStateOf(activeProfile?.let { "${it.village}, ${it.district}, ${it.state}" } ?: "Umred, Nagpur, Maharashtra")
    }
    var selectedPaymentMethod by remember { mutableStateOf("Cash on Delivery") }
    var orderPlacedSuccessfully by remember { mutableStateOf(false) }

    if (cart.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.RemoveShoppingCart,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Your shopping cart is empty.",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Go to the products tab to explore aeroponic and water pipe accessories with exclusive 20% farmer discounts.",
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Cart Items Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Cart Items (${cart.values.sum()})",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TextButton(onClick = onClearCart, modifier = Modifier.testTag("clear_cart_btn")) {
                        Text("Clear All", color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            // Cart Items
            items(cart.entries.toList()) { entry ->
                val prod = products.find { it.id == entry.key } ?: return@items
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = prod.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prod.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Qty: ${entry.value} • Price: ₹${prod.krishiPrice}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = "₹${String.format(Locale.US, "%,.2f", prod.krishiPrice * entry.value)}",
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = Color(0xFF2E7D32)
                        )
                    }
                }
            }

            // Summary calculations
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Price Summary", fontWeight = FontWeight.Bold, fontSize = 14.sp)

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Market Subtotal", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("₹${String.format(Locale.US, "%,.2f", totalMarketPrice)}", fontSize = 12.sp, style = MaterialTheme.typography.bodyMedium.copy(textDecoration = TextDecoration.LineThrough))
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Farmer Special Discount (20%)", fontSize = 12.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                            Text("-₹${String.format(Locale.US, "%,.2f", totalSavings)}", fontSize = 12.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Delivery Charges", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("FREE Delivery", fontSize = 12.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Total Amount Due", fontWeight = FontWeight.Black, fontSize = 15.sp)
                            Text(
                                "₹${String.format(Locale.US, "%,.2f", totalKrishiPrice)}",
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                color = Color(0xFF2E7D32)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFE8F5E9), RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Savings, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "Congratulations! You saved ₹${String.format(Locale.US, "%,.2f", totalSavings)} on this order!",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2E7D32)
                                )
                            }
                        }
                    }
                }
            }

            // Checkout Inputs
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text("Shipping & Payment", fontWeight = FontWeight.Bold, fontSize = 14.sp)

                        OutlinedTextField(
                            value = deliveryAddress,
                            onValueChange = { deliveryAddress = it },
                            label = { Text("Delivery Address") },
                            modifier = Modifier.fillMaxWidth().testTag("checkout_address"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Text("Payment Method", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .border(
                                        width = 1.dp,
                                        color = if (selectedPaymentMethod == "Cash on Delivery") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { selectedPaymentMethod = "Cash on Delivery" }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedPaymentMethod == "Cash on Delivery",
                                    onClick = { selectedPaymentMethod = "Cash on Delivery" }
                                )
                                Text("Cash on Delivery", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .border(
                                        width = 1.dp,
                                        color = if (selectedPaymentMethod == "BHIM UPI") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { selectedPaymentMethod = "BHIM UPI" }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedPaymentMethod == "BHIM UPI",
                                    onClick = { selectedPaymentMethod = "BHIM UPI" }
                                )
                                Text("BHIM UPI", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Button(
                            onClick = {
                                onPlaceOrder(deliveryAddress, selectedPaymentMethod)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("place_order_btn"),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Icon(Icons.Default.ShoppingCartCheckout, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Confirm & Place Order", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MyOrdersViewContent(orders: List<ProductOrderEntity>) {
    if (orders.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.ReceiptLong,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "No orders found.",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "You haven't placed any orders yet. Place orders inside the cart to buy high-quality accessories locally.",
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Order History",
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            items(orders) { order ->
                val dateStr = try {
                    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)
                    sdf.format(Date(order.createdAt))
                } catch (e: Exception) {
                    "Just now"
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("order_item_card_${order.orderId}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Order #${order.orderId}",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = dateStr,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .background(
                                        color = when (order.status) {
                                            "Delivered" -> Color(0xFFE8F5E9)
                                            "Shipped" -> Color(0xFFE3F2FD)
                                            else -> Color(0xFFFFF3E0)
                                        },
                                        shape = RoundedCornerShape(6.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = order.status,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when (order.status) {
                                        "Delivered" -> Color(0xFF2E7D32)
                                        "Shipped" -> Color(0xFF1565C0)
                                        else -> Color(0xFFEF6C00)
                                    }
                                )
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))

                        Text(
                            text = "Items",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = order.productsJson,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Deliver To",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = order.shippingAddress,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Amount Paid",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "₹${String.format(Locale.US, "%,.2f", order.totalAmount)}",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.sp,
                                    color = Color(0xFF2E7D32)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocalShipping,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Guaranteed safe delivery by regional Krishi logistics in 48 hours via CoD/UPI.",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailDialog(
    viewModel: KrishiViewModel,
    product: ShopProduct,
    quantity: Int,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit
) {
    val reviews by viewModel.getReviewsForProduct(product.id).collectAsState(initial = emptyList())
    val activeProfile by viewModel.activeProfile.collectAsState()
    val discountedPrices by viewModel.discountedPrices.collectAsState()
    val productStock by viewModel.productStock.collectAsState()
    val stock = productStock[product.id] ?: 10
    val activePrice = discountedPrices[product.id] ?: product.krishiPrice

    var userRating by remember { mutableStateOf(5) }
    var userName by remember { mutableStateOf("") }
    var userComment by remember { mutableStateOf("") }

    LaunchedEffect(activeProfile) {
        if (userName.isEmpty() && activeProfile != null) {
            userName = activeProfile?.fullName ?: ""
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("product_detail_dialog_${product.id}"),
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight()
                .padding(vertical = 16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // Header Row (Category and Close Button)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (product.isAeroponic) Color(0xFFE0F2F1) else Color(0xFFE8F5E9),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = product.category,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (product.isAeroponic) Color(0xFF00796B) else Color(0xFF388E3C)
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(32.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), CircleShape)
                            .testTag("close_detail_dialog")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Hero Image/Icon Container with beautiful background gradient
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .background(
                            brush = Brush.linearGradient(
                                colors = if (product.isAeroponic) {
                                    listOf(Color(0xFF004D40), Color(0xFF00796B), Color(0xFF4DB6AC))
                                } else {
                                    listOf(Color(0xFF1B5E20), Color(0xFF388E3C), Color(0xFF81C784))
                                }
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = product.icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${product.rating} / 5.0 (Farmer Rated)",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Product Title & Stock Status
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = product.name,
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 24.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (stock <= 10) Color(0xFFFFEBEE) else Color(0xFFE8F5E9),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (stock <= 0) "Out of Stock" else if (stock <= 10) "Only $stock Left!" else "$stock in stock",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (stock <= 10) Color(0xFFC62828) else Color(0xFF2E7D32)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Detailed Description
                Text(
                    text = product.description,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Specifications Section
                Text(
                    text = "Product Specifications",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Specification Table / Items
                val specs = getProductSpecs(product)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        specs.forEach { (label, value) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = label,
                                    modifier = Modifier.weight(0.35f),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = value,
                                    modifier = Modifier.weight(0.65f),
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (label != specs.last().first) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Pricing Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    border = BorderStroke(1.dp, Color(0xFFC8E6C9))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Market Price",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "₹${String.format(Locale.US, "%,.2f", product.marketPrice)}",
                                fontSize = 13.sp,
                                style = MaterialTheme.typography.bodyMedium.copy(textDecoration = TextDecoration.LineThrough),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (activePrice < product.krishiPrice) "Special Price Drop Active!" else "KrishiMitra Direct Price (20% Off)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (activePrice < product.krishiPrice) Color(0xFFC62828) else Color(0xFF2E7D32)
                            )
                            Column(horizontalAlignment = Alignment.End) {
                                if (activePrice < product.krishiPrice) {
                                    Text(
                                        text = "₹${String.format(Locale.US, "%,.2f", product.krishiPrice)}",
                                        fontSize = 12.sp,
                                        style = MaterialTheme.typography.bodySmall.copy(textDecoration = TextDecoration.LineThrough),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                }
                                Text(
                                    text = "₹${String.format(Locale.US, "%,.2f", activePrice)}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (activePrice < product.krishiPrice) Color(0xFFC62828) else Color(0xFF1B5E20)
                                )
                            }
                        }

                        HorizontalDivider(color = Color(0xFFC8E6C9), modifier = Modifier.padding(vertical = 4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Savings,
                                    contentDescription = null,
                                    tint = Color(0xFF1B5E20),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Your Instant Saving",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1B5E20)
                                )
                            }
                            Text(
                                text = "₹${String.format(Locale.US, "%,.2f", product.marketPrice - activePrice)}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF1B5E20)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Ask AI Expert Banner
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ask_expert_card_${product.id}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.12f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.QuestionAnswer,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Need Help with Usage?",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Ask our expert AI advisor on how to set up or use this product effectively.",
                                fontSize = 10.5.sp,
                                lineHeight = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        TextButton(
                            onClick = {
                                val inquiryText = "I want to ask an expert about the specific usage guidelines of '${product.name}' in my farm. Could you explain how to set it up, safety precautions, and optimal practices to get the best yields?"
                                viewModel.submitProductInquiry(product.id, product.name, inquiryText)
                            },
                            modifier = Modifier.testTag("ask_expert_button_${product.id}"),
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Ask Expert", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(2.dp))
                                Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(12.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Price Tracking Card
                val isTracked by viewModel.isProductPriceTracked(product.id).collectAsState(initial = false)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("price_track_card_${product.id}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isTracked)
                            Color(0xFFE8F5E9).copy(alpha = 0.6f)
                        else
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (isTracked) Color(0xFF81C784) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(
                                        if (isTracked) Color(0xFFC8E6C9) else MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isTracked) Icons.Default.NotificationsActive else Icons.Default.Notifications,
                                    contentDescription = null,
                                    tint = if (isTracked) Color(0xFF2E7D32) else MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isTracked) "Price Tracker Active" else "Price Drop Tracker",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isTracked) Color(0xFF1B5E20) else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isTracked)
                                        "We'll notify you if the price drops below ₹${String.format(Locale.US, "%,.2f", product.krishiPrice)}!"
                                    else
                                        "Click Notify Me to receive simulated push notifications if this product's price drops.",
                                    fontSize = 10.5.sp,
                                    lineHeight = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    viewModel.togglePriceTracking(product.id, product.name, product.krishiPrice)
                                },
                                modifier = Modifier.testTag("price_track_button_${product.id}"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isTracked) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = if (isTracked) "Watching" else "Notify Me",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (isTracked) {
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = Color(0xFF81C784).copy(alpha = 0.3f))
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Simulate price change for testing:",
                                    fontSize = 10.5.sp,
                                    color = Color(0xFF1B5E20),
                                    fontWeight = FontWeight.Medium
                                )
                                Button(
                                    onClick = {
                                        viewModel.triggerSimulatedPriceDrop(product.id, product.name, product.krishiPrice)
                                    },
                                    modifier = Modifier
                                        .height(28.dp)
                                        .testTag("simulate_price_drop_btn_${product.id}"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFC62828),
                                        contentColor = Color.White
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                ) {
                                    Text("Simulate Drop Now", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Add to Cart / Quantity selection inside modal
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Item Quantity",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (quantity > 0) "$quantity Added" else "Not in Cart",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = if (quantity > 0) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (quantity > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            IconButton(
                                onClick = onRemove,
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                    .testTag("modal_btn_remove_${product.id}")
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(18.dp))
                            }

                            Text(
                                text = quantity.toString(),
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )

                            IconButton(
                                onClick = onAdd,
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                                    .testTag("modal_btn_add_more_${product.id}")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    } else {
                        Button(
                            onClick = onAdd,
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("modal_btn_add_to_cart_${product.id}"),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Add to Cart", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(16.dp))

                // Heading
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Farmer Reviews",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    val avgRating = if (reviews.isNotEmpty()) {
                        reviews.map { it.rating }.average()
                    } else {
                        product.rating.toDouble()
                    }
                    
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFFFB300).copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFFFFB300),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${String.format(Locale.US, "%.1f", avgRating)} (${reviews.size} Reviews)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB26A00)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Add Review Card Form
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Share Your Experience",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        // Rating Selection Stars
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Your Rating: ",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                (1..5).forEach { index ->
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "Rate $index Stars",
                                        tint = if (index <= userRating) Color(0xFFFFB300) else MaterialTheme.colorScheme.outlineVariant,
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clickable { userRating = index }
                                            .testTag("submit_rating_star_$index")
                                    )
                                }
                            }
                        }

                        // Name Text Field
                        OutlinedTextField(
                            value = userName,
                            onValueChange = { userName = it },
                            label = { Text("Your Name") },
                            placeholder = { Text("Enter your name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("submit_review_name_input"),
                            textStyle = TextStyle(fontSize = 13.sp)
                        )

                        // Comment Text Field
                        OutlinedTextField(
                            value = userComment,
                            onValueChange = { userComment = it },
                            label = { Text("Your Review") },
                            placeholder = { Text("Write your honest feedback here...") },
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth().testTag("submit_review_comment_input"),
                            textStyle = TextStyle(fontSize = 13.sp)
                        )

                        // Submit Button
                        Button(
                            onClick = {
                                if (userComment.isNotBlank()) {
                                    viewModel.submitReview(
                                        productId = product.id,
                                        farmerName = userName,
                                        rating = userRating,
                                        comment = userComment
                                    )
                                    userComment = ""
                                }
                            },
                            enabled = userComment.isNotBlank(),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .align(Alignment.End)
                                .testTag("submit_review_button")
                        ) {
                            Text("Post Review", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Reviews List
                if (reviews.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No reviews yet. Be the first to share your experience!",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        reviews.forEach { r ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("review_item_${r.id}"),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = r.farmerName,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            // Verified badge
                                            Box(
                                                modifier = Modifier
                                                    .background(Color(0xFFE8F5E9), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "Verified Farmer",
                                                    fontSize = 8.sp,
                                                    color = Color(0xFF2E7D32),
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        // Date
                                        val dateStr = android.text.format.DateFormat.format("dd MMM yyyy", r.timestamp).toString()
                                        Text(
                                            text = dateStr,
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    // Small stars row
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        (1..5).forEach { index ->
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = null,
                                                tint = if (index <= r.rating) Color(0xFFFFB300) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = r.comment,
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
        }
    }
}

fun getProductSpecs(product: ShopProduct): List<Pair<String, String>> {
    return when(product.id) {
        "aeroponic_tower_stand" -> listOf(
            "Material" to "Food-Grade, UV-stabilized ABS Plastic (BPA Free)",
            "Height" to "165 cm (5.4 feet)",
            "Base Diameter" to "45 cm (with water reservoir)",
            "Reservoir Capacity" to "30 Liters",
            "Grow Ports" to "40 vertical plant pockets",
            "Application" to "Indoor/Outdoor vertical leafy greens, strawberries & herbs",
            "Lifespan" to "10+ Years heavy agricultural use",
            "Package Includes" to "5x Modular grow sections, 1x Base Reservoir, 1x Reservoir Lid, 1x Assembly manual"
        )
        "submersible_mist_pump" -> listOf(
            "Type" to "Ultra-quiet High-Pressure Diaphragm Submersible Pump",
            "Operating Voltage" to "12V DC (Safe extra-low voltage)",
            "Max Flow Rate" to "240 Liters / Hour",
            "Max Lift Head" to "3.5 Meters",
            "Power Consumption" to "18 Watts",
            "Connector Size" to "1/2 inch outer diameter",
            "Features" to "Dry-run protection, Thermal overload auto-shutdown",
            "Package Includes" to "1x 12V DC pump, 1x DC adapter, 2x Hose barb fittings"
        )
        "misting_nozzles_12" -> listOf(
            "Material" to "Industrial Solid Brass + High-Density POM housing",
            "Orifice Diameter" to "0.3 mm (creates optimal micro-droplets)",
            "Spray Angle" to "80 degrees conical wide mist",
            "Pressure Range" to "3.0 - 15.0 Bar",
            "Anti-Drip" to "Integrated silicone anti-drip check valve",
            "Thread Size" to "10/24 UNC thread standard",
            "Package Includes" to "12x Fine mist nozzles, 12x Tee slip-lock fittings"
        )
        "hydroponic_net_pots" -> listOf(
            "Material" to "UV-Resistant Polypropylene plastic",
            "Top Outer Diameter" to "6.0 cm (2.36 inches)",
            "Top Inner Diameter" to "5.0 cm (2 inches)",
            "Height" to "5.5 cm (2.16 inches)",
            "Mesh Style" to "Slotted open mesh for unobstructed root growth",
            "Reusability" to "Highly durable, fully sterilizable and reusable",
            "Package Includes" to "50x Heavy-duty 2-inch net cups"
        )
        "liquid_nutrient_ab" -> listOf(
            "Formula" to "Professional 2-Part liquid mineral concentrate",
            "Nutrient Ratio (A)" to "NPK 4-0-3 (Calcium Nitrate & Iron EDTA enriched)",
            "Nutrient Ratio (B)" to "NPK 1-5-6 (Magnesium Sulfate & Trace Minerals enriched)",
            "pH Buffer" to "Auto-stabilizing premium pH buffers",
            "Dosage" to "2.5 ml of each per 1 Liter of water",
            "Suitability" to "Optimal for aeroponic, hydroponic, and soil-less farming",
            "Volume" to "2x 1000 ml bottles"
        )
        "flexible_hose_50" -> listOf(
            "Material" to "Double-layered PVC with polyester braided reinforcement",
            "Length" to "50 Meters (164 feet)",
            "Inner Diameter" to "12 mm (1/2 inch standard)",
            "Working Pressure" to "8 Bar (burst pressure 24 Bar)",
            "UV Shielding" to "Anti-algae light blocker inner layer",
            "Temperature Limit" to "-10°C to 65°C standard weather-proof",
            "Package Includes" to "1x 50-meter hose roll, 2x Quick-connect faucet adapters"
        )
        "drip_lateral_100" -> listOf(
            "Material" to "Virgin LLDPE agricultural grade plastic",
            "Length" to "100 Meters (328 feet)",
            "Diameter" to "16 mm standard",
            "Wall Thickness" to "1.0 mm (Class II)",
            "Operating Pressure" to "1.0 - 2.5 Bar",
            "Dripper Spacing" to "Compensated spacing (no drippers embedded, punch to install)",
            "Standard" to "ISI Certified for supreme field longevity",
            "Package Includes" to "1x 100-meter lateral pipe roll"
        )
        "digital_soil_tester" -> listOf(
            "Measurements" to "Soil pH (3.5 - 8.0), Moisture (1 - 10 levels), Light (0 - 2000 lux)",
            "Power Source" to "Battery-free solar-cell powered (Dual metallic sensors)",
            "Probe Length" to "20 cm (7.8 inches)",
            "Display" to "Analog needle pointer with high-contrast color code",
            "Calibration" to "Factory calibrated, maintenance-free",
            "Package Includes" to "1x 3-in-1 Soil Tester, 1x Soil pH chart & crop guide"
        )
        "organic_vermicompost" -> listOf(
            "Source" to "100% pure organic Eisenia fetida (Red Wigglers) castings",
            "Nutrients" to "Naturally rich in NPK, Humic acids, Auxins, and Cytokinins",
            "Microbiology" to "Enriched with beneficial soil microbes and mycorrhizae",
            "Moisture Content" to "15% - 25% (Optimized for life shelf-stability)",
            "Odour" to "Clean, earthy smell (completely odourless and indoor safe)",
            "Weight" to "10 kg eco-friendly breathable package",
            "Dosage" to "100g - 200g per plant every 3 weeks"
        )
        "seed_sowing_machine" -> listOf(
            "Material" to "Heavy-duty rustproof polycarbonate and powder-coated steel",
            "Sowing Type" to "Single-row manual precision seeder",
            "Compatible Seeds" to "Soybean, Corn, Peanut, Peas, Radish, Spinach, Beans",
            "Depth Range" to "Adjustable 2.5 cm to 5.0 cm",
            "Spacing Mechanism" to "Interchangeable internal seed wheels (6 options)",
            "Weight" to "1.2 kg lightweight ergonomic frame",
            "Package Includes" to "1x Handheld Seeder, 6x Interchangeable seed size rollers"
        )
        else -> listOf(
            "Brand" to "KrishiMitra Direct",
            "Origin" to "100% Made in India",
            "Warranty" to "1 Year Manufacturer Replacement Guarantee"
        )
    }
}
