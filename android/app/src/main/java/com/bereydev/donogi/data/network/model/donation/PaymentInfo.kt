package com.bereydev.donogi.data.network.model.donation

import com.google.gson.annotations.SerializedName

data class CustomerDto(
    @SerializedName("id")
    val id: String
)
data class StripeKeyDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("secret")
    val secret: String
)

data class StripePaymentIntent(
    @SerializedName("id")
    val id: String,
    @SerializedName("client_secret")
    val clientSecret: String
)