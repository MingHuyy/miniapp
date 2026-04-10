package com.buivan.bai05_firebase.data.model

import com.google.firebase.Timestamp

data class UserProfile(
    var fullName: String = "",
    var email: String = "",
    var phone: String = "",
    var avatarUrl: String = "",
    var role: String = "customer",
    var createdAt: Timestamp? = null,
    var fcmToken: String = ""
)
