package com.bereydev.donogi.data.network.model.iap

import com.google.gson.annotations.SerializedName

data class PaymentRequest(
    val amount: Int
)

data class PaymentDto(
    val paymentIntent: String,
    val ephemeralKey: String,
    @SerializedName("customer")
    val customerId: String,
    val publishableKey: String
)
