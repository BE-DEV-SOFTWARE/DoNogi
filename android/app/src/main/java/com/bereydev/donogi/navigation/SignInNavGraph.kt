package com.bereydev.donogi.navigation

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.bereydev.donogi.navigation.Screen.AddAd
import com.bereydev.donogi.ui.common.screens.SignInScreen
import com.bereydev.donogi.ui.common.screens.SignInViewModel

fun NavGraphBuilder.signInNavGraph(
    navController: NavHostController
) {
    navigation(
        startDestination = Screen.SignIn.route,
        route = SIGN_GRAPH_ROUTE
    ) {
        composable(
            route = Screen.SignIn.route,
        ) {
            val viewModel = hiltViewModel<SignInViewModel>()
            val state by viewModel.state.collectAsState()

            SignInScreen(
                state = state,
                onEvent = viewModel::onEvent,
                onBackArrowClick = { navController.popBackStack() },
                onCloseClick = { navController.popBackStack() },
                onLoggedIn = {
                    // The previous screen loads the user again when it comes back
                    navController.popBackStack(SIGN_GRAPH_ROUTE, inclusive = true)
                    if (navController.currentDestination?.route == Screen.AddAd.route) {
                        navController.navigate(Screen.AddConfirmAd.route)
                    }
                }
            )
        }
    }
}
