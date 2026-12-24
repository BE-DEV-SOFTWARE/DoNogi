package com.bereydev.donogi.data.domain.model

import androidx.compose.ui.graphics.Color
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.home.uiModels.AdvertisementItem
import com.bereydev.donogi.ui.theme.DoNogiColor

data class Advertisement(
    val id: String,
    val gender: Gender,
    val breed: Breed?,
    val petType: PetType, // [ cat, dog, parrot, fish, reptile, rodent, other ]
    val pictures: List<String> = emptyList(),
    val petColors: List<PetColor>?, // [ brown, beige, green, red, white, gray, blue, yellow, orange, black, pink ]
    val petSize: PetSize,
    val coordinates: Coordinates,
    val adType: AdType, // [ lostMyPet, foundAPet ]
    val date: String,
    val creationDate: String?,
    val status: Status,
    val isVerified: Boolean,
    val updatedDate: String?,
    val description: String,
    val archived: Boolean,
    val archivedDate: String?,
    val address: String?,
    val deletedDate: String?,
    val author: Author?,
    val isPerfectMatch: Boolean
): AdvertisementItem {
    data class Author(
        val username: String,
        val id: String?
    )

    companion object {
        val empty = Advertisement(
            id = "",
            gender = Gender.Unknown,
            breed = null,
            petType = PetType.Other,
            pictures = emptyList(),
            petColors = null,
            petSize = PetSize.Medium,
            coordinates = Coordinates(0.0, 0.0),
            adType = AdType.LostMyPet,
            date = "",
            creationDate = null,
            status = Status.Lost,
            isVerified = false,
            updatedDate = null,
            description = "",
            archived = false,
            archivedDate = null,
            address = null,
            deletedDate = null,
            author = Author("", ""),
            isPerfectMatch = false
        )
    }
}

enum class Gender(val value: String, val stringResId: Int) {
    Male("male", R.string.male),
    Female("female", R.string.female),
    Unknown("unknown", R.string.any_gender)
}

enum class PetType(val value: String, val stringResId: Int) {
    Cat("cat", R.string.cat),
    Dog("dog", R.string.dog),
    Parrot("parrot", R.string.parrot),
    Fish("fish", R.string.other),
    Reptile("reptile", R.string.other),
    Rodent("rodent", R.string.other),
    Other("other", R.string.other)
}

enum class PetSize(val value: String, val stringResId: Int) {
    Small("small", R.string.small),
    Medium("medium", R.string.medium),
    Big("big", R.string.big)
}

enum class PetColor(val value: String, val colorValue: Color, val stringResId: Int) {
    Brown("brown", DoNogiColor.Brown, R.string.brown),
    Beige("beige", DoNogiColor.Beige, R.string.beige),
    Green("green", DoNogiColor.Green, R.string.green),
    Red("red", DoNogiColor.Red, R.string.red),
    White("white", Color.White, R.string.white),
    Gray("gray", DoNogiColor.Gray, R.string.gray),
    Blue("blue", DoNogiColor.Blue, R.string.blue),
    Yellow("yellow", DoNogiColor.Yellow, R.string.yellow),
    Orange("orange", DoNogiColor.Orange, R.string.orange),
    Black("black", Color.Black, R.string.black),
    Pink("pink", DoNogiColor.Pink, R.string.pink)
}

enum class AdType(val value: String) {
    LostMyPet("lostMyPet"),
    FoundAPet("foundAPet")
}

enum class Status(val value: String) {
    Lost("lost"),
    Found("found")
}
