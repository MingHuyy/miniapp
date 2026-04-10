package com.buivan.bai05_firebase.ui.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.buivan.bai05_firebase.ui.auth.AuthViewModel
import com.buivan.bai05_firebase.ui.booking.BookingViewModel
import com.buivan.bai05_firebase.ui.home.HomeViewModel
import com.buivan.bai05_firebase.ui.movie.detail.MovieDetailViewModel
import com.buivan.bai05_firebase.ui.profile.ProfileViewModel
import com.buivan.bai05_firebase.ui.splash.SplashViewModel
import com.buivan.bai05_firebase.ui.ticket.MyTicketsViewModel
import com.buivan.bai05_firebase.util.AppContainer

object AppViewModelFactory : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(SplashViewModel::class.java) -> {
                SplashViewModel(AppContainer.authRepository) as T
            }

            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                AuthViewModel(AppContainer.authRepository, AppContainer.userRepository) as T
            }

            modelClass.isAssignableFrom(HomeViewModel::class.java) -> {
                HomeViewModel(AppContainer.movieRepository) as T
            }

            modelClass.isAssignableFrom(MovieDetailViewModel::class.java) -> {
                MovieDetailViewModel(AppContainer.movieRepository) as T
            }

            modelClass.isAssignableFrom(BookingViewModel::class.java) -> {
                BookingViewModel(AppContainer.authRepository, AppContainer.ticketRepository) as T
            }

            modelClass.isAssignableFrom(MyTicketsViewModel::class.java) -> {
                MyTicketsViewModel(AppContainer.authRepository, AppContainer.ticketRepository) as T
            }

            modelClass.isAssignableFrom(ProfileViewModel::class.java) -> {
                ProfileViewModel(AppContainer.authRepository, AppContainer.userRepository) as T
            }

            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
