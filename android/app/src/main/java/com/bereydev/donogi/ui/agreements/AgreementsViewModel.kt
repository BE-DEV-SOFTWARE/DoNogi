package com.bereydev.donogi.ui.agreements

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bereydev.donogi.di.CoroutineDispatcherHolder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class AgreementsViewModel @Inject constructor(
    private val dispatcherHolder: CoroutineDispatcherHolder,
) : ViewModel() {

    private val eventChannel = Channel<AgreementsViewModelEvent>()
    val events = eventChannel.receiveAsFlow()

    fun onEvent(event: AgreementsEvent) {
        when(event) {
            AgreementsEvent.OnAgreeClick -> handleOnAgreeClick()
        }
    }

    private fun handleOnAgreeClick() {
        viewModelScope.launch {
            withContext(dispatcherHolder.Main.immediate) {
                eventChannel.send(AgreementsViewModelEvent.OnAgreementsSaved)
            }
        }
    }
}

sealed interface AgreementsEvent {
    data object OnAgreeClick : AgreementsEvent
}

sealed interface AgreementsViewModelEvent {
    data object OnAgreementsSaved : AgreementsViewModelEvent
}
