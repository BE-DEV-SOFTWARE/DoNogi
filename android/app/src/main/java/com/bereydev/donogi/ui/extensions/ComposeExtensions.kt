package com.bereydev.donogi.ui.extensions

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme

fun Modifier.clickableWithoutIndication(
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource = MutableInteractionSource(),
    onClick: () -> Unit
): Modifier = composed {
    clickable(
        enabled = enabled,
        indication = null,
        interactionSource = remember { interactionSource },
        onClick = onClick
    )
}

@Composable
fun String.buildSpannable(
    spanTexts: List<String>, //[makethis, for]
    spanTextStyle: TextStyle
)= buildAnnotatedString {
    this@buildSpannable.split(" ").forEach { text ->
        var added = false
        spanTexts.forEachIndexed { index, spanText ->
            if (spanText == text) {
                pushStringAnnotation(text, spanText)
                withStyle(
                    style = spanTextStyle.brush?.let {
                        SpanStyle(
                            brush = spanTextStyle.brush,
                            fontSize = spanTextStyle.fontSize,
                            fontStyle = spanTextStyle.fontStyle,
                            fontWeight = spanTextStyle.fontWeight
                        )
                    } ?: SpanStyle(
                        color = spanTextStyle.color,
                        fontSize = spanTextStyle.fontSize,
                        fontStyle = spanTextStyle.fontStyle,
                        fontWeight = spanTextStyle.fontWeight
                    )

                ) {
                    append(text)
                }
                pop()
                added = true
            }
        }
        if(!added){
            append("$text ")
        } else {
            append(" ")
        }
    }
}

@Preview
@Composable
fun SpannableStringPreview() {
    PhonePreviewAppTheme {

    }
}