package com.bereydev.donogi.ui.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.extensions.clickableWithoutIndication
import com.bereydev.donogi.ui.theme.PoppinsMedium15
import com.bereydev.donogi.ui.theme.PrimaryGradientBrush
import com.bereydev.donogi.ui.theme.Spacing
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme

@Composable
fun GenerateTrailingIcon(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.generate),
            style = PoppinsMedium15.copy(
                brush = PrimaryGradientBrush
            )
        )
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.generate_icon),
            contentDescription = "generate",
            tint = Color.Unspecified,
            modifier = Modifier
//                .gradientIconTint(PrimaryGradientBrush)
                .clickableWithoutIndication {
                    onClick.invoke()
                }
        )
    }
}

@Composable
@Preview
fun GenerateTrailingIconPreview() {
    PhonePreviewAppTheme {
        Box(modifier = Modifier.background(Color.White)) {
            GenerateTrailingIcon() {}
        }
    }
}

@Composable
fun EditTrailingIcon(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Icon(
        imageVector = ImageVector.vectorResource(R.drawable.pen_regular),
        contentDescription = "edit profile",
        modifier = modifier
            .clickableWithoutIndication {
                onClick.invoke()
            }
    )
}
