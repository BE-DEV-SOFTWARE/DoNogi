package com.bereydev.donogi.ui.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bereydev.donogi.data.domain.model.Mocks.advertisement
import com.bereydev.donogi.data.domain.model.NotifiedAdvertisement
import com.bereydev.donogi.data.network.AuthException
import com.bereydev.donogi.data.repository.AuthRepository
import com.bereydev.donogi.data.repository.NotifiedAdsRepository
import com.bereydev.donogi.data.repository.UserRepository
import com.bereydev.donogi.utils.TimeFormatter
import com.bereydev.donogi.utils.suspendRunCatching
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val notifiedAdsRepository: NotifiedAdsRepository,
    private val timeFormatter: TimeFormatter
) : ViewModel() {

    private val _state = MutableStateFlow(NotificationsState())
    val state: StateFlow<NotificationsState> = _state.asStateFlow()

    fun onEvent(event: NotificationsEvent) {
        when (event) {
            NotificationsEvent.Init -> init()
            NotificationsEvent.Refresh -> refresh()
        }
    }

    private fun init() {
        _state.update {
            it.copy(
                isAuthError = false,
                isError = false
            )
        }
        viewModelScope.launch {
            suspendRunCatching {
                authRepository.loginAnonymousSuper()
                _state.update {
                    it.copy(
                        isUserLoggedIn = userRepository.fetchUser().isUser()
                    )
                }
                if(state.value.isUserLoggedIn) {
                    fetchData()
                }
            }.onFailure {
                if(it is AuthException) {
                    Timber.e("$it")
                    _state.update { it.copy(isAuthError = true) }
                } else {
                    Timber.e("$it")
                    _state.update { it.copy(isError = true) }
                }
            }
            _state.update {
                it.copy(
                    isRefreshing = false,
                    isLoading = false
                )
            }
        }
    }

    private fun refresh() {
        _state.update {
            it.copy(isRefreshing = true)
        }
        viewModelScope.launch {
            fetchData()
            _state.update {
                it.copy(isRefreshing = false)
            }
        }
    }

    private suspend fun fetchData() {
        _state.update {
            it.copy(
                notifications = notifiedAdsRepository.getNotifiedAdvertisements().map { notifiedAdvertisement ->
                    notifiedAdvertisement.copy(
                        advertisement = notifiedAdvertisement.advertisement.copy(
                            creationDate = timeFormatter.getReadableComponentPublishTime(
                                advertisement.creationDate.orEmpty()
                            )
                        )
                    )
                }
            )
        }
    }
}

data class NotificationsState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isError: Boolean = false,
    val isAuthError: Boolean = false,
    val isUserLoggedIn: Boolean = true,
    val notifications: List<NotifiedAdvertisement> = emptyList()
)

sealed class NotificationsEvent {
    data object Init : NotificationsEvent()
    data object Refresh : NotificationsEvent()
}
