package com.bereydev.donogi.data.domain.model

data class AdvertisementPaginationResponse(
    val hasNextPage: Boolean = false,
    val data: List<Advertisement>
)
