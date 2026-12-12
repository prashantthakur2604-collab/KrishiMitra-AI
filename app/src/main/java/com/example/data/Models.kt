package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey val id: String, // Firebase uid or dynamic local ID
    val fullName: String,
    val phone: String,
    val language: String, // "en" (English), "hi" (Hindi), "mr" (Marathi), "te" (Telugu)
    val state: String,
    val district: String,
    val village: String,
    val latitude: Double,
    val longitude: Double,
    val plan: String = "free", // "free" or "premium"
    val startedAt: Long = 0L,
    val expiresAt: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "farms")
data class FarmEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val farmName: String,
    val acreage: Double,
    val soilType: String,
    val irrigationType: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_crops")
data class UserCropEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val cropName: String,
    val sowingDate: String,
    val growthStage: String,
    val season: String,
    val acreage: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val role: String, // "user" / "assistant" / "system"
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val modelName: String = "gemini-3.5-flash",
    val usedGrounding: Boolean = false,
    val rawSearchSuggestions: String = "" // JSON or descriptive helper
)

@Entity(tableName = "alerts")
data class AlertEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val type: String, // "heat_stress", "heavy_rain", "high_winds", "disease", "price"
    val title: String,
    val message: String,
    val severity: String, // "info", "warning", "critical"
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "product_orders")
data class ProductOrderEntity(
    @PrimaryKey val orderId: String,
    val userId: String,
    val productsJson: String, // Comma separated names of products or simple JSON list of items purchased
    val totalAmount: Double,
    val discountAmount: Double,
    val shippingAddress: String,
    val paymentMethod: String,
    val status: String, // "Processing", "Shipped", "Delivered"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "product_reviews")
data class ProductReviewEntity(
    @PrimaryKey val id: String,
    val productId: String,
    val farmerName: String,
    val rating: Int, // 1 to 5
    val comment: String,
    val timestamp: Long = System.currentTimeMillis()
)

