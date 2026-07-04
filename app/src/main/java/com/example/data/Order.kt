package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val buyerEmail: String,
    val productId: Int,
    val productName: String,
    val productPrice: Double,
    val productImageUrl: String,
    val status: String, // "Pending", "Confirmed", "Shipped", "Out for Delivery", "Delivered"
    val paymentMethod: String, // "eSewa", "Khalti", "Credit Card", "Cash on Delivery"
    val paymentStatus: String, // "Paid", "Pending"
    val deliveryAddress: String,
    val riderName: String = "",
    val riderContact: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
