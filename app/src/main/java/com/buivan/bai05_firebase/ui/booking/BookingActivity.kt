package com.buivan.bai05_firebase.ui.booking

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.buivan.bai05_firebase.R
import com.buivan.bai05_firebase.ui.common.AppViewModelFactory
import com.buivan.bai05_firebase.ui.common.UiState
import com.buivan.bai05_firebase.ui.ticket.MyTicketsActivity
import com.buivan.bai05_firebase.util.BookingNotificationHelper
import com.buivan.bai05_firebase.util.FormatUtils
import com.buivan.bai05_firebase.util.ShowtimeReminderScheduler
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.Timestamp

class BookingActivity : AppCompatActivity() {

    private val viewModel: BookingViewModel by viewModels { AppViewModelFactory }
    private var latestSeatNumber: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking)

        val movieId = intent.getStringExtra(EXTRA_MOVIE_ID).orEmpty()
        val movieTitle = intent.getStringExtra(EXTRA_MOVIE_TITLE).orEmpty()
        val theaterId = intent.getStringExtra(EXTRA_THEATER_ID).orEmpty()
        val theaterName = intent.getStringExtra(EXTRA_THEATER_NAME).orEmpty()
        val showtimeId = intent.getStringExtra(EXTRA_SHOWTIME_ID).orEmpty()
        val showtimeSeconds = intent.getLongExtra(EXTRA_SHOWTIME_SECONDS, 0L)
        val price = intent.getLongExtra(EXTRA_PRICE, 0L)

        if (movieId.isBlank() || theaterId.isBlank() || showtimeId.isBlank()) {
            toast("Thiếu dữ liệu đặt vé")
            finish()
            return
        }

        val startTime = if (showtimeSeconds > 0L) Timestamp(showtimeSeconds, 0) else null

        val buttonBack: Button = findViewById(R.id.buttonBack)
        val textMovie: TextView = findViewById(R.id.textMovie)
        val textTheater: TextView = findViewById(R.id.textTheater)
        val textShowtime: TextView = findViewById(R.id.textShowtime)
        val textPrice: TextView = findViewById(R.id.textPrice)
        val editSeatNumber: TextInputEditText = findViewById(R.id.editSeatNumber)
        val buttonConfirmBooking: Button = findViewById(R.id.buttonConfirmBooking)
        val progressBooking: ProgressBar = findViewById(R.id.progressBooking)

        textMovie.text = "Phim: " + movieTitle
        textTheater.text = "Rạp: " + theaterName
        textShowtime.text = "Giờ chiếu: " + FormatUtils.formatTimestamp(startTime)
        textPrice.text = "Giá vé: " + FormatUtils.formatPrice(price)

        buttonBack.setOnClickListener { finish() }

        buttonConfirmBooking.setOnClickListener {
            val seatNumber = editSeatNumber.text?.toString()?.trim().orEmpty()
            if (seatNumber.isEmpty()) {
                toast("Vui lòng nhập số ghế")
                return@setOnClickListener
            }
            latestSeatNumber = seatNumber

            viewModel.createTicket(
                movieId = movieId,
                movieTitle = movieTitle,
                theaterId = theaterId,
                theaterName = theaterName,
                showtimeId = showtimeId,
                startTime = startTime,
                seatNumber = seatNumber,
                price = price
            )
        }

        viewModel.bookingState.observe(this) { state ->
            when (state) {
                is UiState.Loading -> {
                    progressBooking.visibility = View.VISIBLE
                    buttonConfirmBooking.isEnabled = false
                }

                is UiState.Success -> {
                    progressBooking.visibility = View.GONE
                    buttonConfirmBooking.isEnabled = true

                    BookingNotificationHelper.showBookingSuccessNow(
                        context = this,
                        movieTitle = movieTitle,
                        theaterName = theaterName,
                        seatNumber = latestSeatNumber.ifBlank { "N/A" }
                    )

                    val scheduled = ShowtimeReminderScheduler.scheduleShowtimeReminder(
                        context = this,
                        movieTitle = movieTitle,
                        theaterName = theaterName,
                        seatNumber = latestSeatNumber.ifBlank { "N/A" },
                        startTime = startTime
                    )

                    if (scheduled) {
                        toast("Đặt vé thành công. Đã hẹn thông báo giờ chiếu.")
                    } else {
                        toast("Đặt vé thành công")
                    }

                    startActivity(Intent(this, MyTicketsActivity::class.java))
                    finish()
                }

                is UiState.Error -> {
                    progressBooking.visibility = View.GONE
                    buttonConfirmBooking.isEnabled = true
                    toast(state.message)
                }

                else -> Unit
            }
        }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        const val EXTRA_MOVIE_ID = "extra_movie_id"
        const val EXTRA_MOVIE_TITLE = "extra_movie_title"
        const val EXTRA_THEATER_ID = "extra_theater_id"
        const val EXTRA_THEATER_NAME = "extra_theater_name"
        const val EXTRA_SHOWTIME_ID = "extra_showtime_id"
        const val EXTRA_SHOWTIME_SECONDS = "extra_showtime_seconds"
        const val EXTRA_PRICE = "extra_price"
    }
}
