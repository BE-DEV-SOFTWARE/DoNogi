package com.bereydev.donogi.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.material3.SnackbarHostState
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
import androidx.paging.compose.collectAsLazyPagingItems
import com.bereydev.donogi.data.domain.model.PetType
import com.bereydev.donogi.ui.home.HomeEvent
import com.bereydev.donogi.ui.home.HomeScreen
import com.bereydev.donogi.ui.home.HomeViewModel
import com.bereydev.donogi.ui.notifications.NotificationsEvent
import com.bereydev.donogi.ui.notifications.NotificationsScreen
import com.bereydev.donogi.ui.notifications.NotificationsViewModel
import com.google.android.gms.maps.model.LatLng

fun NavGraphBuilder.bottomBarNavGraph(
    navController: NavHostController,
    snackbarHostState: SnackbarHostState,
    closeAppCallback: () -> Unit
) {
    navigation(
        startDestination = BottomBarScreen.Home.route,
        route = BOTTOM_BAR_GRAPH_ROUTE
    ) {
        composable(
            route = BottomBarScreen.Home.route
        ) { entry ->
            val parentEntry = remember(entry) {
                navController.getBackStackEntry(BOTTOM_BAR_GRAPH_ROUTE)
            }
            val homeViewModel = hiltViewModel<HomeViewModel>(parentEntry)

            val lifecycleOwner = LocalLifecycleOwner.current
            val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsState()

            LaunchedEffect(lifecycleState) {
                if(lifecycleState == RESUMED) {
                    homeViewModel.onEvent(HomeEvent.Init)

                    val latitude = entry.savedStateHandle.remove<String?>(ROUTE_BACK_ARGUMENT_MAP_LATITUDE)
                    val longitude = entry.savedStateHandle.remove<String?>(ROUTE_BACK_ARGUMENT_MAP_LONGITUDE)
                    val breed = entry.savedStateHandle.remove<String?>(ROUTE_BACK_ARGUMENT_SELECTED_BREED_VALUE)

                    if(latitude != null && longitude != null) {
                        homeViewModel.onEvent(
                            HomeEvent.OnFilterLocationChange(LatLng(latitude.toDouble(), longitude.toDouble()))
                        )
                    }
                    if(breed != null) {
                        homeViewModel.onEvent(
                            HomeEvent.OnFilterBreedClick(breed)
                        )
                    }
                }
            }

            val state by homeViewModel.state.collectAsState()
            BackHandler {
                closeAppCallback()
            }
            HomeScreen(
                state = state,
                onEvent = homeViewModel::onEvent,
                advertisementPagingItems = homeViewModel.advertisements.collectAsLazyPagingItems(),
                onCreateAccountClick = {
                    navController.navigate(Screen.SignUp.route)
                },
                onLoginClick = {
                    navController.navigate(Screen.SignIn.route)
                },
                onAdvertisementClick = {  advertisementId ->
                    navController.navigate(Screen.Advertisement.passArgs(advertisementId))
                },
                onAddAdClick = { navController.navigate(ADD_AD_GRAPH_ROUTE) },
                onSelectPetsBreedClick = {
                    navController.navigate(
                        Screen.SelectBreed.passArgs(
                            petType = state.savedFilters.selectedPetType ?: PetType.Other,
                            breed = state.savedFilters.selectedBreed
                        )
                    )
                },
                onSelectLocationClick = {
                    navController.navigate(
                        Screen.Map.passArgs(
                            latitude = state.savedFilters.selectedLocation?.lat ?: state.userLocation?.latitude,
                            longitude = state.savedFilters.selectedLocation?.lng ?: state.userLocation?.longitude
                        )
                    )
                }
            )
        }
        composable(
            route = BottomBarScreen.Notifications.route
        ) {
            val notificationsViewModel = hiltViewModel<NotificationsViewModel>()

            val lifecycleOwner = LocalLifecycleOwner.current
            val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsState()

            LaunchedEffect(lifecycleState) {
                if(lifecycleState == RESUMED) {
                    notificationsViewModel.onEvent(NotificationsEvent.Init)
                }
            }

            val state by notificationsViewModel.state.collectAsState()

            NotificationsScreen(
                state = state,
                onEvent = notificationsViewModel::onEvent,
                onCreateAccountClick = {
                    navController.navigate(Screen.SignUp.route)
                },
                onLoginClick = {
                    navController.navigate(Screen.SignIn.route)
                },
                onNotificationClick = { notificationId ->
                    navController.navigate(Screen.Advertisement.passArgs(notificationId))
                }
            )
        }

        messagesNavGraph(navController, snackbarHostState)
        profileNavGraph(navController)
        addAdNavGraph(navController)
    }
}
