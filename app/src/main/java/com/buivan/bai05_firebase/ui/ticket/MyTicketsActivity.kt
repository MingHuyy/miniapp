package com.buivan.bai05_firebase.ui.ticket

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.buivan.bai05_firebase.R
import com.buivan.bai05_firebase.ui.adapter.TicketAdapter
import com.buivan.bai05_firebase.ui.common.AppViewModelFactory
import com.buivan.bai05_firebase.ui.common.UiState

class MyTicketsActivity : AppCompatActivity() {

    private val viewModel: MyTicketsViewModel by viewModels { AppViewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_tickets)

        val buttonBack: Button = findViewById(R.id.buttonBack)
        val recyclerTickets: RecyclerView = findViewById(R.id.recyclerTickets)
        val progressTickets: ProgressBar = findViewById(R.id.progressTickets)
        val textEmptyTickets: TextView = findViewById(R.id.textEmptyTickets)

        buttonBack.setOnClickListener { finish() }

        val ticketAdapter = TicketAdapter()
        recyclerTickets.apply {
            layoutManager = LinearLayoutManager(this@MyTicketsActivity)
            adapter = ticketAdapter
        }

        viewModel.ticketState.observe(this) { state ->
            when (state) {
                is UiState.Loading -> {
                    progressTickets.visibility = View.VISIBLE
                    textEmptyTickets.visibility = View.GONE
                }

                is UiState.Success -> {
                    progressTickets.visibility = View.GONE
                    ticketAdapter.submitList(state.data)
                    textEmptyTickets.visibility = if (state.data.isEmpty()) View.VISIBLE else View.GONE
                }

                is UiState.Error -> {
                    progressTickets.visibility = View.GONE
                    textEmptyTickets.visibility = View.VISIBLE
                    textEmptyTickets.text = state.message
                    toast(state.message)
                }

                else -> Unit
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadTickets()
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
