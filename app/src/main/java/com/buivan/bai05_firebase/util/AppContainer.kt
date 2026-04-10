package com.buivan.bai05_firebase.util

import com.buivan.bai05_firebase.data.repository.AuthRepository
import com.buivan.bai05_firebase.data.repository.MovieRepository
import com.buivan.bai05_firebase.data.repository.TicketRepository
import com.buivan.bai05_firebase.data.repository.UserRepository

object AppContainer {
    val authRepository: AuthRepository by lazy { AuthRepository() }
    val userRepository: UserRepository by lazy { UserRepository() }
    val movieRepository: MovieRepository by lazy { MovieRepository() }
    val ticketRepository: TicketRepository by lazy { TicketRepository() }
}
