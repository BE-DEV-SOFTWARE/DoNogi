package com.bereydev.donogi.data.domain.model

import java.time.LocalDate

data class AdvertisementRequest(
    val gender: Gender? = null,
    val breed: Breed? = null,
    val petType: PetType? = null,
    val petColors: List<PetColor>? = null,
    val petSize: PetSize? = null,
    val coordinates: Coordinates,
    val date: LocalDate? = null,
    val description: String? = null,
    val isResearch: Boolean = false,
    val adType: AdType? = null,
    val address: String? = null
)
