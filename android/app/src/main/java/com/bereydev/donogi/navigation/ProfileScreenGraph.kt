package com.bereydev.donogi.navigation

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Lifecycle.State.RESUMED
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.bereydev.donogi.BuildConfig
import com.bereydev.donogi.ui.donate.DonateScreen
import com.bereydev.donogi.ui.donate.DonateScreenEvent
import com.bereydev.donogi.ui.donate.DonateScreenViewModel
import com.bereydev.donogi.ui.profile.LanguageEvent
import com.bereydev.donogi.ui.profile.LanguageIntent
import com.bereydev.donogi.ui.profile.ProfileEvent
import com.bereydev.donogi.ui.profile.ProfileScreen
import com.bereydev.donogi.ui.profile.ProfileViewModel
import com.bereydev.donogi.ui.profile.editprofile.EditProfileScreen
import com.bereydev.donogi.ui.profile.editprofile.EditProfileViewModel
import com.bereydev.donogi.ui.profile.myadvertisements.MyAdvertisementsEvent
import com.bereydev.donogi.ui.profile.myadvertisements.MyAdvertisementsScreen
import com.bereydev.donogi.ui.profile.myadvertisements.MyAdvertisementsViewModel
import com.bereydev.donogi.ui.profile.privacysettings.PrivacySettingsEvent
import com.bereydev.donogi.ui.profile.privacysettings.PrivacySettingsScreen
import com.bereydev.donogi.ui.profile.privacysettings.PrivacySettingsViewModel
import com.bereydev.donogi.utils.openBrowser
import com.bereydev.donogi.utils.openEmail
import kotlinx.coroutines.flow.collectLatest

