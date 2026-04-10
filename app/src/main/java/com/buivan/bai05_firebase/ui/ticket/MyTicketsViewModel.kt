package com.buivan.bai05_firebase.ui.ticket

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.buivan.bai05_firebase.data.model.Ticket
import com.buivan.bai05_firebase.data.repository.AuthRepository
import com.buivan.bai05_firebase.data.repository.TicketRepository
import com.buivan.bai05_firebase.ui.common.UiState

class MyTicketsViewModel(
    private val authRepository: AuthRepository,
    private val ticketRepository: TicketRepository
) : ViewModel() {

    private val _ticketState = MutableLiveData<UiState<List<Ticket>>>(UiState.Idle)
    val ticketState: LiveData<UiState<List<Ticket>>> = _ticketState

    fun loadTickets() {
        val user = authRepository.getCurrentUser()
        if (user == null) {
            _ticketState.value = UiState.Error("Bạn chưa đăng nhập")
            return
        }

        _ticketState.value = UiState.Loading
        ticketRepository.getTicketsByUser(user.uid) { tickets, error ->
            if (error != null) {
                _ticketState.value = UiState.Error(error)
            } else {
                _ticketState.value = UiState.Success(tickets)
            }
        }
    }
}
