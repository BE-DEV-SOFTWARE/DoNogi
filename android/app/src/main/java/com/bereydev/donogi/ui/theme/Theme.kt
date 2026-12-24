package com.bereydev.donogi.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize

private val doNogiColorScheme = lightColorScheme(
    primary = Color.White,
    onPrimary = MustardBrown,
    secondary = Beige,
    onSecondary = GrayNo4,
    background = Color.White,
    onBackground = Color.Black,
    surface = Cornsilk
)

object DoNogiTheme {
    val windowSize: WindowSizeClass
        @Composable
        @ReadOnlyComposable
        get() = LocalWindowSize.current
}

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
internal val LocalWindowSize = staticCompositionLocalOf { WindowSizeClass.calculateFromSize(DpSize.Unspecified) }

@Composable
fun DoNogiTheme(
    windowSize: WindowSizeClass,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalWindowSize provides windowSize
    ) {
        MaterialTheme(
            colorScheme = doNogiColorScheme,
            typography = Typography,
            content = content
        )
    }
}
