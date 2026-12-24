package com.bereydev.donogi.data.network.model


import com.google.gson.annotations.SerializedName

data class CoordinatesDto(
    @SerializedName("lat")
    val lat: Double,
    @SerializedName("lng")
    val lng: Double
)