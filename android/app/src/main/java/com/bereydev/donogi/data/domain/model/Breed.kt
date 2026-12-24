package com.bereydev.donogi.data.domain.model

import com.bereydev.donogi.R
import com.bereydev.donogi.utils.sortedBySuspending

data class Breed(
    val value: String?,
    val petType: PetType?,
    val nameResId: Int,
    val pictureResId: Int?
) {
    companion object {
        val noBreed = Breed(
            value = "noBreed",
            petType = null,
            nameResId = R.string.no_breed,
            pictureResId = null
        )
        suspend fun getSortedSupportedDogBreeds(
            getBreedName: suspend (Int) -> String
        ): List<Breed> = listOf(noBreed) +
                supportedDogBreeds.drop(1).sortedBySuspending { getBreedName(it.nameResId) }

        val supportedDogBreeds = listOf(
            noBreed,
            Breed(
                value = "dogAustralianShepherd",
                petType = PetType.Dog,
                nameResId = R.string.dog_australian_shepherd,
                pictureResId = R.drawable.dog_australian_shepherd
            ),

            Breed(
                value = "dogBeagle",
                petType = PetType.Dog,
                nameResId = R.string.dog_beagle,
                pictureResId = R.drawable.dog_beagle
            ),

            Breed(
                value = "dogBoxer",
                petType = PetType.Dog,
                nameResId = R.string.dog_boxer,
                pictureResId = R.drawable.dog_boxer
            ),

            Breed(
                value = "dogBulldog",
                petType = PetType.Dog,
                nameResId = R.string.dog_bulldog,
                pictureResId = R.drawable.dog_bulldog
            ),

            Breed(
                value = "dogChihuahua",
                petType = PetType.Dog,
                nameResId = R.string.dog_chihuahua,
                pictureResId = R.drawable.dog_chihuahua
            ),

            Breed(
                value = "dogCorgi",
                petType = PetType.Dog,
                nameResId = R.string.dog_corgi,
                pictureResId = R.drawable.dog_corgi
            ),

            Breed(
                value = "dogDachshund",
                petType = PetType.Dog,
                nameResId = R.string.dog_dachshund,
                pictureResId = R.drawable.dog_dachshund
            ),

            Breed(
                value = "dogDoberman",
                petType = PetType.Dog,
                nameResId = R.string.dog_doberman,
                pictureResId = R.drawable.dog_doberman
            ),

            Breed(
                value = "dogGermanShepherd",
                petType = PetType.Dog,
                nameResId = R.string.dog_german_shepherd,
                pictureResId = R.drawable.dog_german_shepherd
            ),

            Breed(
                value = "dogGermanWirehairedPointer",
                petType = PetType.Dog,
                nameResId = R.string.dog_german_wirehaired_pointer,
                pictureResId = R.drawable.dog_german_wirehaired_pointer
            ),

            Breed(
                value = "dogGoldenPoodle",
                petType = PetType.Dog,
                nameResId = R.string.dog_golden_poodle,
                pictureResId = R.drawable.dog_golden_poodle
            ),

            Breed(
                value = "dogGoldenRetriever",
                petType = PetType.Dog,
                nameResId = R.string.dog_golden_retriever,
                pictureResId = R.drawable.dog_golden_retriever
            ),

            Breed(
                value = "dogHusky",
                petType = PetType.Dog,
                nameResId = R.string.dog_husky,
                pictureResId = R.drawable.dog_husky
            ),

            Breed(
                value = "dogLabrador",
                petType = PetType.Dog,
                nameResId = R.string.dog_labrador,
                pictureResId = R.drawable.dog_labrador
            ),

            Breed(
                value = "dogPug",
                petType = PetType.Dog,
                nameResId = R.string.dog_pug,
                pictureResId = R.drawable.dog_pug
            ),

            Breed(
                value = "dogRottweiler",
                petType = PetType.Dog,
                nameResId = R.string.dog_rottweiler,
                pictureResId = R.drawable.dog_rottweiler
            ),

            Breed(
                value = "dogShihTzu",
                petType = PetType.Dog,
                nameResId = R.string.dog_shih_tzu,
                pictureResId = R.drawable.dog_shih_tzu
            ),

            Breed(
                value = "dogSpaniel",
                petType = PetType.Dog,
                nameResId = R.string.dog_spaniel,
                pictureResId = R.drawable.dog_spaniel
            ),

            Breed(
                value = "dogYork",
                petType = PetType.Dog,
                nameResId = R.string.dog_york,
                pictureResId = R.drawable.dog_york
            ),

            Breed(
                value = "dogPoodle",
                petType = PetType.Dog,
                nameResId = R.string.dog_poodle,
                pictureResId = R.drawable.dog_poodle
            )
        )

        suspend fun getSortedSupportedCatBreeds(
            getBreedName: suspend (Int) -> String
        ): List<Breed> = listOf(noBreed) +
                supportedCatBreeds.drop(1).sortedBySuspending { getBreedName(it.nameResId) }

        val supportedCatBreeds = listOf(
            noBreed,
            Breed(
                value = "catAbyssinian",
                petType = PetType.Cat,
                nameResId = R.string.cat_abyssinian,
                pictureResId = R.drawable.cat_abyssinian
            ),

            Breed(
                value = "catAmericanShorthair",
                petType = PetType.Cat,
                nameResId = R.string.cat_american_shorthair,
                pictureResId = R.drawable.cat_american_shorthair
            ),

            Breed(
                value = "catBengal",
                petType = PetType.Cat,
                nameResId = R.string.cat_bengal,
                pictureResId = R.drawable.cat_bengal
            ),

            Breed(
                value = "catBritishShorthair",
                petType = PetType.Cat,
                nameResId = R.string.cat_british_shorthair,
                pictureResId = R.drawable.cat_british_shorthair
            ),

            Breed(
                value = "catCornishRex",
                petType = PetType.Cat,
                nameResId = R.string.cat_cornish_rex,
                pictureResId = R.drawable.cat_cornish_rex
            ),

            Breed(
                value = "catExoticShorthair",
                petType = PetType.Cat,
                nameResId = R.string.cat_exotic_shorthair,
                pictureResId = R.drawable.cat_exotic_shorthair
            ),

            Breed(
                value = "catMaineCoon",
                petType = PetType.Cat,
                nameResId = R.string.cat_maine_coon,
                pictureResId = R.drawable.cat_main_coon
            ),

            Breed(
                value = "catPersian",
                petType = PetType.Cat,
                nameResId = R.string.cat_persian,
                pictureResId = R.drawable.cat_persian
            ),

            Breed(
                value = "catRagdoll",
                petType = PetType.Cat,
                nameResId = R.string.cat_ragdoll,
                pictureResId = R.drawable.cat_ragdoll
            ),

            Breed(
                value = "catRussianBlue",
                petType = PetType.Cat,
                nameResId = R.string.cat_russian_blue,
                pictureResId = R.drawable.cat_russian_blue
            ),

            Breed(
                value = "catScottishFold",
                petType = PetType.Cat,
                nameResId = R.string.cat_scottish_fold,
                pictureResId = R.drawable.cat_scottish_fold
            ),

            Breed(
                value = "catSelkirkRex",
                petType = PetType.Cat,
                nameResId = R.string.cat_selkirk_rex,
                pictureResId = R.drawable.cat_selkirk_rex
            ),

            Breed(
                value = "catSiamese",
                petType = PetType.Cat,
                nameResId = R.string.cat_siamese,
                pictureResId = R.drawable.cat_siamese
            ),

            Breed(
                value = "catSphynx",
                petType = PetType.Cat,
                nameResId = R.string.cat_sphynx,
                pictureResId = R.drawable.cat_sphynx
            ),

            Breed(
                value = "catTurkishAngora",
                petType = PetType.Cat,
                nameResId = R.string.cat_turkish_angora,
                pictureResId = R.drawable.cat_turkish_angora
            )
        )
    }
}
