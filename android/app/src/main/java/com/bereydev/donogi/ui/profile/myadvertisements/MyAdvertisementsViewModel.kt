package com.bereydev.donogi.ui.profile.myadvertisements

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bereydev.donogi.data.domain.model.AdType
import com.bereydev.donogi.data.domain.model.Advertisement
import com.bereydev.donogi.data.network.AuthException
import com.bereydev.donogi.data.repository.AdvertisementsRepository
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
class MyAdvertisementsViewModel @Inject constructor(
    private val advertisementsRepository: AdvertisementsRepository,
    private val userRepository: UserRepository,
    private val timeFormatter: TimeFormatter
): ViewModel() {

    private val _state = MutableStateFlow(MyAdvertisementsState(
        isLoading = true
    ))
    val state: StateFlow<MyAdvertisementsState> = _state.asStateFlow()

    fun onEvent(event: MyAdvertisementsEvent) {
        when (event) {
            MyAdvertisementsEvent.Init -> init()
        }
    }

    private fun init() {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isError = false,
                    isAuthError = false,
                    isLoading = true
                )
            }
            suspendRunCatching {
                _state.update { it.copy(isUserLoggedIn = userRepository.fetchUser().isUser()) }
                if(state.value.isUserLoggedIn) {
                    val result = advertisementsRepository.getMyAdvertisements().map { advertisement ->
                        advertisement.copy(
                            creationDate = timeFormatter.getReadableComponentPublishTime(
                                advertisement.creationDate.orEmpty()
                            )
                        )
                    }
                    //TODO: Should we optimalize it? (maybe mutable lists and go through result only once?)
                    val lostPetAdvertisements = result.filter { it.adType == AdType.LostMyPet }
                    val foundPetAdvertisements = result.filter { it.adType == AdType.FoundAPet }

                    _state.update {
                        it.copy(
                            lostPetAdvertisements = lostPetAdvertisements,
                            foundPetAdvertisements = foundPetAdvertisements
                        )
                    }
                }
            }.onFailure {
                if(it is AuthException) {
                    Timber.e("$it")
                    _state.update { it.copy(isAuthError = true) }
                } else {
                    Timber.e("Failed to get user advertisements: $it")
                    _state.update { it.copy(isError = true) }
                }
            }
            _state.update { it.copy(isLoading = false) }
        }
    }
}

data class MyAdvertisementsState(
    val isLoading: Boolean = false,
    val isError: Boolean = false,
    val isAuthError: Boolean = false,
    val isUserLoggedIn: Boolean = true,
    val lostPetAdvertisements: List<Advertisement> = emptyList(),
    val foundPetAdvertisements: List<Advertisement> = emptyList(),
)

sealed class MyAdvertisementsEvent {
    data object Init : MyAdvertisementsEvent()
}
