package com.bereydev.donogi.data.models

data class SearchedPlace(
    val placeId: String,
    val placeName: String
) {

    override fun toString(): String = placeName
}
