package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "google_users")
data class GoogleUser(
    @PrimaryKey val email: String,
    val displayName: String,
    val photoUrl: String,
    val role: String // "SELLER" or "BUYER"
)
