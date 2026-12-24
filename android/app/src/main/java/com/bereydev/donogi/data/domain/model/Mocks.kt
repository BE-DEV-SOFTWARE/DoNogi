package com.bereydev.donogi.data.domain.model

import android.location.Address
import com.bereydev.donogi.data.domain.model.Advertisement.Author
import java.util.Locale

object Mocks {

    val advertisement = Advertisement(
        "mockId",
        Gender.Male,
        Breed.noBreed,
        PetType.Cat,
        emptyList(),
        listOf(PetColor.Brown),
        PetSize.Medium,
        Coordinates(0.0, 0.0),
        AdType.LostMyPet,
        "2023-01-01",
        "2023-01-01",
        Status.Lost,
        true,
        "2023-01-02",
        "MockDescription",
        false,
        "2023-01-03",
        "mocked address",
        "2023-01-04",
        Author("", ""),
        false
    )

    val address = Address(Locale.ENGLISH)
}