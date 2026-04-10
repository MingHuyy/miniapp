package com.buivan.bai05_firebase.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.buivan.bai05_firebase.R

object BookingNotificationHelper {

    private const val CHANNEL_ID = "showtime_reminder_channel"

    fun showBookingSuccessNow(
        context: Context,
        movieTitle: String,
        theaterName: String,
        seatNumber: String
    ) {
        createChannelIfNeeded(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Đặt vé thành công")
            .setContentText("$movieTitle - $theaterName - Ghế $seatNumber")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), notification)
    }

    private fun createChannelIfNeeded(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            "Nhắc giờ chiếu",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Thông báo nhắc lịch suất chiếu đã đặt"
        }

        context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
    }
}
