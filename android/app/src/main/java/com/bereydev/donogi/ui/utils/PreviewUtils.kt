@file:OptIn(ExperimentalMaterial3WindowSizeClassApi::class)

package com.bereydev.donogi.ui.utils

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.ui.theme.DoNogiTheme

private const val PHONE_WIDTH = 360
private const val PHONE_HEIGHT = 718
private const val FOLDABLE_WIDTH = 673
private const val FOLDABLE_HEIGHT = 841
private const val TABLET_WIDTH = 800
private const val TABLET_HEIGHT = 1280

object PreviewConstants {
    const val PHONE_DEVICE_SPEC =
        "spec:shape=Normal, width=$PHONE_WIDTH, height=$PHONE_HEIGHT, unit=dp, dpi=480"
    const val PHONE_SMALL_DEVICE_SPEC =
        "spec:shape=Normal, width=$PHONE_WIDTH, height=$PHONE_HEIGHT, unit=dp, dpi=420"
    const val FOLDABLE_DEVICE_SPEC =
        "spec:shape=Normal, width=$FOLDABLE_WIDTH, height=$FOLDABLE_HEIGHT, unit=dp, dpi=480"
    const val TABLET_DEVICE_SPEC =
        "spec:shape=Normal, width=$TABLET_WIDTH, height=$TABLET_HEIGHT, unit=dp, dpi=480"
    const val LANDSCAPE_TABLET_DEVICE_SPEC =
        "spec:shape=Normal, width=$TABLET_HEIGHT, height=$TABLET_WIDTH, unit=dp, dpi=480"
}

@Composable
fun PhonePreviewAppTheme(
    previewBackgroundColor: Color = Color.Transparent,
    content: @Composable () -> Unit
) {
    DoNogiTheme(
        windowSize = WindowSizeClass.calculateFromSize(DpSize(PHONE_WIDTH.dp, PHONE_HEIGHT.dp))
    ) {
        PreviewBox(backgroundColor = previewBackgroundColor) {
            content()
        }
    }
}

@Composable
fun TabletPreviewAppTheme(
    previewBackgroundColor: Color = Color.Transparent,
    content: @Composable () -> Unit
) {
    DoNogiTheme(
        windowSize = WindowSizeClass.calculateFromSize(DpSize(TABLET_WIDTH.dp, TABLET_HEIGHT.dp))
    ) {
        PreviewBox(backgroundColor = previewBackgroundColor) {
            content()
        }
    }
}

@Composable
fun LandscapeTabletPreviewAppTheme(
    previewBackgroundColor: Color = Color.Transparent,
    content: @Composable () -> Unit
) {
    DoNogiTheme(
        windowSize = WindowSizeClass.calculateFromSize(DpSize(TABLET_HEIGHT.dp, TABLET_WIDTH.dp))
    ) {
        PreviewBox(backgroundColor = previewBackgroundColor) {
            content()
        }
    }
}

@Composable
fun PreviewBox(
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color.Black,
    padding: Dp = 4.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .background(backgroundColor)
            .padding(padding),
        content = content
    )
}
