package com.bereydev.donogi.ui.common.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bereydev.donogi.BuildConfig
import com.bereydev.donogi.data.repository.MaintenanceRepository
import com.bereydev.donogi.di.CoroutineDispatcherHolder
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
class UpdateViewModel @Inject constructor(
    private val dispatcherHolder: CoroutineDispatcherHolder,
    private val maintenanceRepository: MaintenanceRepository
) : ViewModel() {

    private val _state = MutableStateFlow(UpdateState())
    val state: StateFlow<UpdateState> = _state.asStateFlow()

    private val eventChannel = Channel<UpdateViewModelEvent>()
    val events = eventChannel.receiveAsFlow()

    init {
        viewModelScope.launch {
            suspendRunCatching {
                val result = maintenanceRepository.getMaintenanceData()
                _state.update {
                    it.copy(
                        isMandatoryUpdate = checkIfUpdateRequired(result.minimalAndroidAppVersion)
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

    fun onEvent(event: UpdateEvent) {
        when (event) {
            UpdateEvent.OnSkipUpdateClick -> handleOnSkipUpdateClick()
            UpdateEvent.OnUpdateClick -> handleOnUpdateClick()
        }
    }

    private fun handleOnSkipUpdateClick() {
        viewModelScope.launch {
            withContext(dispatcherHolder.Main.immediate) {
                eventChannel.send(UpdateViewModelEvent.SkipUpdate)
            }
        }
    }

    private fun handleOnUpdateClick() {

    }

    private fun checkIfUpdateRequired(minimalAndroidAppVersion: Double): Boolean {
        val currentVersion = BuildConfig.VERSION_NAME.extractDoubleNumber()
        return currentVersion?.let {
            minimalAndroidAppVersion.toInt() != currentVersion.toInt()
        }?: false
    }
}

data class UpdateState(
    val isLoading: Boolean = false,
    val isError: Boolean = false,
    val isMandatoryUpdate: Boolean = false
)

sealed interface UpdateEvent {
    data object OnSkipUpdateClick : UpdateEvent
    data object OnUpdateClick : UpdateEvent
}

sealed interface UpdateViewModelEvent {
    data object SkipUpdate : UpdateViewModelEvent
}
