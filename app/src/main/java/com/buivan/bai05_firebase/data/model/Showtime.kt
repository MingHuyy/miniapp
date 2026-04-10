package com.buivan.bai05_firebase.data.model

import com.google.firebase.Timestamp

data class Showtime(
    var id: String = "",
    var movieId: String = "",
    var theaterId: String = "",
    var roomName: String = "",
    var startTime: Timestamp? = null,
    var price: Long = 0
)
