package com.bereydev.donogi.ui.common.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.theme.Beige
import com.bereydev.donogi.ui.theme.Dimensions
import com.bereydev.donogi.ui.theme.PoppinsBold28
import com.bereydev.donogi.ui.theme.Spacing
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme

@Composable
fun ImageTopAppBar(
    modifier: Modifier = Modifier,
    @DrawableRes imageRes: Int
) {
    val localDensity = LocalDensity.current

    var imageHeightDp by remember {
        mutableStateOf(0.dp)
    }

    Box(
        modifier = modifier.fillMaxWidth()
    ) {
        Image(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(Dimensions.ratio16x9)
                .align(Alignment.TopCenter)
                .onGloballyPositioned { coordinates ->
                    imageHeightDp = with(localDensity) { coordinates.size.height.toDp() }
                },
            painter = painterResource(id = imageRes),
            contentDescription = null,
            contentScale = ContentScale.Crop
        )
        Text(
            text = stringResource(id = R.string.top_bar_title),
            color = Color.White,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = Spacing.spacing06)
                .padding(bottom = Spacing.spacing04),
            style = PoppinsBold28
        )
    }
}

@Preview
@Composable
fun ImageTopAppBarPreview() {
    PhonePreviewAppTheme(
        previewBackgroundColor = Beige
    ) {
        ImageTopAppBar(
            imageRes = R.drawable.home_top_bar_background
        )
    }
}