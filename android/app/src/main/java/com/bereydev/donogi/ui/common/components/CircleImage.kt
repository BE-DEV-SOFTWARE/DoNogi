package com.bereydev.donogi.ui.common.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme

@Composable
fun CircleImage(
    @DrawableRes drawableRes: Int,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    Image(
        painterResource(id = drawableRes),
        contentDescription = contentDescription,
        modifier = modifier
            .clip(CircleShape)
    )
}

@Composable
fun RoundedAsyncImage(
    imageUrl: String,
    @DrawableRes placeholderRes: Int,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    size: Dp = Dp.Unspecified
) {
    AsyncImage(
        model = imageUrl,
        contentDescription = contentDescription,
        modifier = modifier.clip(
            RoundedCornerShape(size)
        ),
        contentScale = ContentScale.Crop,
        placeholder = painterResource(id = placeholderRes)
    )
}

@Preview(
    name = "Outlined Image"
)
@Composable
private fun OutlinedIconPreview() {
    PhonePreviewAppTheme {
        CircleImage(
            drawableRes = R.drawable.flag_gb,
            modifier = Modifier
                .size(32.dp)
        )
    }
}
