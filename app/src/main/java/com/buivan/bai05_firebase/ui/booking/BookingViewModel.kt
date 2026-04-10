package com.buivan.bai05_firebase.ui.booking

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.buivan.bai05_firebase.data.model.Ticket
import com.buivan.bai05_firebase.data.repository.AuthRepository
import com.buivan.bai05_firebase.data.repository.TicketRepository
import com.buivan.bai05_firebase.ui.common.UiState
import com.google.firebase.Timestamp

class BookingViewModel(
    private val authRepository: AuthRepository,
    private val ticketRepository: TicketRepository
) : ViewModel() {

    private val _bookingState = MutableLiveData<UiState<String>>(UiState.Idle)
    val bookingState: LiveData<UiState<String>> = _bookingState

    fun createTicket(
        movieId: String,
        movieTitle: String,
        theaterId: String,
        theaterName: String,
        showtimeId: String,
        startTime: Timestamp?,
        seatNumber: String,
        price: Long
    ) {
        val user = authRepository.getCurrentUser()
        if (user == null) {
            _bookingState.value = UiState.Error("Bạn cần đăng nhập để đặt vé")
            return
        }

        _bookingState.value = UiState.Loading

        val ticket = Ticket(
            userId = user.uid,
            movieId = movieId,
            theaterId = theaterId,
            showtimeId = showtimeId,
            movieTitle = movieTitle,
            theaterName = theaterName,
            startTime = startTime,
            seatNumber = seatNumber,
            price = price,
            status = "booked",
            bookingTime = Timestamp.now()
        )

        ticketRepository.createTicket(ticket) { ticketId, error ->
            if (error != null || ticketId == null) {
                _bookingState.value = UiState.Error(error ?: "Đặt vé thất bại")
            } else {
                _bookingState.value = UiState.Success(ticketId)
            }
        }
    }
}
