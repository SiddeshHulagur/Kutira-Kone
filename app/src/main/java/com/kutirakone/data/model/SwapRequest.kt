package com.kutirakone.data.model

import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

@IgnoreExtraProperties
data class SwapRequest(
    val id: String = "",
    val scrapId: String = "",
    val scrapName: String = "",
    val scrapImage: String = "",
    val ownerId: String = "",
    val requesterId: String = "",
    val requesterName: String = "",
    val message: String = "",
    val offeredMaterial: String = "", // For Swap flow
    val exchangeType: String = "Free", // Free, Swap, Paid
    val status: String = "pending", // pending, accepted, rejected, completed
    @ServerTimestamp
    val createdAt: Date? = null
)
