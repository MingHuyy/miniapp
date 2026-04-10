package com.buivan.bai05_firebase.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.buivan.bai05_firebase.service.ShowtimeReminderReceiver
import com.google.firebase.Timestamp

object ShowtimeReminderScheduler {

    fun scheduleShowtimeReminder(
        context: Context,
        movieTitle: String,
        theaterName: String,
        seatNumber: String,
        startTime: Timestamp?
    ): Boolean {
        if (startTime == null) return false

        val showtimeMillis = startTime.seconds * 1000
        val now = System.currentTimeMillis()

        // If showtime already passed, still trigger shortly so user can see reminder in demo.
        val triggerAtMillis = if (showtimeMillis <= now) now + 10_000 else showtimeMillis

        val title = "Đến giờ chiếu: $movieTitle"
        val body = "Rạp $theaterName - Ghế $seatNumber - ${FormatUtils.formatTimestamp(startTime)}"

        val requestCode = (movieTitle + theaterName + seatNumber + showtimeMillis).hashCode()
        val alarmIntent = Intent(context, ShowtimeReminderReceiver::class.java).apply {
            putExtra(ShowtimeReminderReceiver.EXTRA_TITLE, title)
            putExtra(ShowtimeReminderReceiver.EXTRA_BODY, body)
            putExtra(ShowtimeReminderReceiver.EXTRA_NOTIFICATION_ID, requestCode)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            alarmIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        } else {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }

        return true
    }
}
