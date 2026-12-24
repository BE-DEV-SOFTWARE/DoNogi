package com.bereydev.donogi.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bereydev.donogi.BuildConfig
import com.bereydev.donogi.data.repository.MaintenanceRepository
import com.bereydev.donogi.data.repository.UserRepository
import com.bereydev.donogi.di.CoroutineDispatcherHolder
import com.bereydev.donogi.ui.splash.SplashViewModelEvent.LaunchApp
import com.bereydev.donogi.ui.splash.SplashViewModelEvent.OpenAgreements
import com.bereydev.donogi.ui.splash.SplashViewModelEvent.TurnOnMaintenanceMode
import com.bereydev.donogi.ui.splash.SplashViewModelEvent.UpdateNeeded
import com.bereydev.donogi.utils.extractDoubleNumber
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

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val dispatcherHolder: CoroutineDispatcherHolder,
    private val maintenanceRepository: MaintenanceRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SplashState())
    val state: StateFlow<SplashState> = _state.asStateFlow()

    private val eventChannel = Channel<SplashViewModelEvent>()
    val events = eventChannel.receiveAsFlow()

    fun onEvent(event: SplashEvent) {
        when(event) {
            SplashEvent.Init -> init()
        }
    }

    private fun init() {
        viewModelScope.launch {
            suspendRunCatching {
                val result = maintenanceRepository.getMaintenanceData()
                if(result.maintenanceInProgress) {
                    withContext(dispatcherHolder.Main.immediate) {
                        eventChannel.send(TurnOnMaintenanceMode)
                    }
                } else if(checkIfUpdateAvailable(result.minimalAndroidAppVersion)) {
                    withContext(dispatcherHolder.Main.immediate) {
                        eventChannel.send(UpdateNeeded)
                    }
                }
            }.onFailure { throwable ->
                Timber.e(throwable)
                _state.update {
                    it.copy(
                        isError = true
                    )
                }
            }
            suspendRunCatching {
                userRepository.fetchUser()
                withContext(dispatcherHolder.Main.immediate) {
                    eventChannel.send(LaunchApp)
                }
            }.onFailure {
                withContext(dispatcherHolder.Main.immediate) {
                    eventChannel.send(OpenAgreements)
                }
            }
        }
    }

    private fun checkIfUpdateAvailable(minimalAndroidAppVersion: Double): Boolean {
        val currentVersion = BuildConfig.VERSION_NAME.extractDoubleNumber()
        return currentVersion?.let {
            minimalAndroidAppVersion > currentVersion
        }?: false
    }
}

data class SplashState(
    val isError: Boolean = false
)

sealed interface SplashEvent {
    data object Init : SplashEvent
}

sealed interface SplashViewModelEvent {
    data object UpdateNeeded : SplashViewModelEvent
    data object TurnOnMaintenanceMode : SplashViewModelEvent
    data object LaunchApp : SplashViewModelEvent
    data object OpenAgreements : SplashViewModelEvent
}
