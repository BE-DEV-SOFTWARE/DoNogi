package com.bereydev.donogi.data.network.model


import com.google.gson.annotations.SerializedName

data class NotifiedAdvertisementDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("advertisement")
    val advertisement: AdvertisementDto,
    @SerializedName("isRead")
    val isRead: Boolean
)
