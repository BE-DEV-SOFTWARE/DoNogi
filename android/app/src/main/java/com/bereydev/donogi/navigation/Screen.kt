package com.bereydev.donogi.navigation

import androidx.navigation.NavController
import com.bereydev.donogi.data.domain.model.Breed
import com.bereydev.donogi.data.domain.model.PetType

const val ROOT_GRAPH_ROUTE = "root_graph"
const val SIGN_GRAPH_ROUTE = "sign_graph"
const val BOTTOM_BAR_GRAPH_ROUTE = "bottom_bar_graph"
const val ADD_AD_GRAPH_ROUTE = "add_ad_graph"
const val PROFILE_GRAPH_ROUTE = "profile_graph"
const val MESSAGES_GRAPH_ROUTE = "messages_graph"

const val ROUTE_SPLASH = "splash"
const val ROUTE_MAINTENANCE = "maintenance"
const val ROUTE_UPDATE = "update"
const val ROUTE_AGREEMENTS = "agreements"

const val ROUTE_SIGN_IN = "sign_in"
const val ROUTE_SIGN_UP = "sign_up"
const val ROUTE_NICKNAME = "nickname"

const val ROUTE_ARGUMENT_PET_TYPE_VALUE = "pet_type_value"
const val ROUTE_ARGUMENT_BREED_VALUE = "breed_value"
const val ROUTE_SELECT_BREED = "select_breed/{$ROUTE_ARGUMENT_PET_TYPE_VALUE}/{$ROUTE_ARGUMENT_BREED_VALUE}"
const val ROUTE_SELECT_BREED_WITHOUT_ARGUMENT = "select_breed"
const val ROUTE_BACK_ARGUMENT_SELECTED_BREED_VALUE = "selected_breed_value"

const val ROUTE_ARGUMENT_ADVERTISEMENT_ID = "advertisement_id"
const val ROUTE_ADVERTISEMENT = "ad/{$ROUTE_ARGUMENT_ADVERTISEMENT_ID}"
const val ROUTE_ADVERTISEMENT_WITHOUT_ARGUMENT = "ad"

const val ROUTE_ARGUMENT_EDIT_ADVERTISEMENT_ID = "advertisement_id"
const val ROUTE_EDIT_ADVERTISEMENT = "edit_ad/{${ROUTE_ARGUMENT_EDIT_ADVERTISEMENT_ID}}"
const val ROUTE_EDIT_ADVERTISEMENT_WITHOUT_ARGUMENT = "edit_ad"

const val ROUTE_ARGUMENT_MAP_LATITUDE = "latitude"
const val ROUTE_ARGUMENT_MAP_LONGITUDE = "longitude"
const val ROUTE_MAP= "map/{$ROUTE_ARGUMENT_MAP_LATITUDE}/{$ROUTE_ARGUMENT_MAP_LONGITUDE}"
const val ROUTE_MAP_WITHOUT_ARGUMENT = "map"
const val ROUTE_BACK_ARGUMENT_MAP_LATITUDE = "latitude"
const val ROUTE_BACK_ARGUMENT_MAP_LONGITUDE = "longitude"

const val ROUTE_ADD_AD = "add_ad"
const val ROUTE_ADD_LAST_STEP = "add_last_step"
const val ROUTE_ADD_CONFIRM_AD = "add_confirm_ad"

const val ROUTE_PROFILE_SCREEN = "profile_screen"
const val ROUTE_PROFILE_PRIVACY_SETTINGS = "profile_privacy_settings"
const val ROUTE_PROFILE_ADVERTISEMENTS = "profile_advertisements"
const val ROUTE_PROFILE_EDIT_PROFILE = "profile_edit_profile"
const val ROUTE_DONATE = "donate"

const val ROUTE_CONVERSATIONS = "conversation_screen"
const val ROUTE_CHAT_PREFIX = "chat_screen"
const val ROUTE_CHAT_CONVERSATION_ID_SUFFIX = "{conversationId}"
const val ROUTE_CHAT_AD_ID_SUFFIX = "{adId}"
const val ROUTE_CHAT_USER_ID_SUFFIX = "{userId}"
const val ROUTE_CHAT = "$ROUTE_CHAT_PREFIX?conversationId=$ROUTE_CHAT_CONVERSATION_ID_SUFFIX&adId=$ROUTE_CHAT_AD_ID_SUFFIX&userId=$ROUTE_CHAT_USER_ID_SUFFIX"

sealed class Screen(
    val route: String
) {
    data object Splash : Screen(ROUTE_SPLASH)
    data object Maintenance : Screen(ROUTE_MAINTENANCE)
    data object Update : Screen(ROUTE_UPDATE)
    data object Agreements : Screen(ROUTE_AGREEMENTS)
    data object SignIn : Screen(ROUTE_SIGN_IN)
    data object SignUp : Screen(ROUTE_SIGN_UP)
    data object Nickname : Screen(ROUTE_NICKNAME)
    data object SelectBreed : Screen(ROUTE_SELECT_BREED) {
        fun passArgs(petType: PetType, breed: Breed): String {
            return "$ROUTE_SELECT_BREED_WITHOUT_ARGUMENT/${petType.value}/${breed.value}"
        }
    }
    data object Advertisement : Screen(ROUTE_ADVERTISEMENT) {
        fun passArgs(advertisementId: String): String {
            return "$ROUTE_ADVERTISEMENT_WITHOUT_ARGUMENT/$advertisementId"
        }
    }
    data object EditAd : Screen(ROUTE_EDIT_ADVERTISEMENT) {
        fun passArgs(advertisementId: String): String {
            return "$ROUTE_EDIT_ADVERTISEMENT_WITHOUT_ARGUMENT/$advertisementId"
        }
    }

    data object Map : Screen(ROUTE_MAP) {
        fun passArgs(latitude: Double?, longitude: Double?): String {
            return "$ROUTE_MAP_WITHOUT_ARGUMENT/$latitude/$longitude"
        }
    }
    data object Chat : Screen(ROUTE_CHAT) {
        fun passArgs(conversationId: String? = null, adId: String? = null, userId: String? = null): String {
            return when {
                conversationId != null && userId != null -> {
                    "$ROUTE_CHAT_PREFIX?conversationId=$conversationId&userId=$userId"
                }
                userId != null && adId != null -> {
                    "$ROUTE_CHAT_PREFIX?userId=$userId&adId=$adId"
                }
                else -> {
                    "$ROUTE_CHAT_PREFIX?conversationId=$conversationId&adId=$adId&userId=$userId"
                }
            }

        }
    }
    data object AddAd : Screen(ROUTE_ADD_AD)
    data object AddLastStep : Screen(ROUTE_ADD_LAST_STEP)
    data object AddConfirmAd : Screen(ROUTE_ADD_CONFIRM_AD)
    data object Profile : Screen(ROUTE_PROFILE_SCREEN)
    data object ProfilePrivacySettings : Screen(ROUTE_PROFILE_PRIVACY_SETTINGS)
    data object ProfileAdvertisements : Screen(ROUTE_PROFILE_ADVERTISEMENTS)
    data object ProfileEditProfile : Screen(ROUTE_PROFILE_EDIT_PROFILE)

    data object Donate : Screen(ROUTE_DONATE)
}

fun NavController.addBackArguments(arguments: Map<String, Any?>) : NavController{
    this.previousBackStackEntry?.savedStateHandle?.apply {
        arguments.map {(key, value) ->
            set(key, value)
        }
    }
    return this
}
