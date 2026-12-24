package com.bereydev.donogi

import android.content.Context
import android.content.ContextWrapper
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ripple.LocalRippleTheme
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material.ripple.RippleTheme
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.bereydev.donogi.data.repository.LanguageRepository.Companion.PREF_KEY_APP_LANGUAGE
import com.bereydev.donogi.navigation.ADD_AD_GRAPH_ROUTE
import com.bereydev.donogi.navigation.BottomBarScreen
import com.bereydev.donogi.navigation.MainNavGraph
import com.bereydev.donogi.ui.theme.BrownishRed
import com.bereydev.donogi.ui.theme.Cornsilk
import com.bereydev.donogi.ui.theme.Dimensions
import com.bereydev.donogi.ui.theme.DoNogiTheme
import com.bereydev.donogi.ui.theme.GrayNo3
import com.bereydev.donogi.ui.theme.PrimaryGradientBrush
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme
import com.bereydev.donogi.utils.LocaleHelper
import com.bereydev.donogi.utils.LocaleUtils
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale

val BOTTOM_BAR_ROUNDED_EXTRA_PADDING = 30.dp

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            DoNogiTheme(
                windowSize = calculateWindowSizeClass(activity = this)
            ) {
                MainScreen {
                    finish()
                }
            }
        }
    }

    override fun attachBaseContext(newBase: Context) {
        val localeFromPrefs = LocaleUtils.resourceLocale ?: run {
            // didn't find a way to inject this with hilt at this point
            val sharedPreferences = newBase.getSharedPreferences(newBase.packageName + "_preferences", Context.MODE_PRIVATE)
            val language = sharedPreferences.getString(PREF_KEY_APP_LANGUAGE, null)
            language?.let { Locale(language) }
        }
        val localeToSwitchTo = localeFromPrefs ?: LocaleHelper.defaultLocale()
        val localeUpdatedContext: ContextWrapper = LocaleUtils.updateLocale(newBase, localeToSwitchTo)
        super.attachBaseContext(localeUpdatedContext)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    closeAppCallback: () -> Unit
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
    val bottomPaddingValues = WindowInsets.navigationBars.asPaddingValues()

    val snackbarHostState = remember { SnackbarHostState() }

    var shouldShowTopBar by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        bottomBar = {},
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = Cornsilk
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(modifier = Modifier
                .fillMaxSize()
                .padding(
                    bottom = if (showBottomBar(navBackStackEntry?.destination?.route)) {
                        // -30.dp is added because BottomBar has rounded corners, co we have to lower padding
                        // to make view be visible on the rounded corners
                        Dimensions.NavigationBarHeight - BOTTOM_BAR_ROUNDED_EXTRA_PADDING
                    } else {
                        0.dp
                    }
                )
            ) {
                MainNavGraph(navController, closeAppCallback, snackbarHostState)
            }
            if (showBottomBar(navBackStackEntry?.destination?.route)) {
                BottomBar(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    navController = navController,
                    paddingValues = bottomPaddingValues
                )
            }
        }
    }
}

fun showBottomBar(route: String?): Boolean {
    return route == BottomBarScreen.Home.route ||
            route == BottomBarScreen.Notifications.route ||
            route == BottomBarScreen.Add.route ||
            route == BottomBarScreen.Messages.route ||
            route == BottomBarScreen.Profile.route
}

@Composable
fun BottomBar(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    paddingValues: PaddingValues
) {
    val screens = listOf(
        BottomBarScreen.Home,
        BottomBarScreen.Notifications,
        BottomBarScreen.Add,
        BottomBarScreen.Messages,
        BottomBarScreen.Profile,
    )
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(Dimensions.NavigationBarFullHeight)
            .then(modifier)
    ) {
        CustomNavigationBar(
            Modifier
                .align(Alignment.BottomCenter)
                .height(Dimensions.NavigationBarHeight)
                .padding(paddingValues)
                .shadow(
                    elevation = 11.dp, shape = RoundedCornerShape(
                        topStart = 38.dp, topEnd = 38.dp
                    )
                )
                .clip(
                    shape = RoundedCornerShape(topStart = 38.dp, topEnd = 38.dp)
                ),
            containerColor = MaterialTheme.colorScheme.primary
        ) {
            screens.forEach { screen ->
                AddNavigationBarItem(
                    screen = screen,
                    currentDestination = currentDestination,
                    navController = navController
                )
            }
        }
        Button(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(75.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues(0.dp),
            onClick = {
                navController.navigate(ADD_AD_GRAPH_ROUTE)
            }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(brush = PrimaryGradientBrush, shape = CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.plus_regular),
                    contentDescription = "Add",
                    tint = Color.Unspecified
                )
            }
        }
    }
}

@Composable
fun CustomNavigationBar(
    modifier: Modifier = Modifier,
    containerColor: Color = NavigationBarDefaults.containerColor,
    contentColor: Color = MaterialTheme.colorScheme.contentColorFor(containerColor),
    tonalElevation: Dp = NavigationBarDefaults.Elevation,
    windowInsets: WindowInsets = NavigationBarDefaults.windowInsets,
    content: @Composable RowScope.() -> Unit
) {
    Surface(
        color = containerColor,
        contentColor = contentColor,
        tonalElevation = tonalElevation,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(windowInsets)
                .height(Dimensions.NavigationBarHeight)
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            content = content
        )
    }
}

@Composable
fun RowScope.AddNavigationBarItem(
    screen: BottomBarScreen,
    currentDestination: NavDestination?,
    navController: NavHostController
) {
    val selected = currentDestination?.hierarchy?.any {
        (it.route == screen.route) && screen.selectable
    } == true
    CompositionLocalProvider(LocalRippleTheme provides object : RippleTheme {
        @Composable
        override fun defaultColor(): Color = Color.Unspecified
        @Composable
        override fun rippleAlpha(): RippleAlpha = RippleAlpha(0.0f,0.0f,0.0f,0.0f)
    }) {
        NavigationBarItem(
            icon = {
                Icon(
                    painter = painterResource(
                        id = (if(selected) screen.filledIcon else screen.icon) ?: R.drawable.placeholder
                    ),
                    contentDescription = screen.title?.let { stringResource(id = it) } ?: "Navigation icon",
                    modifier = Modifier.size(if(selected) 32.dp else 30.dp),
                    tint = if (screen.icon == null) Color.Transparent else LocalContentColor.current
                )
            },
            selected = selected,
            onClick = {
                if (screen.selectable) {
                    navController.navigate(screen.route) {
                        // Pop up to the start destination of the graph to
                        // avoid building up a large stack of destinations
                        // on the back stack as users select items
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        // Avoid multiple copies of the same destination when
                        // reselecting the same item
                        launchSingleTop = true
                        // Restore state when reselecting a previously selected item
                        restoreState = true
                    }
                }
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = BrownishRed,
                selectedTextColor = BrownishRed,
                unselectedIconColor = GrayNo3,
                unselectedTextColor = GrayNo3,
                indicatorColor = Color.White
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    PhonePreviewAppTheme {
        MainScreen({})
    }
}