fun NavGraphBuilder.profileNavGraph(
    navController: NavHostController
) {
    navigation(
        startDestination = BottomBarScreen.Profile.route,
        route = PROFILE_GRAPH_ROUTE
    ) {
        composable(
            route = BottomBarScreen.Profile.route
        ) {
            val parentEntry = remember(it) {
                navController.getBackStackEntry(PROFILE_GRAPH_ROUTE)
            }
            val profileViewModel = hiltViewModel<ProfileViewModel>(parentEntry)

            val languageState by profileViewModel.languageState.collectAsState()
            val profileState by profileViewModel.profileState.collectAsState()

            val context = LocalContext.current

            val lifecycleOwner = LocalLifecycleOwner.current
            val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsState()

            LaunchedEffect(lifecycleState) {
                if(lifecycleState == RESUMED) {
                    profileViewModel.onEvent(ProfileEvent.Init)
                }
            }

            LaunchedEffect(profileViewModel.eventsFlow) {
                profileViewModel.eventsFlow.collectLatest { languageIntent ->
                    when (languageIntent) {
                        is LanguageIntent.OnLanguageUpdated -> {
                            val launchIntentForPackage = context.packageManager.getLaunchIntentForPackage(context.packageName)
                            val launchIntentComponent = launchIntentForPackage?.component
                            launchIntentComponent?.let {
                                val restartIntent = Intent.makeRestartActivityTask(it)
                                context.startActivity(restartIntent)
                            }
                        }
                    }
                }
            }

            ProfileScreen(
                profileState = profileState,
                languageState = languageState,
                onFollowUsClick = {
                    context.openBrowser(BuildConfig.FOLLOW_US_URL)
                },
                onAdsClick = {
                    navController.navigate(Screen.ProfileAdvertisements.route)
                },
                onContactUsClick = {
                    context.openEmail()
                },
                onEditProfileClick = {
                    navController.navigate(Screen.ProfileEditProfile.route)
                },
                onLanguageChangeClick = { language ->
                    profileViewModel.onEvent(LanguageEvent.OnLanguageSelected(language))
                },
                onPrivacyPolicyClick = {
                    context.openBrowser(BuildConfig.PRIVACY_POLICY_URL)
                },
                onPrivacySettingsClick = {
                    navController.navigate(Screen.ProfilePrivacySettings.route)
                },
                onRateUsClick = {
                    val yourPackageName: String = context.packageName
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        data = Uri.parse(
                            "https://play.google.com/store/apps/details?id=$yourPackageName")
                        setPackage("com.android.vending")
                    }
                    context.startActivity(intent)
                },
                onReportBugClick = {},
                onTermAndConditionsClick = {
                    context.openBrowser(BuildConfig.TERMS_AND_CONDITIONS_URL)
                },
                onLoginClick = {
                    navController.navigate(SIGN_GRAPH_ROUTE)
                },
                onLogoutClick = {
                    profileViewModel.onEvent(ProfileEvent.LogoutEvent)
                },
                modifier = Modifier.fillMaxSize(),
            )
        }
        composable(route = Screen.ProfilePrivacySettings.route) {
            val privacySettingsViewModel = hiltViewModel<PrivacySettingsViewModel>()
            val state by privacySettingsViewModel.uiState.collectAsState()

            PrivacySettingsScreen(
                state = state,
                onBackArrowClick = {
                    navController.popBackStack()
                },
                onEmailToggle = { isChecked ->
                    privacySettingsViewModel.onEvent(PrivacySettingsEvent.OnEmailEnabled(isChecked))
                },
                onPushNotificationsToggle = { isChecked ->
                    privacySettingsViewModel.onEvent(PrivacySettingsEvent.OnPushNotificationsEnabled(isChecked))
                },
                onDeleteAccountClick = {
                    privacySettingsViewModel.onEvent(PrivacySettingsEvent.OnDeleteAccountEvent)
                },
                onAccountDeleted = {
                    navController.navigate(BOTTOM_BAR_GRAPH_ROUTE) {
                        popUpTo(BOTTOM_BAR_GRAPH_ROUTE)
                    }
                },
                onLoginClick = {
                    // These screens load the user once: come back to the profile after the login
                    navController.popBackStack()
                    navController.navigate(SIGN_GRAPH_ROUTE)
                },
            )
        }

        composable(route = Screen.ProfileAdvertisements.route) {
            val myAdvertisementsViewModel = hiltViewModel<MyAdvertisementsViewModel>()
            val state by myAdvertisementsViewModel.state.collectAsState()

            val lifecycleOwner = LocalLifecycleOwner.current
            val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsState()

            LaunchedEffect(lifecycleState) {
                if(lifecycleState == Lifecycle.State.RESUMED) {
                    myAdvertisementsViewModel.onEvent(MyAdvertisementsEvent.Init)
                }
            }

            MyAdvertisementsScreen(
                state = state,
                onAdvertisementClick = { advertisementId ->
                    navController.navigate(Screen.Advertisement.passArgs(advertisementId))
                },
                onAddAdClick = {
                    navController.navigate(ADD_AD_GRAPH_ROUTE)
                },
                onBackButtonClick = {
                    navController.popBackStack()
                },
                onLoginClick = {
                    navController.navigate(SIGN_GRAPH_ROUTE)
                }
            )
        }

        composable(route = Screen.ProfileEditProfile.route) {
            val viewModel = hiltViewModel<EditProfileViewModel>()
            val editProfileState by viewModel.editProfileState.collectAsState()
            EditProfileScreen(
                editProfileState = editProfileState,
                onBackArrowClick = {
                    navController.popBackStack()
                },
                onLoginClick = {
                    // These screens load the user once: come back to the profile after the login
                    navController.popBackStack()
                    navController.navigate(SIGN_GRAPH_ROUTE)
                }
            )
        }
        composable(route = Screen.Donate.route) {
            val viewModel = hiltViewModel<DonateScreenViewModel>()
            val state by viewModel.state.collectAsState()
            DonateScreen(
                state = state,
                onBackArrowClick = {
                    navController.popBackStack()
                },
                onPriceEntered = { stringPrice ->
                    viewModel.onEvent(DonateScreenEvent.PriceEntered(stringPrice))
                },
                onPriceSelected = { priceUiModel ->
                    viewModel.onEvent(DonateScreenEvent.PriceSelected(priceUiModel))
                },
                onPayClick = {
                    viewModel.onEvent(DonateScreenEvent.OnPayEvent)
                },
                onPaymentCompleted = {
                    viewModel.onEvent(DonateScreenEvent.OnPaymentCompletedEvent)
                },
                onPaymentError = { error ->
                    viewModel.onEvent(DonateScreenEvent.OnPaymentFailedEvent(error))
                },
                onPaymentCancelled = {
                    viewModel.onEvent(DonateScreenEvent.OnPaymentCanceledEvent)
                }
            )
        }
    }
}
