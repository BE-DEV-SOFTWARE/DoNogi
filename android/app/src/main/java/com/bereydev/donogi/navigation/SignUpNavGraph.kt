package com.bereydev.donogi.navigation

import android.annotation.SuppressLint
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.bereydev.donogi.navigation.Screen.AddAd
import com.bereydev.donogi.ui.common.screens.NicknameScreen
import com.bereydev.donogi.ui.common.screens.SignInEvent.OnErrorsClean
import com.bereydev.donogi.ui.common.screens.SignInScreen
import com.bereydev.donogi.ui.common.screens.SignInViewModel
import com.bereydev.donogi.ui.common.screens.SignInViewModelEvent
import com.bereydev.donogi.ui.common.screens.SignUpEvent
import com.bereydev.donogi.ui.common.screens.SignUpScreen
import com.bereydev.donogi.ui.common.screens.SignUpViewModel
import com.bereydev.donogi.ui.common.screens.SignUpViewModelEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter", "RestrictedApi")
fun NavGraphBuilder.signUpNavGraph(
    navController: NavHostController,
    snackbarHostState: SnackbarHostState
) {
    navigation(
        startDestination = Screen.SignUp.route,
        route = SIGN_GRAPH_ROUTE
    ) {
        composable(
            route = Screen.SignIn.route,
        ) {
            val viewModel = hiltViewModel<SignInViewModel>()
            val state by viewModel.state.collectAsState()

            LaunchedEffect(key1 = viewModel.events) {
                viewModel.events.onEach { event ->
                    when (event) {
                        SignInViewModelEvent.EmailOrPasswordInvalidError -> {
                            snackbarHostState.showSnackbar(
                                message = "Incorrect email or password"
                            )
                        }
                    }
                }.launchIn(CoroutineScope(Dispatchers.Main.immediate))
            }

            SignInScreen(
                state = state,
                onEvent = viewModel::onEvent,
                onBackArrowClick = { navController.popBackStack() },
                onCloseClick = { navController.popBackStack() },
                onSignUpClick = {
                    viewModel.onEvent(OnErrorsClean)
                    if (navController.currentBackStack.value.any {
                            it.destination.route == Screen.SignUp.route
                        }
                    ) {
                        navController.navigate(Screen.SignUp.route) {
                            launchSingleTop = true
                            popUpTo(Screen.SignUp.route) {
                                inclusive = true
                            }
                        }
                    } else {
                        navController.navigate(Screen.SignUp.route) {
                            launchSingleTop = true
                        }
                    }
                },
                onLoggedIn = {
                    var isPreviousScreenAddAd = false
                    var isPreviousScreenChat = false
                    val currentBackStack = navController.currentBackStack.value
                    var previousDestinationRoute: String? = null
                    for (i in currentBackStack.lastIndex downTo 0) {
                        if (currentBackStack[i].destination.route == SIGN_GRAPH_ROUTE && i > 0) {
                            previousDestinationRoute = currentBackStack[i - 1].destination.route
                            if (currentBackStack[i - 1].destination.route == AddAd.route) {
                                isPreviousScreenAddAd = true
                            } else if (currentBackStack[i - 1].destination.route?.contains(Screen.Chat.route) == true) {
                                isPreviousScreenChat = true
                            }
                        }
                    }
                    val destinationRoute = when {
                        isPreviousScreenAddAd -> Screen.AddConfirmAd.route
                        isPreviousScreenChat -> Screen.Chat.route
                        previousDestinationRoute != null -> previousDestinationRoute
                        else -> null
                    }

                    destinationRoute?.let {
                        navController.navigate(it) {
                            launchSingleTop = true
                            popUpTo(SIGN_GRAPH_ROUTE) { inclusive = true }
                        }
                    }
                }
            )
        }
        composable(
            route = Screen.SignUp.route,
        ) {
            val viewModel = hiltViewModel<SignUpViewModel>()
            val state by viewModel.state.collectAsState()

            LaunchedEffect(key1 = viewModel.events) {
                viewModel.events.onEach { event ->
                    when (event) {
                        SignUpViewModelEvent.EmailOrPasswordInvalidError -> {
                            snackbarHostState.showSnackbar(
                                message = "Incorrect email or password"
                            )
                        }
                        SignUpViewModelEvent.EmailAlreadyTakenError -> {
                            snackbarHostState.showSnackbar(
                                message = "Email already taken"
                            )
                        }
                    }
                }.launchIn(CoroutineScope(Dispatchers.Main.immediate))
            }

            SignUpScreen(
                state = state,
                onEvent = viewModel::onEvent,
                onLoggedIn = {
                    navController.navigate(Screen.AddConfirmAd.route) {
                        var isPreviousScreenAddLastStep = false
                        var isPreviousScreenChat = false
                        val currentBackStack = navController.currentBackStack.value
                        for (i in currentBackStack.lastIndex downTo 0) {
                            if (currentBackStack[i].destination.route == SIGN_GRAPH_ROUTE && i > 0) {
                                if (currentBackStack[i - 1].destination.route == Screen.AddLastStep.route) {
                                    isPreviousScreenAddLastStep = true
                                } else if (currentBackStack[i - 1].destination.route?.contains(Screen.Chat.route) == true) {
                                    isPreviousScreenChat = true
                                }
                            }
                        }
                        if (isPreviousScreenAddLastStep) {
                            popUpTo(Screen.AddLastStep.route) { inclusive = true }
                        } else if(isPreviousScreenChat) {
                            popUpTo(Screen.Chat.route) { inclusive = true }
                        } else {
                            popUpTo(SIGN_GRAPH_ROUTE) { inclusive = true }
                        }
                    }
                },
                onBackArrowClick = { navController.popBackStack() },
                onCloseClick = {
                    navController.navigate(BOTTOM_BAR_GRAPH_ROUTE) {
                        popUpTo(BOTTOM_BAR_GRAPH_ROUTE)
                    }
                },
                onLoginClick = {
                    viewModel.onEvent(SignUpEvent.OnErrorsClean)
                    if (navController.currentBackStack.value.any {
                            it.destination.route == Screen.SignIn.route
                        }
                    ) {
                        navController.navigate(Screen.SignIn.route) {
                            launchSingleTop = true
                            popUpTo(Screen.SignIn.route) {
                                inclusive = true
                            }
                        }
                    } else {
                        navController.navigate(Screen.SignIn.route) {
                            launchSingleTop = true
                        }
                    }
                }
            )
        }
        composable(route = Screen.Nickname.route) {
            NicknameScreen(
                onBackArrowClick = { navController.popBackStack() },
                onCloseClick = {
                    navController.navigate(BOTTOM_BAR_GRAPH_ROUTE) {
                        popUpTo(BOTTOM_BAR_GRAPH_ROUTE)
                    }
                },
                onContinueClick = {}
            )
        }
    }
}
