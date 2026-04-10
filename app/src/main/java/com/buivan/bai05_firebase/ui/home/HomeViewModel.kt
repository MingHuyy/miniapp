package com.buivan.bai05_firebase.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.buivan.bai05_firebase.data.model.Movie
import com.buivan.bai05_firebase.data.repository.MovieRepository
import com.buivan.bai05_firebase.ui.common.UiState

class HomeViewModel(
    private val movieRepository: MovieRepository
) : ViewModel() {

    private val _moviesState = MutableLiveData<UiState<List<Movie>>>(UiState.Idle)
    val moviesState: LiveData<UiState<List<Movie>>> = _moviesState

    fun loadMovies() {
        _moviesState.value = UiState.Loading
        movieRepository.getMovies { movies, error ->
            if (error != null) {
                _moviesState.value = UiState.Error(error)
            } else {
                _moviesState.value = UiState.Success(movies)
            }
        }
    }
}
