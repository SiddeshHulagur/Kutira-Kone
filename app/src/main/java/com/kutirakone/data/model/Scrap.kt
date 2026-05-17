package com.kutirakone.data.model

import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

@IgnoreExtraProperties
data class Scrap(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val material: String = "", // Cotton, Silk, Wool, Linen
    val size: String = "",
    val scrapType: String = "Free", // Free, Swap, Paid
    val price: String = "",
    val wantedMaterial: String = "", // For Swap type
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    @get:Exclude @set:Exclude
    var distance: Double = 0.0, // Calculated locally, excluded from Firestore
    val ownerId: String = "",
    val ownerName: String = "",
    @ServerTimestamp
    val createdAt: Date? = null,
    @field:JvmField
    val isAvailable: Boolean = true
)
