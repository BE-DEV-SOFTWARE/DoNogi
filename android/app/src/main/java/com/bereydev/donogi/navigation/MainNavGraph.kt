package com.bereydev.donogi.navigation

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat.finishAffinity
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Lifecycle.State.RESUMED
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.bereydev.donogi.BuildConfig
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.advertisement.AdvertisementEvent
import com.bereydev.donogi.ui.advertisement.AdvertisementScreen
import com.bereydev.donogi.ui.advertisement.AdvertisementViewModel
import com.bereydev.donogi.ui.advertisement.AdvertisementViewModelEvent
import com.bereydev.donogi.ui.advertisement.EditAdEvent
import com.bereydev.donogi.ui.advertisement.EditAdScreen
import com.bereydev.donogi.ui.advertisement.EditAdvertisementViewModel
import com.bereydev.donogi.ui.advertisement.EditAdvertisementViewModelEvent
import com.bereydev.donogi.ui.agreements.AgreementsScreen
import com.bereydev.donogi.ui.agreements.AgreementsViewModel
import com.bereydev.donogi.ui.agreements.AgreementsViewModelEvent.OnAgreementsSaved
import com.bereydev.donogi.ui.common.components.AnimatedTransitionDialog
import com.bereydev.donogi.ui.common.screens.MaintenanceScreen
import com.bereydev.donogi.ui.common.screens.UpdateScreen
import com.bereydev.donogi.ui.common.screens.UpdateViewModel
import com.bereydev.donogi.ui.common.screens.UpdateViewModelEvent
import com.bereydev.donogi.ui.common.screens.breed.SelectBreedScreen
import com.bereydev.donogi.ui.common.screens.breed.SelectBreedViewModel
import com.bereydev.donogi.ui.common.screens.map.MapScreen
import com.bereydev.donogi.ui.common.screens.map.MapViewModel
import com.bereydev.donogi.ui.common.screens.map.MapViewModelEvent
import com.bereydev.donogi.ui.splash.SplashEvent
import com.bereydev.donogi.ui.splash.SplashScreen
import com.bereydev.donogi.ui.splash.SplashViewModel
import com.bereydev.donogi.ui.splash.SplashViewModelEvent
import com.bereydev.donogi.utils.findActivity
import com.bereydev.donogi.utils.openBrowser
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@SuppressLint("CoroutineCreationDuringComposition", "UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun MainNavGraph(
    navController: NavHostController,
    closeAppCallback: () -> Unit,
    snackbarHostState: SnackbarHostState
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        route = ROOT_GRAPH_ROUTE
    ) {
        composable(route = Screen.Splash.route) {
            val splashViewModel = hiltViewModel<SplashViewModel>()
            val splashState by splashViewModel.state.collectAsState()

            val lifecycleOwner = LocalLifecycleOwner.current
            val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsState()

            LaunchedEffect(lifecycleState) {
                if(lifecycleState == RESUMED) {
                    splashViewModel.onEvent(SplashEvent.Init)
                }
            }

            LaunchedEffect(key1 = splashViewModel.events) {
                splashViewModel.events.onEach { event ->
                    when (event) {
                        SplashViewModelEvent.UpdateNeeded -> {
                            navController.navigate(ROUTE_UPDATE) {
                                launchSingleTop = true
                                popUpTo(ROUTE_MAINTENANCE) { inclusive = true }
                            }
                        }
                        SplashViewModelEvent.TurnOnMaintenanceMode -> {
                            navController.navigate(ROUTE_MAINTENANCE) {
                                launchSingleTop = true
                                popUpTo(ROUTE_MAINTENANCE) { inclusive = true }
                            }
                        }
                        SplashViewModelEvent.LaunchApp -> {
                            navController.navigate(ROUTE_HOME) {
                                popUpTo(Screen.Splash.route)
                                launchSingleTop = true
                            }
                        }
                        SplashViewModelEvent.OpenAgreements -> {
                            navController.navigate(Screen.Agreements.route) {
                                popUpTo(Screen.Splash.route)
                                launchSingleTop = true
                            }
                        }
                    }
                }.launchIn(CoroutineScope(Dispatchers.Main.immediate))
            }

            SplashScreen(
                state = splashState
            )
        }

        signUpNavGraph(navController, snackbarHostState)
        bottomBarNavGraph(navController, snackbarHostState, closeAppCallback)

        composable(route = Screen.Agreements.route) {
            
            val agreementsViewModel = hiltViewModel<AgreementsViewModel>()

            LaunchedEffect(key1 = agreementsViewModel.events) {
                agreementsViewModel.events.onEach { event ->
                    when (event) {
                        OnAgreementsSaved -> {
                            navController.navigate(ROUTE_HOME) {
                                popUpTo(Screen.Agreements.route)
                                launchSingleTop = true
                            }
                        }
                    }
                }.launchIn(CoroutineScope(Dispatchers.Main.immediate))
            }

            val context = LocalContext.current

            AgreementsScreen(
                onEvent = agreementsViewModel::onEvent,
                onTermsAndConditionsClick = {
                    context.openBrowser(BuildConfig.TERMS_AND_CONDITIONS_URL)
                },
                onPrivacyPolicyClick = {
                    context.openBrowser(BuildConfig.PRIVACY_POLICY_URL)
                },
                onRejectClick = {
                    finishAffinity(context.findActivity())
                }
            )
        }

        composable(route = Screen.SelectBreed.route) {

            val selectBreedViewModel = hiltViewModel<SelectBreedViewModel>()
            val selectBreedState by selectBreedViewModel.state.collectAsState()

            SelectBreedScreen(
                state = selectBreedState,
                onEvent = selectBreedViewModel::onEvent,
                onBackClick = { navController.popBackStack() },
                onBreedSaveClick = { breed ->
                    navController.addBackArguments(
                        mapOf(
                            Pair(ROUTE_BACK_ARGUMENT_SELECTED_BREED_VALUE, breed.value),
                        )
                    ).popBackStack()
                }
            )
        }

        composable(route = Screen.Advertisement.route) {
            val advertisementViewModel = hiltViewModel<AdvertisementViewModel>()

            var showAdMarkedAsFoundDialog by remember { mutableStateOf(false) }
            val coroutineScope = rememberCoroutineScope()

            LaunchedEffect(key1 = advertisementViewModel.events) {
                advertisementViewModel.events.onEach { event ->
                    when (event) {
                        AdvertisementViewModelEvent.AdvertisementMarkedAsFound -> {
                            showAdMarkedAsFoundDialog = true
                        }
                        AdvertisementViewModelEvent.AdvertisementDeleted -> {
                            navController.popBackStack()
                        }
                    }
                }.launchIn(CoroutineScope(Dispatchers.Main.immediate))
            }

            val lifecycleOwner = LocalLifecycleOwner.current
            val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsState()

            LaunchedEffect(lifecycleState) {
                if(lifecycleState == Lifecycle.State.RESUMED) {
                    advertisementViewModel.onEvent(AdvertisementEvent.Init)
                }
            }

            val state by advertisementViewModel.state.collectAsState()
            AdvertisementScreen(
                state = state,
                onEvent = advertisementViewModel::onEvent ,
                onBackButtonClick = { navController.popBackStack() },
                onEditClick = { advertisementId ->
                    navController.navigate(Screen.EditAd.passArgs(advertisementId))
                },
                onShareClick = { },
                onReportClick = { },
                onSendMessageClick = {
                    // create an empty conversation
                    // and navigate to chat screen
                    val currentUserId = state.currentUser?.id.orEmpty()
                    navController.navigate(
                        Screen.Chat.passArgs(
                            adId = it,
                            userId = currentUserId
                        )
                    ) {
                        var isPreviousScreenChat = false
                        val currentBackStack = navController.currentBackStack.value
                        for (i in currentBackStack.lastIndex downTo 0) {
                            if (currentBackStack[i].destination.route == Screen.Advertisement.route && i > 0) {
                                if (currentBackStack[i - 1].destination.route == Screen.Chat.route) {
                                    isPreviousScreenChat = true
                                }
                            }
                        }
                        if (isPreviousScreenChat) {
                            popUpTo(Screen.Chat.route) { inclusive = true }
                        }
                    }
                }
            )

            if(showAdMarkedAsFoundDialog) {
                AnimatedTransitionDialog(
                    onDismissRequest = {},
                    onAnimationEnterFinish = {
                        coroutineScope.launch {
                            delay(500)
                            navController.popBackStack()
                        }
                    }
                ) {
                    Row {
                        Icon(
                            modifier = Modifier.size(80.dp),
                            painter = painterResource(id = R.drawable.check_regular),
                            contentDescription = null,
                            tint = Color.Unspecified
                        )
                    }
                }
            }
        }

        composable(route = Screen.EditAd.route) { entry ->
            val editAdvertisementViewModel = hiltViewModel<EditAdvertisementViewModel>()
            val latitude = entry.savedStateHandle.get<String?>(ROUTE_BACK_ARGUMENT_MAP_LATITUDE)
            val longitude = entry.savedStateHandle.get<String?>(ROUTE_BACK_ARGUMENT_MAP_LONGITUDE)
            val breed = entry.savedStateHandle.get<String?>(ROUTE_BACK_ARGUMENT_SELECTED_BREED_VALUE)
            if(latitude != null && longitude != null) {
                editAdvertisementViewModel.onEvent(
                    EditAdEvent.OnSelectedLocationChange(LatLng(latitude.toDouble(), longitude.toDouble()))
                )
            }
            if(breed != null) {
                editAdvertisementViewModel.onEvent(
                    EditAdEvent.OnBreedSelect(breed)
                )
            }

            LaunchedEffect(key1 = editAdvertisementViewModel.events) {
                editAdvertisementViewModel.events.onEach { event ->
                    when (event) {
                        EditAdvertisementViewModelEvent.AdvertisementUpdated -> {
                            navController.popBackStack()
                        }
                    }
                }.launchIn(CoroutineScope(Dispatchers.Main.immediate))
            }

            val state by editAdvertisementViewModel.state.collectAsState()
            EditAdScreen(
                state = state,
                onEvent = editAdvertisementViewModel::onEvent,
                onBackButtonClick = { navController.popBackStack() },
                onBreedClick = {
                    navController.navigate(route = Screen.SelectBreed.passArgs(state.petType, state.breed))
                },
                onMapClick = {
                    navController.navigate(
                        route = Screen.Map.passArgs(state.coordinates?.lat, state.coordinates?.lng)
                    )
                },
                onAdPosted = {
                    navController.navigate(BOTTOM_BAR_GRAPH_ROUTE) {
                        popUpTo(BOTTOM_BAR_GRAPH_ROUTE)
                    }
                }
            )
        }

        composable(
            route = Screen.Map.route,
            arguments = listOf(
                navArgument(ROUTE_ARGUMENT_MAP_LATITUDE) {
                    nullable = true
                    defaultValue = null
                    type = NavType.StringType
                },
                navArgument(ROUTE_ARGUMENT_MAP_LONGITUDE) {
                    nullable = true
                    defaultValue = null
                    type = NavType.StringType
                }
            )
        ) {
            val mapViewModel = hiltViewModel<MapViewModel>()

            LaunchedEffect(key1 = mapViewModel.events) {
                mapViewModel.events.onEach { event ->
                    when (event) {
                        is MapViewModelEvent.LocationSaved -> {
                            navController.addBackArguments(
                                mapOf(
                                    Pair(ROUTE_BACK_ARGUMENT_MAP_LATITUDE, event.location.latitude.toString()),
                                    Pair(ROUTE_BACK_ARGUMENT_MAP_LONGITUDE, event.location.longitude.toString())
                                )
                            ).popBackStack()
                        }
                    }
                }.launchIn(CoroutineScope(Dispatchers.Main.immediate))
            }

            val state by mapViewModel.state.collectAsState()
            MapScreen(
                state = state,
                onEvent = mapViewModel::onEvent,
                onBackButtonClick = { navController.popBackStack() },
            )
        }

        composable(route = Screen.Maintenance.route) {
            MaintenanceScreen()
        }

        composable(route = Screen.Update.route) {
            val updateViewModel = hiltViewModel<UpdateViewModel>()
            val updateState by updateViewModel.state.collectAsState()

            LaunchedEffect(key1 = updateViewModel.events) {
                updateViewModel.events.onEach { event ->
                    when (event) {
                        UpdateViewModelEvent.SkipUpdate -> {
                            navController.navigate(ROUTE_HOME) {
                                launchSingleTop = true
                            }
                        }
                    }
                }.launchIn(CoroutineScope(Dispatchers.Main.immediate))
            }

            UpdateScreen(
                state = updateState,
                onEvent = updateViewModel::onEvent
            )
        }
    }
}
