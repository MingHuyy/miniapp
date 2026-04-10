package com.buivan.bai05_firebase.ui.home

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.buivan.bai05_firebase.R
import com.buivan.bai05_firebase.ui.adapter.MovieAdapter
import com.buivan.bai05_firebase.ui.auth.LoginActivity
import com.buivan.bai05_firebase.ui.common.AppViewModelFactory
import com.buivan.bai05_firebase.ui.common.UiState
import com.buivan.bai05_firebase.ui.movie.detail.MovieDetailActivity
import com.buivan.bai05_firebase.ui.profile.ProfileActivity
import com.buivan.bai05_firebase.ui.ticket.MyTicketsActivity
import com.buivan.bai05_firebase.util.AppContainer

class HomeActivity : AppCompatActivity() {

    private val viewModel: HomeViewModel by viewModels { AppViewModelFactory }

    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        maybeRequestNotificationPermission()

        val recyclerMovies: RecyclerView = findViewById(R.id.recyclerMovies)
        val progressMovies: ProgressBar = findViewById(R.id.progressMovies)
        val textEmptyMovies: TextView = findViewById(R.id.textEmptyMovies)
        val buttonMyTickets: Button = findViewById(R.id.buttonMyTickets)
        val buttonProfile: Button = findViewById(R.id.buttonProfile)
        val buttonLogout: Button = findViewById(R.id.buttonLogout)

        val movieAdapter = MovieAdapter { movie ->
            val intent = Intent(this, MovieDetailActivity::class.java)
            intent.putExtra(MovieDetailActivity.EXTRA_MOVIE_ID, movie.id)
            startActivity(intent)
        }

        recyclerMovies.apply {
            adapter = movieAdapter
            layoutManager = LinearLayoutManager(this@HomeActivity)
        }

        buttonMyTickets.setOnClickListener {
            startActivity(Intent(this, MyTicketsActivity::class.java))
        }

        buttonProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        buttonLogout.setOnClickListener {
            AppContainer.authRepository.logout()
            val loginIntent = Intent(this, LoginActivity::class.java)
            loginIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(loginIntent)
            finish()
        }

        viewModel.moviesState.observe(this) { state ->
            when (state) {
                is UiState.Loading -> {
                    progressMovies.visibility = View.VISIBLE
                    textEmptyMovies.visibility = View.GONE
                }

                is UiState.Success -> {
                    progressMovies.visibility = View.GONE
                    movieAdapter.submitList(state.data)
                    textEmptyMovies.visibility = if (state.data.isEmpty()) View.VISIBLE else View.GONE
                }

                is UiState.Error -> {
                    progressMovies.visibility = View.GONE
                    textEmptyMovies.visibility = View.VISIBLE
                    textEmptyMovies.text = state.message
                    toast(state.message)
                }

                else -> Unit
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadMovies()
    }

    private fun maybeRequestNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return
        }

        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED

        if (!granted) {
            requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
