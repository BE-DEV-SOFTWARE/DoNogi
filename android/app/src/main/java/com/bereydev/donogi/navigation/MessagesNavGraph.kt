package com.bereydev.donogi.navigation

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle.State.RESUMED
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.bereydev.donogi.ui.chat.ChatScreen
import com.bereydev.donogi.ui.chat.ConversationEvent
import com.bereydev.donogi.ui.chat.ConversationViewModel
import com.bereydev.donogi.ui.chat.ConversationsScreen
import com.bereydev.donogi.ui.chat.MessageScreenEvent
import com.bereydev.donogi.ui.chat.MessagesViewModel
import com.bereydev.donogi.ui.chat.MessagesViewModelEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
fun NavGraphBuilder.messagesNavGraph(
    navController: NavHostController,
    snackbarHostState: SnackbarHostState
) {
    navigation(
        startDestination = BottomBarScreen.Messages.route,
        route = MESSAGES_GRAPH_ROUTE
    ) {
        composable(
            route = BottomBarScreen.Messages.route,
        ) { navBackStackEntry ->
            val viewModel = hiltViewModel<ConversationViewModel>(navBackStackEntry)
            val state by viewModel.state.collectAsState()

            val lifecycleOwner = LocalLifecycleOwner.current
            val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsState()

            LaunchedEffect(lifecycleState) {
                if(lifecycleState == RESUMED) {
                    viewModel.onEvent(ConversationEvent.Init)
                }
            }

            ConversationsScreen(
                state = state,
                onCreateAccountClick = {
                    navController.navigate(Screen.SignUp.route)
                },
                onLoginClick = {
                    navController.navigate(Screen.SignIn.route)
                },
                onConversationClicked = { conversationId, userId ->
                    navController.navigate(
                        Screen.Chat.passArgs(
                            conversationId = conversationId,
                            userId = userId
                        )
                    )
                }
            )
        }

        composable(
            route = Screen.Chat.route,
            arguments = listOf(
                navArgument("conversationId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("adId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("userId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { navBackStackEntry ->
            val viewModel = hiltViewModel<MessagesViewModel>(navBackStackEntry)
            val state by viewModel.state.collectAsState()

            val lifecycleOwner = LocalLifecycleOwner.current
            val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsState()

            LaunchedEffect(lifecycleState) {
                if(lifecycleState == RESUMED) {
                    viewModel.onEvent(MessageScreenEvent.Init)
                }
            }

            LaunchedEffect(key1 = viewModel.events) {
                viewModel.events.onEach { event ->
                    when (event) {
                        MessagesViewModelEvent.UserBlocked -> {
                            navController.popBackStack()
                            snackbarHostState.showSnackbar(
                                message = "User Blocked"
                            )
                        }

                        MessagesViewModelEvent.Reported -> {
                            navController.popBackStack()
                            snackbarHostState.showSnackbar(
                                message = "Reported"
                            )
                        }
                    }
                }.launchIn(CoroutineScope(Dispatchers.Main.immediate))
            }

            ChatScreen(
                modifier = Modifier.fillMaxSize(),
                uiState = state,
                onEvent = viewModel::onEvent,
                onBackButtonClick = {
                    navController.popBackStack()
                },
                onAdvertisementClick = {
                    navController.navigate(Screen.Advertisement.passArgs(it)) {
                        var isPreviousScreenAdvertisement = false
                        val currentBackStack = navController.currentBackStack.value
                        for (i in currentBackStack.lastIndex downTo 0) {
                            if (currentBackStack[i].destination.route == BOTTOM_BAR_GRAPH_ROUTE && i > 0) {
                                if (currentBackStack[i - 1].destination.route == Screen.Advertisement.route) {
                                    isPreviousScreenAdvertisement = true
                                }
                            }
                        }
                        if (isPreviousScreenAdvertisement) {
                            popUpTo(Screen.Advertisement.route) { inclusive = true }
                        }
                    }
                },
                onCreateAccountClick = {
                    navController.navigate(Screen.SignUp.route)
                },
                onLoginClick = {
                    navController.navigate(Screen.SignIn.route)
                }
            )
        }
    }
}
