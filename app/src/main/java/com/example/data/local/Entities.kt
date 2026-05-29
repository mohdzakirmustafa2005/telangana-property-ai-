package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "inquiries")
data class InquiryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val propertyId: String,
    val propertyTitle: String,
    val propertyPrice: String,
    val propertyLocation: String,
    val userName: String,
    val userPhone: String,
    val userEmail: String,
    val remarks: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_properties")
data class SavedPropertyEntity(
    @PrimaryKey val propertyId: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val role: String, // "user" or "assistant"
    val messageText: String,
    val timestamp: Long = System.currentTimeMillis()
)
