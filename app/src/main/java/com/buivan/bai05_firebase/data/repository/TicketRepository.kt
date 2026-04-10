package com.buivan.bai05_firebase.data.repository

import com.buivan.bai05_firebase.data.model.Ticket
import com.buivan.bai05_firebase.util.FirebaseRuntime
import com.google.firebase.firestore.FirebaseFirestore

class TicketRepository {
    private fun firestoreOrNull() =
        if (!FirebaseRuntime.isInitialized) null else runCatching { FirebaseFirestore.getInstance() }.getOrNull()

    fun createTicket(ticket: Ticket, onResult: (String?, String?) -> Unit) {
        val firestore = firestoreOrNull()
        if (firestore == null) {
            onResult(null, FirebaseRuntime.NOT_CONFIGURED_MESSAGE)
            return
        }

        firestore.collection("tickets")
            .add(ticket)
            .addOnSuccessListener { onResult(it.id, null) }
            .addOnFailureListener { onResult(null, it.localizedMessage ?: "Đặt vé thất bại") }
    }

    fun getTicketsByUser(userId: String, onResult: (List<Ticket>, String?) -> Unit) {
        val firestore = firestoreOrNull()
        if (firestore == null) {
            onResult(emptyList(), FirebaseRuntime.NOT_CONFIGURED_MESSAGE)
            return
        }

        firestore.collection("tickets")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { snapshot ->
                val tickets = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Ticket::class.java)?.apply { id = doc.id }
                }.sortedByDescending { it.bookingTime?.seconds ?: 0 }
                onResult(tickets, null)
            }
            .addOnFailureListener { onResult(emptyList(), it.localizedMessage ?: "Không thể tải vé") }
    }
}
