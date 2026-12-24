package com.bereydev.donogi.data.domain.model

import android.location.Address

data class Filters(
    val selectedAdType: AdType,
    val selectedGender: String?,
    val selectedSize: String?,
    val selectedColors: List<PetColor>,
    val selectedPetType: PetType?,
    val selectedBreed: Breed = Breed.noBreed,
    val selectedLocation: Coordinates?,
    val selectedAddress: Address?
) {
    companion object {
        fun default() = Filters(
            selectedAdType = AdType.FoundAPet,
            selectedGender = null,
            selectedSize = null,
            selectedColors = emptyList(),
            selectedPetType = null,
            selectedBreed = Breed.noBreed,
            selectedLocation = null,
            selectedAddress = null
        )
    }
}
