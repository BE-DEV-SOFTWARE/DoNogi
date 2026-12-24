package com.bereydev.donogi.data.network.model

import com.google.gson.annotations.SerializedName

data class AdvertisementRequestDto(
    @SerializedName("gender")
    val gender: String? = null,
    @SerializedName("breed")
    val breed: String? = null,
    @SerializedName("petType")
    val petType: String? = null, // [ cat, dog, parrot, fish, reptile, rodent, other ]
    @SerializedName("colors")
    val colors: List<String>? = null, // [ brown, beige, green, red, white, gray, blue, yellow, orange, black, pink ]
    @SerializedName("petSize")
    val petSize: String? = null,
    @SerializedName("coordinates")
    val coordinates: CoordinatesDto? = null,
    @SerializedName("date")
    val date: String? = null,
    @SerializedName("description")
    val description: String? = null,
    @SerializedName("isResearch")
    val isResearch: Boolean = false,
    @SerializedName("adType")
    val adType: String? = null, // [ lostMyPet, foundAPet ]
    @SerializedName("address")
    val address: String? = null
)