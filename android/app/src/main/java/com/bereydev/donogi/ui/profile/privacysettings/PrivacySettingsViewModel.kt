package com.bereydev.donogi.ui.profile.privacysettings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bereydev.donogi.data.repository.ConsentRepository
import com.bereydev.donogi.data.repository.UserRepository
import com.bereydev.donogi.utils.suspendRunCatching
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PrivacySettingsViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val consentRepository: ConsentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PrivacySettingsScreenState())
    val uiState: StateFlow<PrivacySettingsScreenState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            suspendRunCatching {
                coroutineScope {
                    val isEmailOptInResult = async { consentRepository.isEmailOptIn() }
                    val isNotificationOptInResult = async { consentRepository.isNotificationsOptIn() }
                    val userResult = async { userRepository.fetchUser() }

                    val isEmailOptIn = isEmailOptInResult.await()
                    val isNotificationOptIn = isNotificationOptInResult.await()
                    val user = userResult.await()

                    _uiState.update {
                        it.copy(
                            isPushNotificationEnabled = isNotificationOptIn,
                            isEmailEnabled = isEmailOptIn,
                            isUserLoggedIn = user.isUser()
                        )
                    }
                    _uiState.update { it.copy(isLoading = false) }
                }
            }.onFailure {
                _uiState.update { it.copy(isLoading = false, isError = true) }
            }
        }
    }

    fun onEvent(event: PrivacySettingsEvent) {
        when (event) {
            is PrivacySettingsEvent.OnEmailEnabled -> handleEmailEnabledEvent(event)
            is PrivacySettingsEvent.OnPushNotificationsEnabled -> handlePushNotificationsEnabledEvent(event)
            PrivacySettingsEvent.OnDeleteAccountEvent -> handleDeleteAccountEvent()
        }
    }

    private fun handlePushNotificationsEnabledEvent(event: PrivacySettingsEvent.OnPushNotificationsEnabled) {
        viewModelScope.launch {
            consentRepository.optNotifications(event.isEnabled)
            _uiState.update { currentState ->
                currentState.copy(
                    isPushNotificationEnabled = event.isEnabled
                )
            }
        }
    }

    private fun handleEmailEnabledEvent(event: PrivacySettingsEvent.OnEmailEnabled) {
        viewModelScope.launch {
            consentRepository.optEmail(event.isEnabled)
            _uiState.update { currentState ->
                currentState.copy(
                    isEmailEnabled = event.isEnabled
                )
            }
        }
    }

    private fun handleDeleteAccountEvent() {
        viewModelScope.launch {
            suspendRunCatching {
                _uiState.update { it.copy(isLoading = true) }
                userRepository.deleteUser()
                _uiState.update { it.copy(isLoading = false, isAccountDeleted = true) }
            }.onFailure {
                _uiState.update { it.copy(isLoading = false, isError = true) }
            }
        }
    }
}

data class PrivacySettingsScreenState(
    val isPushNotificationEnabled: Boolean = false,
    val isEmailEnabled: Boolean = false,
    val isLoading: Boolean = false,
    val isError: Boolean = false,
    val isAccountDeleted: Boolean = false,
    val isUserLoggedIn: Boolean = true
)

sealed interface PrivacySettingsEvent {
    data class OnEmailEnabled(val isEnabled: Boolean) : PrivacySettingsEvent
    data class OnPushNotificationsEnabled(val isEnabled: Boolean) : PrivacySettingsEvent
    data object OnDeleteAccountEvent : PrivacySettingsEvent
}
