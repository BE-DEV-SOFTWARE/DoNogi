package com.bereydev.donogi.data.network.model

data class AdvertisementPaginationResponseDto(
    val hasNextPage: Boolean = false,
    val data: List<AdvertisementDto>,
    val perfectMatch: List<AdvertisementDto>?
)
