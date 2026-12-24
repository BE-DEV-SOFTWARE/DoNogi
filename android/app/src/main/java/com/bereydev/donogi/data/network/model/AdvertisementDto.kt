package com.bereydev.donogi.data.network.model


import com.google.gson.annotations.SerializedName

data class AdvertisementDto(
    @SerializedName("id")
    val id: String? = null,
    @SerializedName("gender")
    val gender: String? = null,
    @SerializedName("breed")
    val breed: String? = null,
    @SerializedName("petType")
    val petType: String? = null, // [ cat, dog, parrot, fish, reptile, rodent, other ]
    @SerializedName("pictures")
    val pictures: List<String>? = null,
    @SerializedName("petSize")
    val petSize: String? = null,
    @SerializedName("colors")
    val colors: List<String>? = null, // [ brown, beige, green, red, white, gray, blue, yellow, orange, black, pink ]
    @SerializedName("coordinates")
    val coordinates: CoordinatesDto,
    @SerializedName("adType")
    val adType: String? = null, // [ lostMyPet, foundAPet ]
    @SerializedName("date")
    val date: String? = null,
    @SerializedName("createdAt")
    val creationDate: String? = null,
    @SerializedName("status")
    val status: String? = null,
    @SerializedName("isVerified")
    val isVerified: Boolean? = null,
    @SerializedName("updatedAt")
    val updatedDate: String? = null,
    @SerializedName("description")
    val description: String? = null,
    @SerializedName("archived")
    val archived: Boolean? = null,
    @SerializedName("archivedDate")
    val archivedDate: String? = null,
    @SerializedName("address")
    val address: String? = null,
    @SerializedName("deletedDate")
    val deletedDate: String? = null,
    @SerializedName("author")
    val author: AuthorDto? = null
) {
    data class AuthorDto(
        @SerializedName("username")
        val username: String,
        @SerializedName("id")
        val id: String? = null
    )
}
