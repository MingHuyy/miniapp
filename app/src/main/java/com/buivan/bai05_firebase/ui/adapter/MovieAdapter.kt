package com.buivan.bai05_firebase.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.buivan.bai05_firebase.R
import com.buivan.bai05_firebase.data.model.Movie
import com.bumptech.glide.Glide

class MovieAdapter(
    private val onMovieClicked: (Movie) -> Unit
) : RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {

    private val items = mutableListOf<Movie>()

    fun submitList(newItems: List<Movie>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_movie, parent, false)
        return MovieViewHolder(view)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class MovieViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val imagePoster: ImageView = itemView.findViewById(R.id.imagePoster)
        private val textTitle: TextView = itemView.findViewById(R.id.textTitle)
        private val textGenre: TextView = itemView.findViewById(R.id.textGenre)
        private val textDuration: TextView = itemView.findViewById(R.id.textDuration)
        private val buttonBook: Button = itemView.findViewById(R.id.buttonBook)

        fun bind(movie: Movie) {
            textTitle.text = movie.title
            textGenre.text = "Thể loại: ${movie.genre}"
            textDuration.text = "Thời lượng: ${movie.duration} phút"

            Glide.with(itemView.context)
                .load(movie.posterUrl)
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .into(imagePoster)

            itemView.setOnClickListener { onMovieClicked(movie) }
            buttonBook.setOnClickListener { onMovieClicked(movie) }
        }
    }
}
