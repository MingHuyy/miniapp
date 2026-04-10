package com.buivan.bai05_firebase.ui.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.buivan.bai05_firebase.data.model.UserProfile
import com.buivan.bai05_firebase.data.repository.AuthRepository
import com.buivan.bai05_firebase.data.repository.UserRepository
import com.buivan.bai05_firebase.ui.common.UiState

class ProfileViewModel(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _profileState = MutableLiveData<UiState<UserProfile>>(UiState.Idle)
    val profileState: LiveData<UiState<UserProfile>> = _profileState

    fun loadProfile() {
        val user = authRepository.getCurrentUser()
        if (user == null) {
            _profileState.value = UiState.Error("Bạn chưa đăng nhập")
            return
        }

        _profileState.value = UiState.Loading
        userRepository.getUserProfile(user.uid) { profile, error ->
            if (error != null || profile == null) {
                _profileState.value = UiState.Error(error ?: "Không thể tải thông tin cá nhân")
            } else {
                _profileState.value = UiState.Success(profile)
            }
        }
    }

    fun logout() {
        authRepository.logout()
    }
}
