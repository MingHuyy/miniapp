package com.buivan.bai05_firebase.ui.splash

import androidx.lifecycle.ViewModel
import com.buivan.bai05_firebase.data.repository.AuthRepository

class SplashViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {
    fun hasLoggedInUser(): Boolean = authRepository.getCurrentUser() != null
}
