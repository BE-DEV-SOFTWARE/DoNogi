package com.bereydev.donogi.ui.advertisement

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bereydev.donogi.data.domain.model.Advertisement
import com.bereydev.donogi.data.domain.model.User
import com.bereydev.donogi.data.repository.AdvertisementsRepository
import com.bereydev.donogi.data.repository.UserRepository
import com.bereydev.donogi.navigation.ROUTE_ARGUMENT_ADVERTISEMENT_ID
import com.bereydev.donogi.ui.advertisement.AdvertisementEvent.Init
import com.bereydev.donogi.ui.advertisement.AdvertisementEvent.OnDeleteAdvertisementClick
import com.bereydev.donogi.ui.advertisement.AdvertisementEvent.OnMarkAsFoundClick
import com.bereydev.donogi.utils.TimeFormatter
import com.bereydev.donogi.utils.suspendRunCatching
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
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

@HiltViewModel
class AdvertisementViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val userRepository: UserRepository,
    private val advertisementsRepository: AdvertisementsRepository,
    private val timeFormatter: TimeFormatter
) : ViewModel() {

    private val _state = MutableStateFlow(AdvertisementState(
        isLoading = true
    ))
    val state: StateFlow<AdvertisementState> = _state.asStateFlow()

    private val eventChannel = Channel<AdvertisementViewModelEvent>()
    val events = eventChannel.receiveAsFlow()

    private val adId: String = checkNotNull(savedStateHandle[ROUTE_ARGUMENT_ADVERTISEMENT_ID])

    fun onEvent(event: AdvertisementEvent) {
        when (event) {
            Init -> init()
            is OnMarkAsFoundClick -> handleOnMarkAsFoundClick()
            OnDeleteAdvertisementClick -> handleOnDeleteAdvertisementClick()
        }
    }

    private fun init() {
        viewModelScope.launch {
            suspendRunCatching {
                val user = userRepository.fetchUser()
                _state.update {
                    it.copy(currentUser = user)
                }
            }.onFailure {
                //TODO: What should we do when the current user fetching goes wrong?
            }
            suspendRunCatching {
                val advertisement = advertisementsRepository.getAdvertisement(adId)
                _state.update {
                    it.copy(
                        isLoading = false,
                        advertisement = advertisement.copy(
                            creationDate = timeFormatter.getReadableComponentPublishTime(advertisement.creationDate.orEmpty()),
                            date = timeFormatter.formatToHourAndMinute(advertisement.date).orEmpty()
                        )
                    )
                }
            }.onFailure { throwable ->
                Timber.e(throwable)
                _state.update {
                    it.copy(
                        isLoading = false,
                        isError = true
                    )
                }
            }
        }
    }

    private fun handleOnMarkAsFoundClick() {
        viewModelScope.launch {
            suspendRunCatching {
                advertisementsRepository.markAdvertisementFound(adId)
                withContext(Dispatchers.Main.immediate) {
                    eventChannel.send(AdvertisementViewModelEvent.AdvertisementMarkedAsFound)
                }
            }.onFailure { throwable ->
                Timber.e(throwable)
                _state.update {
                    it.copy(
                        isLoading = false,
                    )
                }
            }
        }
    }

    private fun handleOnDeleteAdvertisementClick() {
        viewModelScope.launch {
            suspendRunCatching {
                advertisementsRepository.deleteAdvertisement(adId)
                withContext(Dispatchers.Main.immediate) {
                    eventChannel.send(AdvertisementViewModelEvent.AdvertisementDeleted)
                }
            }.onFailure { throwable ->
                Timber.e(throwable)
                _state.update {
                    it.copy(
                        isLoading = false,
                    )
                }
            }
        }
    }
}

data class AdvertisementState(
    val isLoading: Boolean = false,
    val isError: Boolean = false,
    val currentUser: User? = null,
    val advertisement: Advertisement = Advertisement.empty
) {
    val isCurrentUserOwner = currentUser?.isUser() == true && currentUser.id == advertisement.author?.id
}

sealed interface AdvertisementEvent {
    data object Init: AdvertisementEvent
    data object OnMarkAsFoundClick : AdvertisementEvent
    data object OnDeleteAdvertisementClick : AdvertisementEvent
}

sealed interface AdvertisementViewModelEvent {
    data object AdvertisementMarkedAsFound: AdvertisementViewModelEvent
    data object AdvertisementDeleted: AdvertisementViewModelEvent
}
