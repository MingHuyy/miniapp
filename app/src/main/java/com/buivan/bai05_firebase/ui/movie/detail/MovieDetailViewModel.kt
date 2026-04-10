package com.buivan.bai05_firebase.ui.movie.detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.buivan.bai05_firebase.data.model.Movie
import com.buivan.bai05_firebase.data.model.Showtime
import com.buivan.bai05_firebase.data.model.Theater
import com.buivan.bai05_firebase.data.repository.MovieRepository
import com.buivan.bai05_firebase.ui.common.UiState

class MovieDetailViewModel(
    private val movieRepository: MovieRepository
) : ViewModel() {

    private val _movieState = MutableLiveData<UiState<Movie>>(UiState.Idle)
    val movieState: LiveData<UiState<Movie>> = _movieState

    private val _showtimeState = MutableLiveData<UiState<List<Showtime>>>(UiState.Idle)
    val showtimeState: LiveData<UiState<List<Showtime>>> = _showtimeState

    private val _theaterMap = MutableLiveData<Map<String, Theater>>(emptyMap())
    val theaterMap: LiveData<Map<String, Theater>> = _theaterMap

    fun loadData(movieId: String) {
        loadMovie(movieId)
        loadTheatersAndShowtimes(movieId)
    }

    private fun loadMovie(movieId: String) {
        _movieState.value = UiState.Loading
        movieRepository.getMovieById(movieId) { movie, error ->
            if (error != null || movie == null) {
                _movieState.value = UiState.Error(error ?: "Không tìm thấy phim")
            } else {
                _movieState.value = UiState.Success(movie)
            }
        }
    }

    private fun loadTheatersAndShowtimes(movieId: String) {
        _showtimeState.value = UiState.Loading
        movieRepository.getTheaters { theaters, theaterError ->
            if (theaterError == null) {
                _theaterMap.value = theaters
            }
            movieRepository.getShowtimesByMovie(movieId) { showtimes, error ->
                if (error != null) {
                    _showtimeState.value = UiState.Error(error)
                } else {
                    _showtimeState.value = UiState.Success(showtimes)
                }
            }
        }
    }
}
