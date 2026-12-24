package com.bereydev.donogi.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bereydev.donogi.data.domain.mapper.toDomain
import com.bereydev.donogi.data.repository.AuthRepository
import com.bereydev.donogi.data.repository.UserRepository
import com.bereydev.donogi.di.CoroutineDispatcherHolder
import com.bereydev.donogi.utils.suspendRunCatching
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject

data class ProfileState(
    val isLoading: Boolean = false,
    val isUserLoggedIn: Boolean = false,
    val isError: Boolean = false,
)

sealed interface ProfileEvent {
    data object Init : ProfileEvent
    data object UserLoggedIn : ProfileEvent
    data object LogoutEvent : ProfileEvent
}

sealed interface ProfileIntent {
    data object UserLoggedOut : ProfileIntent
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val languageViewModelDelegate: LanguageViewModelDelegateImpl,
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository,
    private val dispatcherHolder: CoroutineDispatcherHolder
) : ViewModel(), LanuguageViewModelDelegate by languageViewModelDelegate {

    private val _profileState = MutableStateFlow(ProfileState())
    val profileState: StateFlow<ProfileState> = _profileState.asStateFlow()

    private val eventChannel = Channel<ProfileIntent>(Channel.BUFFERED)
    val profileEventsFlow = eventChannel.receiveAsFlow()

    fun onEvent(event: ProfileEvent) {
        when (event) {
            is LanguageEvent.OnLanguageSelected -> {
                handleLanguageEvent(event)
            }
            ProfileEvent.Init -> init()
            ProfileEvent.UserLoggedIn -> {
                _profileState.update {
                    it.copy(
                        isUserLoggedIn = true
                    )
                }
            }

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
            suspendRunCatching {
                _profileState.update {
                    it.copy(
                        isLoading = true,
                    )
                }
                val anonymousUser = authRepository.logout()
                _profileState.update {
                    it.copy(
                        isLoading = false,
                        isUserLoggedIn = anonymousUser.user.toDomain().isUser()
                    )
                }
                withContext(dispatcherHolder.Main.immediate) {
                    eventChannel.send(ProfileIntent.UserLoggedOut)
                }
            }.onFailure {
                _profileState.update {
                    it.copy(
                        isLoading = false,
                        isError = true
                    )
                }
                Timber.e(it, "Error logging out")
                withContext(dispatcherHolder.Main.immediate) {
                    eventChannel.send(ProfileIntent.UserLoggedOut)
                }
            }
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
