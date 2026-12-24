package com.bereydev.donogi.navigation

import androidx.annotation.StringRes
import com.bereydev.donogi.R

const val ROUTE_HOME = "home"
const val ROUTE_NOTIFICATIONS = "notifications"
const val ROUTE_ADD = "add"
private const val ROUTE_MESSAGES = "messages"
const val ROUTE_PROFILE = "profile"
sealed class BottomBarScreen(
    val route: String,
    @StringRes val title: Int?,
    val icon: Int?,
    val filledIcon: Int?,
    val selectable: Boolean = true
) {
    object Home : BottomBarScreen(
        route = ROUTE_HOME,
        title = R.string.home,
        icon = R.drawable.house_heart_regular,
        filledIcon = R.drawable.house_heart_filled
    )

    object Notifications : BottomBarScreen(
        route = ROUTE_NOTIFICATIONS,
        title = R.string.notifications,
        icon = R.drawable.notifications,
        filledIcon = R.drawable.notifications_filled
    )

    object Add : BottomBarScreen(
        route = ROUTE_ADD,
        title = null,
        icon = null,
        filledIcon = null,
        selectable = false
    )

    object Messages : BottomBarScreen(
        route = ROUTE_MESSAGES,
        title = R.string.messages,
        icon = R.drawable.envelope_regular,
        filledIcon = R.drawable.envelope_filled
    )

    object Profile : BottomBarScreen(
        route = ROUTE_PROFILE,
        title = R.string.profile,
        icon = R.drawable.circle_user_regular,
        filledIcon = R.drawable.circle_user_filled
    )
}
