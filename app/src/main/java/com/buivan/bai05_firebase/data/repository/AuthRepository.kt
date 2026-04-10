package com.buivan.bai05_firebase.data.repository

import android.util.Log
import com.buivan.bai05_firebase.util.FirebaseRuntime
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class AuthRepository {
    private val tag = "AuthRepository"

    private fun authOrNull(): FirebaseAuth? {
        if (!FirebaseRuntime.isInitialized) return null
        return runCatching { FirebaseAuth.getInstance() }.getOrNull()
    }

    fun getCurrentUser(): FirebaseUser? = authOrNull()?.currentUser

    fun register(email: String, password: String, onResult: (FirebaseUser?, String?) -> Unit) {
        val auth = authOrNull()
        if (auth == null) {
            onResult(null, FirebaseRuntime.NOT_CONFIGURED_MESSAGE)
            return
        }
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { onResult(it.user, null) }
            .addOnFailureListener { exception ->
                Log.e(tag, "register failed", exception)
                onResult(null, parseAuthError(exception))
            }
    }

    fun login(email: String, password: String, onResult: (FirebaseUser?, String?) -> Unit) {
        val auth = authOrNull()
        if (auth == null) {
            onResult(null, FirebaseRuntime.NOT_CONFIGURED_MESSAGE)
            return
        }
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { onResult(it.user, null) }
            .addOnFailureListener { exception ->
                Log.e(tag, "login failed", exception)
                onResult(null, parseAuthError(exception))
            }
    }

    fun logout() {
        authOrNull()?.signOut()
    }

    private fun parseAuthError(exception: Exception): String {
        if (exception is FirebaseNetworkException ||
            exception is UnknownHostException ||
            exception is SocketTimeoutException
        ) {
            return "Lỗi mạng tới Firebase/reCAPTCHA. Hãy kiểm tra Internet của thiết bị/emulator, tắt VPN/Proxy và thử lại."
        }

        if (exception is FirebaseAuthException) {
            return when (exception.errorCode) {
                "ERROR_INVALID_EMAIL" -> "Email không hợp lệ"
                "ERROR_EMAIL_ALREADY_IN_USE" -> "Email đã được sử dụng"
                "ERROR_WEAK_PASSWORD" -> "Mật khẩu quá yếu (tối thiểu 6 ký tự)"
                "ERROR_WRONG_PASSWORD", "ERROR_INVALID_CREDENTIAL" -> "Sai email hoặc mật khẩu"
                "ERROR_USER_NOT_FOUND" -> "Tài khoản không tồn tại"
                "ERROR_NETWORK_REQUEST_FAILED" -> "Không thể kết nối Firebase. Kiểm tra mạng và thử lại."
                else -> exception.localizedMessage ?: "Xác thực thất bại"
            }
        }

        val message = exception.localizedMessage.orEmpty()
        if (message.contains("RecaptchaAction", ignoreCase = true) ||
            message.contains("network error", ignoreCase = true)
        ) {
            return "Không lấy được token reCAPTCHA từ Firebase. Kiểm tra mạng thiết bị và cấu hình Firebase rồi thử lại."
        }

        return message.ifBlank { "Xác thực thất bại" }
    }
}
