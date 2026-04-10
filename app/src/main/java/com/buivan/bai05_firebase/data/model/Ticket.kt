package com.buivan.bai05_firebase.data.model

import com.google.firebase.Timestamp

data class Ticket(
    var id: String = "",
    var userId: String = "",
    var movieId: String = "",
    var theaterId: String = "",
    var showtimeId: String = "",
    var movieTitle: String = "",
    var theaterName: String = "",
    var startTime: Timestamp? = null,
    var seatNumber: String = "",
    var price: Long = 0,
    var status: String = "booked",
    var bookingTime: Timestamp? = null
)
