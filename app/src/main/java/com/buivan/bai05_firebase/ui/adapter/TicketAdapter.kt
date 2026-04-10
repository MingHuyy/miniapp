package com.buivan.bai05_firebase.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.buivan.bai05_firebase.R
import com.buivan.bai05_firebase.data.model.Ticket
import com.buivan.bai05_firebase.util.FormatUtils

class TicketAdapter : RecyclerView.Adapter<TicketAdapter.TicketViewHolder>() {

    private val items = mutableListOf<Ticket>()

    fun submitList(tickets: List<Ticket>) {
        items.clear()
        items.addAll(tickets)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TicketViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_ticket, parent, false)
        return TicketViewHolder(view)
    }

    override fun onBindViewHolder(holder: TicketViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class TicketViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textMovieName: TextView = itemView.findViewById(R.id.textTicketMovie)
        private val textTheaterName: TextView = itemView.findViewById(R.id.textTicketTheater)
        private val textShowtime: TextView = itemView.findViewById(R.id.textTicketShowtime)
        private val textSeat: TextView = itemView.findViewById(R.id.textTicketSeat)
        private val textStatus: TextView = itemView.findViewById(R.id.textTicketStatus)
        private val textPrice: TextView = itemView.findViewById(R.id.textTicketPrice)

        fun bind(ticket: Ticket) {
            textMovieName.text = ticket.movieTitle.ifBlank { "Phim: ${ticket.movieId}" }
            textTheaterName.text = "Rạp: ${ticket.theaterName.ifBlank { ticket.theaterId }}"
            textShowtime.text = "Giờ chiếu: ${FormatUtils.formatTimestamp(ticket.startTime)}"
            textSeat.text = "Ghế: ${ticket.seatNumber}"
            textStatus.text = "Trạng thái: ${ticket.status}"
            textPrice.text = "Giá vé: ${FormatUtils.formatPrice(ticket.price)}"
        }
    }
}
