package com.kutirakone.data.model

import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class User(
    val id: String = "",
    val name: String = "",
    val imageUrl: String = "",
    val uploadsCount: Int = 0,
    val reusedWeight: String = "0kg",
    val swapsCount: Int = 0,
    val karmaPoints: Int = 0
)
