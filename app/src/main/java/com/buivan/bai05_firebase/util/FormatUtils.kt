package com.buivan.bai05_firebase.util

import com.google.firebase.Timestamp
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FormatUtils {
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    private val currencyFormat: NumberFormat = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"))

    fun formatTimestamp(timestamp: Timestamp?): String {
        if (timestamp == null) return "N/A"
        return dateFormat.format(Date(timestamp.seconds * 1000))
    }

    fun formatPrice(price: Long): String {
        return "${currencyFormat.format(price)} đ"
    }
}
