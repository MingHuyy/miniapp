package com.buivan.bai05_firebase.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.buivan.bai05_firebase.R
import com.buivan.bai05_firebase.data.model.Showtime
import com.buivan.bai05_firebase.data.model.Theater
import com.buivan.bai05_firebase.util.FormatUtils

class ShowtimeAdapter(
    private val onBookingClicked: (Showtime) -> Unit
) : RecyclerView.Adapter<ShowtimeAdapter.ShowtimeViewHolder>() {

    private val items = mutableListOf<Showtime>()
    private var theaterMap: Map<String, Theater> = emptyMap()

    fun submitData(showtimes: List<Showtime>, theaters: Map<String, Theater>) {
        items.clear()
        items.addAll(showtimes)
        theaterMap = theaters
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ShowtimeViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_showtime, parent, false)
        return ShowtimeViewHolder(view)
    }

    override fun onBindViewHolder(holder: ShowtimeViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class ShowtimeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textTheater: TextView = itemView.findViewById(R.id.textTheaterName)
        private val textRoom: TextView = itemView.findViewById(R.id.textRoomName)
        private val textTime: TextView = itemView.findViewById(R.id.textStartTime)
        private val textPrice: TextView = itemView.findViewById(R.id.textPrice)
        private val buttonBookNow: Button = itemView.findViewById(R.id.buttonBookShowtime)

        fun bind(showtime: Showtime) {
            val theaterName = theaterMap[showtime.theaterId]?.name ?: showtime.theaterId
            textTheater.text = theaterName
            textRoom.text = "Phòng: ${showtime.roomName}"
            textTime.text = "Giờ chiếu: ${FormatUtils.formatTimestamp(showtime.startTime)}"
            textPrice.text = "Giá vé: ${FormatUtils.formatPrice(showtime.price)}"

            itemView.setOnClickListener { onBookingClicked(showtime) }
            buttonBookNow.setOnClickListener { onBookingClicked(showtime) }
        }
    }
}
