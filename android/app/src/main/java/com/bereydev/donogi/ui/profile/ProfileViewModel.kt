package com.bereydev.donogi.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bereydev.donogi.data.repository.AuthRepository
import com.bereydev.donogi.data.repository.UserRepository
import com.bereydev.donogi.utils.suspendRunCatching
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileState(
    val isLoading: Boolean = false,
    val isUserLoggedIn: Boolean = false,
    val isError: Boolean = false,
)

sealed interface ProfileEvent {
    data object Init : ProfileEvent
    data object LogoutEvent : ProfileEvent
}

sealed interface ProfileIntent

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val languageViewModelDelegate: LanguageViewModelDelegateImpl,
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) : ViewModel(), LanuguageViewModelDelegate by languageViewModelDelegate {

    private val _profileState = MutableStateFlow(ProfileState())
    val profileState: StateFlow<ProfileState> = _profileState.asStateFlow()


    fun onEvent(event: ProfileEvent) {
        when (event) {
            is LanguageEvent.OnLanguageSelected -> {
                handleLanguageEvent(event)
            }
            ProfileEvent.Init -> init()
            ProfileEvent.LogoutEvent -> {
                logoutUser()
            }
        }
    }

    private fun init() {
        getLanguages()
        fetchUser()
    }

    private fun logoutUser() {
        viewModelScope.launch {
            authRepository.logout()
            _profileState.update { it.copy(isUserLoggedIn = false) }
        }
    }

    private fun fetchUser() {
        viewModelScope.launch {
            _profileState.update {
                it.copy(
                    isLoading = true,
                )
            }
            suspendRunCatching {
                val user = userRepository.fetchUser()
                _profileState.update {
                    it.copy(
                        isLoading = false,
                        isUserLoggedIn = user.isUser()
                    )
                }
            }.onFailure {
                _profileState.update {
                    it.copy(
                        isLoading = false,
                        isError = true
                    )
                }
            }
        }
    }
}
