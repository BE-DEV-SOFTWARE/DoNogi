package com.bereydev.donogi.ui.donate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bereydev.donogi.data.network.model.iap.PaymentDto
import com.bereydev.donogi.data.repository.DonationRepository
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
class DonateScreenViewModel @Inject constructor(
    private val donateRepository: DonationRepository
) : ViewModel() {

    private val _state = MutableStateFlow(DonateScreenState())
    val state: StateFlow<DonateScreenState> = _state.asStateFlow()

    fun onEvent(event: DonateScreenEvent) {
        when (event) {
            is DonateScreenEvent.PriceEntered -> {
                _state.update { oldState ->
                    oldState.copy(
                        priceUiModel = oldState.priceUiModel.copy(
                            amountFormatted = event.price
                        )
                    )
                }
            }
            is DonateScreenEvent.PriceSelected -> {
                _state.update { oldState ->
                    oldState.copy(
                        priceUiModel = event.priceUiModel
                    )
                }
            }
            DonateScreenEvent.OnPayEvent -> {
                _state.update { oldState -> oldState.copy(isLoading = true) }
                viewModelScope.launch {
                    suspendRunCatching {
                        val paymentInfo = donateRepository.fetchPaymentInfo(
                            amount = _state.value.priceUiModel.amountFormatted.toInt(),
                        )
                        _state.update { oldState ->
                            oldState.copy(
                                paymentInfo = paymentInfo,
                                isLoading = false
                            )
                        }
                    }.onFailure {
                        _state.update { oldState -> oldState.copy(isLoading = false, isError = true) }
                    }
                }
            }

            DonateScreenEvent.OnPaymentCanceledEvent -> {
                Timber.d("Payment canceled")
            }
            DonateScreenEvent.OnPaymentCompletedEvent -> {
                Timber.d("Payment completed")
            }
            is DonateScreenEvent.OnPaymentFailedEvent -> {
                Timber.d("Payment failed: ${event.error}")
                _state.update { oldState -> oldState.copy(isLoading = false, isError = true) }
            }
        }
    }
}

sealed interface DonateScreenEvent {
    data class PriceEntered(val price: String): DonateScreenEvent
    data class PriceSelected(val priceUiModel: PriceUiModel): DonateScreenEvent
    data object OnPayEvent: DonateScreenEvent
    data class OnPaymentFailedEvent(val error: Throwable) : DonateScreenEvent
    data object OnPaymentCanceledEvent: DonateScreenEvent
    data object OnPaymentCompletedEvent: DonateScreenEvent
}
data class DonateScreenState(
    val priceUiModel: PriceUiModel = PriceUiModel(),
    val selectableDonationOptions: List<PriceUiModel> = listOf(
        PriceUiModel("5"),
        PriceUiModel("10"),
        PriceUiModel("20")
    ),
    val paymentInfo: PaymentDto? = null,
    val isLoading: Boolean = false,
    val isError: Boolean = false
) {
    val isDonationEnabled = try {
        priceUiModel.amountFormatted.toInt() >= 5
    } catch(e: NumberFormatException) {
        false
    }
}

data class PriceUiModel(
    val amountFormatted: String = "20",
    val currency: CURRENCY = CURRENCY.PLN
) {
    enum class CURRENCY(val currencyString: String) {
        PLN("zł") // fixme should be a string resource
    }
}
