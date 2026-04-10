package com.buivan.bai05_firebase.data.repository

import com.buivan.bai05_firebase.data.model.Movie
import com.buivan.bai05_firebase.data.model.Showtime
import com.buivan.bai05_firebase.data.model.Theater
import com.buivan.bai05_firebase.util.FirebaseRuntime
import com.google.firebase.firestore.FirebaseFirestore

class MovieRepository {
    private fun firestoreOrNull() =
        if (!FirebaseRuntime.isInitialized) null else runCatching { FirebaseFirestore.getInstance() }.getOrNull()

    fun getMovies(onResult: (List<Movie>, String?) -> Unit) {
        val firestore = firestoreOrNull()
        if (firestore == null) {
            onResult(emptyList(), FirebaseRuntime.NOT_CONFIGURED_MESSAGE)
            return
        }

        firestore.collection("movies")
            .get()
            .addOnSuccessListener { snapshot ->
                val movies = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Movie::class.java)?.apply { id = doc.id }
                }
                onResult(movies, null)
            }
            .addOnFailureListener { onResult(emptyList(), it.localizedMessage ?: "Không thể tải danh sách phim") }
    }

    fun getMovieById(movieId: String, onResult: (Movie?, String?) -> Unit) {
        val firestore = firestoreOrNull()
        if (firestore == null) {
            onResult(null, FirebaseRuntime.NOT_CONFIGURED_MESSAGE)
            return
        }

        firestore.collection("movies").document(movieId)
            .get()
            .addOnSuccessListener { snapshot ->
                onResult(snapshot.toObject(Movie::class.java)?.apply { id = snapshot.id }, null)
            }
            .addOnFailureListener { onResult(null, it.localizedMessage ?: "Không thể tải thông tin phim") }
    }

    fun getShowtimesByMovie(movieId: String, onResult: (List<Showtime>, String?) -> Unit) {
        val firestore = firestoreOrNull()
        if (firestore == null) {
            onResult(emptyList(), FirebaseRuntime.NOT_CONFIGURED_MESSAGE)
            return
        }

        firestore.collection("showtimes")
            .whereEqualTo("movieId", movieId)
            .get()
            .addOnSuccessListener { snapshot ->
                val showtimes = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Showtime::class.java)?.apply { id = doc.id }
                }.sortedBy { it.startTime?.seconds ?: 0 }
                onResult(showtimes, null)
            }
            .addOnFailureListener { onResult(emptyList(), it.localizedMessage ?: "Không thể tải suất chiếu") }
    }

    fun getTheaters(onResult: (Map<String, Theater>, String?) -> Unit) {
        val firestore = firestoreOrNull()
        if (firestore == null) {
            onResult(emptyMap(), FirebaseRuntime.NOT_CONFIGURED_MESSAGE)
            return
        }

        firestore.collection("theaters")
            .get()
            .addOnSuccessListener { snapshot ->
                val theatersMap = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Theater::class.java)?.apply { id = doc.id }
                }.associateBy { it.id }
                onResult(theatersMap, null)
            }
            .addOnFailureListener { onResult(emptyMap(), it.localizedMessage ?: "Không thể tải rạp") }
    }

    fun getTheaterById(theaterId: String, onResult: (Theater?, String?) -> Unit) {
        val firestore = firestoreOrNull()
        if (firestore == null) {
            onResult(null, FirebaseRuntime.NOT_CONFIGURED_MESSAGE)
            return
        }

        firestore.collection("theaters").document(theaterId)
            .get()
            .addOnSuccessListener { snapshot ->
                onResult(snapshot.toObject(Theater::class.java)?.apply { id = snapshot.id }, null)
            }
            .addOnFailureListener { onResult(null, it.localizedMessage ?: "Không thể tải rạp") }
    }
}
