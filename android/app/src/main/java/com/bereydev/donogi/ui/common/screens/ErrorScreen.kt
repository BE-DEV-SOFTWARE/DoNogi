package com.bereydev.donogi.ui.common.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.BOTTOM_BAR_ROUNDED_EXTRA_PADDING
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.common.components.GradientText
import com.bereydev.donogi.ui.common.components.ScreenHeader
import com.bereydev.donogi.ui.theme.Percentage
import com.bereydev.donogi.ui.theme.PoppinsBold64
import com.bereydev.donogi.ui.theme.PoppinsRegular18
import com.bereydev.donogi.ui.utils.LandscapeTabletPreviewAppTheme
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme
import com.bereydev.donogi.ui.utils.PreviewConstants
import com.bereydev.donogi.ui.utils.TabletPreviewAppTheme

@Composable
fun ErrorComponent(
    modifier: Modifier,
    backButtonVisible: Boolean = false,
    onBackButtonClicked: () -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.pleading_dog_error),
                contentDescription = "error image",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.9f)
            )
            GradientText(
                text = stringResource(R.string.ups_error),
                style = PoppinsBold64,
                modifier = Modifier.fillMaxWidth(Percentage.percent_90)
            )
            Text(
                text = stringResource(R.string.error_message),
                style = PoppinsRegular18,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth(Percentage.percent_90)
            )
            Spacer(modifier = Modifier.height(BOTTOM_BAR_ROUNDED_EXTRA_PADDING))
        }
        if (backButtonVisible) {
            ScreenHeader(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, top = 24.dp),
                title = "",
                leadingButtonIconPainter = painterResource(id = R.drawable.arrow_back),
                leadingIconContentDescription = stringResource(id = R.string.cont_desc_go_back),
                onLeadingButtonClick = onBackButtonClicked,
                trailingButtonVisible = false,
            )
        }
    }
}

@Preview
@Composable
fun ErrorComponentPreview() {
    PhonePreviewAppTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            ErrorComponent(
                modifier = Modifier
            )
        }
    }
}

@Preview
@Composable
fun ErrorComponentWithBackButtonPreview() {
    PhonePreviewAppTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            ErrorComponent(
                modifier = Modifier,
                backButtonVisible = true
            )
        }
    }
}

@Preview(
    device = PreviewConstants.TABLET_DEVICE_SPEC
)
@Composable
fun ErrorComponentTabletPreview() {
    TabletPreviewAppTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            ErrorComponent(
                modifier = Modifier
            )
        }
    }
}

@Preview(
    device = PreviewConstants.LANDSCAPE_TABLET_DEVICE_SPEC
)
@Composable
fun ErrorComponentTabletLPreview() {
    LandscapeTabletPreviewAppTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            ErrorComponent(
                modifier = Modifier
            )
        }
    }
}
