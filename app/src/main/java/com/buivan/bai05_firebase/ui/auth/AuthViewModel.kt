package com.buivan.bai05_firebase.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.buivan.bai05_firebase.data.repository.AuthRepository
import com.buivan.bai05_firebase.data.repository.UserRepository
import com.buivan.bai05_firebase.ui.common.UiState
import com.google.firebase.messaging.FirebaseMessaging

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _authState = MutableLiveData<UiState<Unit>>(UiState.Idle)
    val authState: LiveData<UiState<Unit>> = _authState

    fun login(email: String, password: String) {
        _authState.value = UiState.Loading
        authRepository.login(email, password) { user, error ->
            if (error != null || user == null) {
                _authState.value = UiState.Error(error ?: "Đăng nhập thất bại")
                return@login
            }

            FirebaseMessaging.getInstance().token
                .addOnSuccessListener { token ->
                    userRepository.updateFcmToken(user.uid, token)
                    _authState.value = UiState.Success(Unit)
                }
                .addOnFailureListener {
                    _authState.value = UiState.Success(Unit)
                }
        }
    }

    fun register(fullName: String, email: String, password: String) {
        _authState.value = UiState.Loading
        authRepository.register(email, password) { user, authError ->
            if (authError != null || user == null) {
                _authState.value = UiState.Error(authError ?: "Đăng ký thất bại")
                return@register
            }

            FirebaseMessaging.getInstance().token
                .addOnSuccessListener { token ->
                    saveUserProfile(user.uid, fullName, email, token)
                }
                .addOnFailureListener {
                    saveUserProfile(user.uid, fullName, email, "")
                }
        }
    }

    private fun saveUserProfile(uid: String, fullName: String, email: String, token: String) {
        userRepository.saveUserProfile(uid, fullName, email, token) { profileError ->
            if (profileError != null) {
                _authState.value = UiState.Error(profileError)
            } else {
                _authState.value = UiState.Success(Unit)
            }
        }
    }
}
