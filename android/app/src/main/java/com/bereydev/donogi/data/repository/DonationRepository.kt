package com.bereydev.donogi.data.repository

import com.bereydev.donogi.data.network.DoNogiApi
import com.bereydev.donogi.data.network.checkError
import com.bereydev.donogi.data.network.model.iap.PaymentDto
import com.bereydev.donogi.data.network.model.iap.PaymentRequest
import com.bereydev.donogi.di.AppModule
import com.bereydev.donogi.di.CoroutineDispatcherHolder
import kotlinx.coroutines.withContext
import javax.inject.Inject

class DonationRepository @Inject constructor(
    @AppModule.FullDoNogiApi private val doNogiApi: DoNogiApi,
    private val coroutineDispatcherHolder: CoroutineDispatcherHolder
) {
    suspend fun fetchPaymentInfo(
        amount: Int
    ) : PaymentDto {
        return withContext(coroutineDispatcherHolder.IO) {
            doNogiApi.fetchPaymentInfo(
                PaymentRequest(amount * AMOUNT_MULTIPLIER)
            ).checkError()
        }
    }

    private companion object {
        // e.g. 20 * 100 = 2000 = for stripe its 20.00 etc.
        const val AMOUNT_MULTIPLIER = 100
    }
}
