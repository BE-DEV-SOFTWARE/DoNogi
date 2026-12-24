package com.bereydev.donogi.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.ui.theme.DynamicBlack
import com.bereydev.donogi.ui.theme.PoppinsRegular16
import com.bereydev.donogi.ui.theme.PrimaryGradientBrush
import com.bereydev.donogi.ui.theme.Spacing
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme

private val chatBubbleShape = RoundedCornerShape(25.dp)

@Composable
fun ChatBubble(
    modifier: Modifier = Modifier,
    message: String,
    isUserMe: Boolean
) {
    val backgroundModifier = if (isUserMe) {
        Modifier.background(
            brush = PrimaryGradientBrush,
            shape = chatBubbleShape
        )
    } else {
        Modifier.background(
            color = Color.White,
            shape = chatBubbleShape
        )
    }
    Box(
        modifier = modifier
            .then(backgroundModifier)
            .padding(
                vertical = Spacing.spacing04,
                horizontal = Spacing.spacing06
            )
    ) {
        Text(
            text = message,
            style = PoppinsRegular16,
            color = if (isUserMe) Color.White else DynamicBlack
        )
    }
}

@Preview
@Composable
fun ChatBubblePreview() {
    PhonePreviewAppTheme {
        ChatBubble(
            message = "Hi! I saw that you were looking for a dog, I found similar one, but in place that is far...",
            isUserMe = false
        )
    }
}

@Preview
@Composable
fun ChatBubbleMePreview() {
    PhonePreviewAppTheme {
        ChatBubble(
            message = "Omg, that’s great to hear! Can you send me some photos of him???",
            isUserMe = true
        )
    }
}
