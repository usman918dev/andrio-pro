package com.example.androidtemplate.model

import com.google.firebase.firestore.DocumentId

data class DisasterReport(
    @DocumentId
    val id: String = "",
    val userId: String = "",
    val disasterType: String = "",
    val description: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val timestamp: Long = 0L
)
