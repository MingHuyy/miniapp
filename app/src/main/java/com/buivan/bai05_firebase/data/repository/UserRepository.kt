package com.buivan.bai05_firebase.data.repository

import com.buivan.bai05_firebase.data.model.UserProfile
import com.buivan.bai05_firebase.util.FirebaseRuntime
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class UserRepository {
    private fun usersRefOrNull() =
        if (!FirebaseRuntime.isInitialized) null else runCatching {
            FirebaseFirestore.getInstance().collection("users")
        }.getOrNull()

    fun saveUserProfile(uid: String, fullName: String, email: String, fcmToken: String, onResult: (String?) -> Unit) {
        val usersRef = usersRefOrNull()
        if (usersRef == null) {
            onResult(FirebaseRuntime.NOT_CONFIGURED_MESSAGE)
            return
        }

        val profile = UserProfile(
            fullName = fullName,
            email = email,
            createdAt = Timestamp.now(),
            fcmToken = fcmToken
        )

        usersRef.document(uid)
            .set(profile, SetOptions.merge())
            .addOnSuccessListener { onResult(null) }
            .addOnFailureListener { onResult(it.localizedMessage ?: "Lưu hồ sơ thất bại") }
    }

    fun getUserProfile(uid: String, onResult: (UserProfile?, String?) -> Unit) {
        val usersRef = usersRefOrNull()
        if (usersRef == null) {
            onResult(null, FirebaseRuntime.NOT_CONFIGURED_MESSAGE)
            return
        }

        usersRef.document(uid)
            .get()
            .addOnSuccessListener { snapshot ->
                onResult(snapshot.toObject(UserProfile::class.java), null)
            }
            .addOnFailureListener { onResult(null, it.localizedMessage ?: "Không thể tải hồ sơ") }
    }

    fun updateFcmToken(uid: String, token: String) {
        val usersRef = usersRefOrNull() ?: return
        usersRef.document(uid)
            .set(mapOf("fcmToken" to token), SetOptions.merge())
    }
}
