package com.bereydev.donogi.navigation

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle.State.RESUMED
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.bereydev.donogi.ui.add.AddAdEvent
import com.bereydev.donogi.ui.add.AddAdScreen
import com.bereydev.donogi.ui.add.AddAdViewModel
import com.bereydev.donogi.ui.add.pages.confirmad.ConfirmAdScreen
import com.bereydev.donogi.ui.add.pages.laststep.LastStepScreen
import com.google.android.gms.maps.model.LatLng

fun NavGraphBuilder.addAdNavGraph(
    navController: NavHostController
) {
    navigation(
        startDestination = Screen.AddAd.route,
        route = ADD_AD_GRAPH_ROUTE
    ) {
        composable(
            route = Screen.AddAd.route
        ) { entry ->
            val parentEntry = remember(entry) {
                navController.getBackStackEntry(ADD_AD_GRAPH_ROUTE)
            }
            val addAdViewModel = hiltViewModel<AddAdViewModel>(parentEntry)


            val lifecycleOwner = LocalLifecycleOwner.current
            val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsState()

            LaunchedEffect(lifecycleState) {
                if (lifecycleState == RESUMED) {
                    val latitude = entry.savedStateHandle.remove<String>(ROUTE_BACK_ARGUMENT_MAP_LATITUDE)
                    val longitude = entry.savedStateHandle.remove<String>(ROUTE_BACK_ARGUMENT_MAP_LONGITUDE)
                    val breed = entry.savedStateHandle.remove<String?>(ROUTE_BACK_ARGUMENT_SELECTED_BREED_VALUE)

                    if(latitude != null && longitude != null) {
                        addAdViewModel.onEvent(AddAdEvent.OnSelectedLocationChange(
                            LatLng(latitude.toDouble(), longitude.toDouble()))
                        )
                    }
                    if(breed != null) {
                        addAdViewModel.onEvent(
                            AddAdEvent.OnBreedSelect(breed)
                        )
                    }
                }
            }

            val state by addAdViewModel.state.collectAsState()
            AddAdScreen(
                state = state,
                onEvent = addAdViewModel::onEvent,
                onBackArrowClick = { navController.popBackStack() },
                onCloseClick = {
                    navController.navigate(BOTTOM_BAR_GRAPH_ROUTE) {
                        popUpTo(BOTTOM_BAR_GRAPH_ROUTE)
                    }
                },
                onContinueClick = {
                    if(state.isUserLoggedIn) {
                        navController.navigate(Screen.AddConfirmAd.route)
                    } else {
                        navController.navigate(SIGN_GRAPH_ROUTE)
                    }
                },
                onBreedClick = {
                    navController.navigate(route = Screen.SelectBreed.passArgs(state.petType, state.breed))
                },
                onMapClick = {
                    navController.navigate(
                        route = Screen.Map.passArgs(
                            state.coordinates?.lat ?: state.userLocation?.latitude,
                            state.coordinates?.lng ?: state.userLocation?.longitude
                        )
                    )
                }
            )
        }
        composable(route = Screen.AddLastStep.route) {
            val parentEntry = remember(it) {
                navController.getBackStackEntry(ADD_AD_GRAPH_ROUTE)
            }
            val addAdViewModel = hiltViewModel<AddAdViewModel>(parentEntry)
            val state by addAdViewModel.state.collectAsState()
            LastStepScreen(
                state = state,
                onEvent = addAdViewModel::onEvent,
                onBackClick = { navController.popBackStack() },
                onCloseClick = {
                    navController.navigate(BOTTOM_BAR_GRAPH_ROUTE) {
                        popUpTo(BOTTOM_BAR_GRAPH_ROUTE)
                    }
                },
                onContinueFacebookClick = { navController.navigate(Screen.Nickname.route) },
                onContinueGoogleClick = { navController.navigate(Screen.Nickname.route) },
                onContinueEmailClick = { navController.navigate(Screen.SignIn.route) },
                onSignUpClick = { navController.navigate(Screen.SignUp.route) }
            )
        }
        composable(route = Screen.AddConfirmAd.route) { entry ->
            val parentEntry = remember(entry) {
                navController.getBackStackEntry(ADD_AD_GRAPH_ROUTE)
            }
            val addAdViewModel = hiltViewModel<AddAdViewModel>(parentEntry)

            val lifecycleOwner = LocalLifecycleOwner.current
            val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsState()

            LaunchedEffect(lifecycleState) {
                if (lifecycleState == RESUMED) {
                    val latitude = entry.savedStateHandle.remove<String>(ROUTE_BACK_ARGUMENT_MAP_LATITUDE)
                    val longitude = entry.savedStateHandle.remove<String>(ROUTE_BACK_ARGUMENT_MAP_LONGITUDE)
                    val breed = entry.savedStateHandle.remove<String?>(ROUTE_BACK_ARGUMENT_SELECTED_BREED_VALUE)

                    if(latitude != null && longitude != null) {
                        addAdViewModel.onEvent(AddAdEvent.OnSelectedLocationChange(
                            LatLng(latitude.toDouble(), longitude.toDouble()))
                        )
                    }
                    if(breed != null) {
                        addAdViewModel.onEvent(
                            AddAdEvent.OnBreedSelect(breed)
                        )
                    }
                }
            }

            val state by addAdViewModel.state.collectAsState()
            ConfirmAdScreen(
                state = state,
                onEvent = addAdViewModel::onEvent,
                onBackArrowClick = { navController.popBackStack() },
                onBreedClick = {
                    navController.navigate(route = Screen.SelectBreed.passArgs(state.petType, state.breed))
                },
                onMapClick = {
                    navController.navigate(
                        route = Screen.Map.passArgs(
                            state.coordinates?.lat ?: state.userLocation?.latitude,
                            state.coordinates?.lng ?: state.userLocation?.longitude
                        )
                    )
                },
                onAdPosted = {
                    navController.navigate(BOTTOM_BAR_GRAPH_ROUTE) {
                        popUpTo(BOTTOM_BAR_GRAPH_ROUTE)
                    }
                }
            )
        }
    }
}
