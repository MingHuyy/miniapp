package com.buivan.bai05_firebase.data.model

data class Movie(
    var id: String = "",
    var title: String = "",
    var genre: String = "",
    var duration: Int = 0,
    var description: String = "",
    var posterUrl: String = "",
    var status: String = ""
)
