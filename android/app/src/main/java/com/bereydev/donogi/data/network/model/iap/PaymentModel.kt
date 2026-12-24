package com.bereydev.donogi.data.network.model.iap

import com.google.gson.annotations.SerializedName

data class PaymentRequest(
    val amount: Int
)

data class PaymentDto(
    val paymentIntent: String,
    val ephemeralKey: String?, // null without an account
    @SerializedName("customer")
    val customerId: String?, // null without an account
    val publishableKey: String
)
