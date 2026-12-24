package com.bereydev.donogi.ui.notifications

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.BOTTOM_BAR_ROUNDED_EXTRA_PADDING
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.common.components.AdvertisementCard
import com.bereydev.donogi.ui.common.components.DoNogiGlobalStateScreenWrapper
import com.bereydev.donogi.ui.common.components.ImageTopAppBar
import com.bereydev.donogi.ui.theme.Cowpeas
import com.bereydev.donogi.ui.theme.DynamicBlack
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.Percentage
import com.bereydev.donogi.ui.theme.PoppinsBold28
import com.bereydev.donogi.ui.theme.PoppinsRegular16

private val itemsWidthPercent = Percentage.percent_90

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun NotificationsScreen(
    state: NotificationsState,
    onEvent: (NotificationsEvent) -> Unit,
    onCreateAccountClick: () -> Unit,
    onLoginClick: () -> Unit = {},
    onNotificationClick: (notificationId: String) -> Unit,
) {

    val pullRefreshState = rememberPullRefreshState(
        refreshing = state.isRefreshing,
        refreshThreshold = 120.dp,
        onRefresh = {
            onEvent(NotificationsEvent.Refresh)
        }
    )

    DoNogiGlobalStateScreenWrapper(
        showError = state.isError,
        showAuthError = state.isUserLoggedIn.not() || state.isAuthError,
        backButtonVisible = false,
        navBarShown = true,
        showLoading = state.isLoading,
        onCreateAccountClick = onCreateAccountClick,
        onLoginClick = onLoginClick
    ) {
        if (!state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pullRefresh(pullRefreshState)
            ) {
                if (state.notifications.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        ImageTopAppBar(
                            imageRes = R.drawable.notifications_top_bar_background
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            modifier = Modifier.fillMaxWidth(itemsWidthPercent),
                            text = stringResource(id = R.string.notifications),
                            style = PoppinsBold28.copy(color = DynamicBlack)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            modifier = Modifier.fillMaxWidth(itemsWidthPercent),
                            text = stringResource(id = R.string.no_notifications_info),
                            style = PoppinsRegular16.copy(
                                color = GrayNo4
                            )
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Image(
                            modifier = Modifier.fillMaxWidth(0.6f),
                            painter = painterResource(id = R.drawable.confused_dog),
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.height(60.dp))
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        item {
                            ImageTopAppBar(
                                imageRes = R.drawable.notifications_top_bar_background
                            )
                        }
                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                modifier = Modifier.fillMaxWidth(itemsWidthPercent),
                                text = stringResource(
                                    id = R.string.notifications_no,
                                    state.notifications.size
                                ),
                                style = PoppinsBold28.copy(color = DynamicBlack)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        if (!state.isRefreshing) {
                            items(state.notifications.size) { index ->
                                state.notifications[index].let { notification ->
                                    AdvertisementCard(
                                        modifier = Modifier.fillMaxWidth(itemsWidthPercent),
                                        advertisement = notification.advertisement,
                                        elevation = CardDefaults.cardElevation(21.dp),
                                        onClick = {
                                            onNotificationClick(notification.advertisement.id)
                                        },
                                    )
                                    Spacer(modifier = Modifier.height(20.dp))
                                }
                            }
                        }
                        item {
                            if (!state.isRefreshing) {
                                Spacer(modifier = Modifier.height(40.dp + BOTTOM_BAR_ROUNDED_EXTRA_PADDING))
                            }
                        }
                    }
                }
                PullRefreshIndicator(
                    modifier = Modifier.align(Alignment.TopCenter),
                    refreshing = state.isRefreshing,
                    state = pullRefreshState,
                    contentColor = Cowpeas,
                    scale = true
                )
            }
        }
    }
}
