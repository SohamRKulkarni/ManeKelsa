package com.example.manekelsa.model

import com.google.firebase.Timestamp

data class Worker(
    val id: String = "",
    val name: String = "",
    val phone: String = "",
    val skillType: String = "",
    val area: String = "",
    val dailyRate: Int = 0,
    val photoUrl: String = "",
    val isAvailableToday: Boolean = false,
    val thumbsUp: Int = 0,
    val createdAt: Timestamp? = null
)
