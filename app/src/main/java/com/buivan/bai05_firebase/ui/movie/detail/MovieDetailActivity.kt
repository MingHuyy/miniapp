package com.buivan.bai05_firebase.ui.movie.detail

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.buivan.bai05_firebase.R
import com.buivan.bai05_firebase.data.model.Movie
import com.buivan.bai05_firebase.data.model.Showtime
import com.buivan.bai05_firebase.data.model.Theater
import com.buivan.bai05_firebase.ui.adapter.ShowtimeAdapter
import com.buivan.bai05_firebase.ui.booking.BookingActivity
import com.buivan.bai05_firebase.ui.common.AppViewModelFactory
import com.buivan.bai05_firebase.ui.common.UiState
import com.bumptech.glide.Glide

class MovieDetailActivity : AppCompatActivity() {

    private val viewModel: MovieDetailViewModel by viewModels { AppViewModelFactory }

    private var currentMovie: Movie? = null
    private var currentShowtimes: List<Showtime> = emptyList()
    private var currentTheaterMap: Map<String, Theater> = emptyMap()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_movie_detail)

        val movieId = intent.getStringExtra(EXTRA_MOVIE_ID).orEmpty()
        if (movieId.isBlank()) {
            toast("Thiếu movieId")
            finish()
            return
        }

        val buttonBack: Button = findViewById(R.id.buttonBack)
        val imagePoster: ImageView = findViewById(R.id.imagePoster)
        val textMovieTitle: TextView = findViewById(R.id.textMovieTitle)
        val textMovieGenreDuration: TextView = findViewById(R.id.textMovieGenreDuration)
        val textMovieDescription: TextView = findViewById(R.id.textMovieDescription)
        val progressShowtime: ProgressBar = findViewById(R.id.progressShowtime)
        val textEmptyShowtime: TextView = findViewById(R.id.textEmptyShowtime)
        val recyclerShowtimes: RecyclerView = findViewById(R.id.recyclerShowtimes)

        buttonBack.setOnClickListener { finish() }

        val showtimeAdapter = ShowtimeAdapter { showtime ->
            val selectedMovie = currentMovie ?: return@ShowtimeAdapter
            val theaterName = currentTheaterMap[showtime.theaterId]?.name ?: showtime.theaterId
            val bookingIntent = Intent(this, BookingActivity::class.java).apply {
                putExtra(BookingActivity.EXTRA_MOVIE_ID, selectedMovie.id)
                putExtra(BookingActivity.EXTRA_MOVIE_TITLE, selectedMovie.title)
                putExtra(BookingActivity.EXTRA_THEATER_ID, showtime.theaterId)
                putExtra(BookingActivity.EXTRA_THEATER_NAME, theaterName)
                putExtra(BookingActivity.EXTRA_SHOWTIME_ID, showtime.id)
                putExtra(BookingActivity.EXTRA_SHOWTIME_SECONDS, showtime.startTime?.seconds ?: 0L)
                putExtra(BookingActivity.EXTRA_PRICE, showtime.price)
            }
            startActivity(bookingIntent)
        }

        recyclerShowtimes.apply {
            adapter = showtimeAdapter
            layoutManager = LinearLayoutManager(this@MovieDetailActivity)
        }

        viewModel.movieState.observe(this) { state ->
            when (state) {
                is UiState.Success -> {
                    currentMovie = state.data
                    textMovieTitle.text = state.data.title
                    textMovieGenreDuration.text =
                        "Thể loại: " + state.data.genre + " | Thời lượng: " + state.data.duration + " phút"
                    textMovieDescription.text = state.data.description
                    Glide.with(this)
                        .load(state.data.posterUrl)
                        .placeholder(R.drawable.ic_launcher_background)
                        .error(R.drawable.ic_launcher_background)
                        .into(imagePoster)
                }

                is UiState.Error -> {
                    toast(state.message)
                }

                else -> Unit
            }
        }

        viewModel.theaterMap.observe(this) { theaters ->
            currentTheaterMap = theaters
            showtimeAdapter.submitData(currentShowtimes, currentTheaterMap)
        }

        viewModel.showtimeState.observe(this) { state ->
            when (state) {
                is UiState.Loading -> {
                    progressShowtime.visibility = View.VISIBLE
                    textEmptyShowtime.visibility = View.GONE
                }

                is UiState.Success -> {
                    progressShowtime.visibility = View.GONE
                    currentShowtimes = state.data
                    showtimeAdapter.submitData(currentShowtimes, currentTheaterMap)
                    textEmptyShowtime.visibility = if (state.data.isEmpty()) View.VISIBLE else View.GONE
                }

                is UiState.Error -> {
                    progressShowtime.visibility = View.GONE
                    textEmptyShowtime.visibility = View.VISIBLE
                    textEmptyShowtime.text = state.message
                    toast(state.message)
                }

                else -> Unit
            }
        }

        viewModel.loadData(movieId)
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        const val EXTRA_MOVIE_ID = "extra_movie_id"
    }
}
