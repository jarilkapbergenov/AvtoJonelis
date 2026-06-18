package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bus_routes")
data class BusRoute(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val number: String,
    val routeFrom: String,
    val routeTo: String,
    val stops: String, // Comma separated list, e.g. "Vokzal, Bozor, Shifoxona"
    val coordinates: String, // Semicolon separated Lat,Lng, e.g. "42.460,59.610;42.465,59.605"
    val timeInterval: String = "10-12 daqiqa",
    val price: String = "2000 so'm"
)

@Entity(tableName = "chat_history")
data class ChatHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val message: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)
