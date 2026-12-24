package com.bereydev.donogi.ui.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.bereydev.donogi.ui.theme.DoNogiColor

@Composable
fun BoxScope.TopBlurShadow(
    height: Dp,
    color: Color? = null,
    brush: Brush? = DoNogiColor.TopBackgroundBlurBrush,
    content: @Composable (BoxScope.() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .then(
                color?.let { Modifier.background(color = it) }
                    ?: brush?.let { Modifier.background(brush = it) } ?: Modifier
            ).align(Alignment.TopCenter)
            .clickable(
                onClick = {},
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            )
    ) {
        content?.let {
            it()
        }
    }
}

@Composable
fun BoxScope.BottomBlurShadow(
    height: Dp,
    color: Color? = null,
    brush: Brush? = DoNogiColor.BottomBackgroundBlurBrush
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .then(
                color?.let { Modifier.background(color = it) }
                    ?: brush?.let { Modifier.background(brush = it) } ?: Modifier
            ).align(Alignment.BottomCenter)
            .clickable(
                onClick = {},
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            )
    )
}