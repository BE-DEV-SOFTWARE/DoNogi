package com.bereydev.donogi.ui.common.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.BOTTOM_BAR_ROUNDED_EXTRA_PADDING
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.common.components.GradientMaterialButtonV2
import com.bereydev.donogi.ui.common.components.GradientText
import com.bereydev.donogi.ui.common.components.RoundedCornerShapeButton
import com.bereydev.donogi.ui.theme.Black_30A
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.PoppinsBold16
import com.bereydev.donogi.ui.theme.PoppinsBold40
import com.bereydev.donogi.ui.theme.PoppinsRegular16
import com.bereydev.donogi.ui.theme.PoppinsSemiBold20
import com.bereydev.donogi.ui.theme.Spacing
import com.bereydev.donogi.ui.theme.Tabasco
import com.bereydev.donogi.ui.utils.LandscapeTabletPreviewAppTheme
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme
import com.bereydev.donogi.ui.utils.PreviewConstants
import com.bereydev.donogi.ui.utils.TabletPreviewAppTheme

@Composable
fun NotRegisteredErrorScreen(
    modifier: Modifier = Modifier,
    navBarShown: Boolean = false,
    onBackButtonClick: () -> Unit = {},
    onCreateAccountClick: () -> Unit = {},
    onLoginClick: () -> Unit = {},
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .paint(
                painter = painterResource(id = R.drawable.not_registered_error_background),
                contentScale = ContentScale.Crop
            )
            .then(modifier),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            HeaderComponent(
                backButtonVisible = !navBarShown,
                onBackButtonClick = onBackButtonClick
            )
            FooterComponent(
                navBarShown = navBarShown,
                onCreateAccountClick = onCreateAccountClick,
                onLoginClick = onLoginClick
            )
        }
    }
}


@Composable
private fun BoxScope.HeaderComponent(
    modifier: Modifier = Modifier,
    backButtonVisible: Boolean = false,
    onBackButtonClick: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .align(Alignment.TopCenter),
        verticalArrangement = Arrangement.spacedBy(Spacing.spacing01),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(25.dp))
        if (backButtonVisible) {
            Row(modifier = modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.width(20.dp))
                Box(
                    modifier = Modifier
                        .size(55.dp)
                        .background(color = Black_30A, shape = CircleShape)
                        .clip(CircleShape)
                        .clickable {
                            onBackButtonClick()
                        }
                ) {
                    Icon(
                        modifier = Modifier.align(Alignment.Center),
                        painter = painterResource(id = R.drawable.arrow_back),
                        contentDescription = stringResource(id = R.string.cont_desc_go_back),
                        tint = Color.White
                    )
                }
            }
        }
        Column(
            modifier = modifier.fillMaxWidth(0.85f),
            verticalArrangement = Arrangement.spacedBy(Spacing.spacing01)
        ) {
            Text(
                text = stringResource(R.string.we_are_sorry),
                style = PoppinsBold40,
                color = Tabasco,
                textAlign = TextAlign.Start
            )
            Text(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                text = stringResource(R.string.not_registered_error_log_in_to_see_this_page),
                style = PoppinsRegular16,
                color = GrayNo4,
                textAlign = TextAlign.Start
            )
            if(LocalConfiguration.current.screenHeightDp > 750) {
                GradientText(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    text = stringResource(R.string.not_registered_error_deleted_account),
                    style = PoppinsBold16,
                    textAlign = TextAlign.Start
                )
            }
        }
    }
}

@Composable
private fun BoxScope.FooterComponent(
    modifier: Modifier = Modifier,
    navBarShown: Boolean = false,
    onCreateAccountClick: () -> Unit,
    onLoginClick: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth(0.9f)
            .align(Alignment.BottomCenter),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.spacing04)
    ) {
        GradientMaterialButtonV2(
            modifier = Modifier
                .height(59.dp)
                .fillMaxWidth(),
            onClick = onCreateAccountClick
        ) {
            Text(
                text = stringResource(R.string.create_account),
                style = PoppinsSemiBold20,
                color = Color.White
            )
        }
        RoundedCornerShapeButton(
            modifier = Modifier
                .height(59.dp)
                .fillMaxWidth(),
            onClick = onLoginClick,
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White
            )
        ) {
            GradientText(
                text = stringResource(id = R.string.log_in),
                style = PoppinsSemiBold20
            )
        }
        if(navBarShown) Spacer(modifier = Modifier.height(BOTTOM_BAR_ROUNDED_EXTRA_PADDING))
        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Preview(
    device = Devices.PIXEL_2_XL
)
@Composable
fun NotRegisteredErrorComponentPreview() {
    PhonePreviewAppTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            NotRegisteredErrorScreen(
                modifier = Modifier
            )
        }
    }
}

@Preview(
    device = PreviewConstants.PHONE_SMALL_DEVICE_SPEC
)
@Composable
fun NotRegisteredErrorComponentSmallPreview() {
    PhonePreviewAppTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            NotRegisteredErrorScreen(
                modifier = Modifier
            )
        }
    }
}

@Preview(
    device = PreviewConstants.TABLET_DEVICE_SPEC
)
@Composable
fun NotRegisteredErrorComponentTabletPreview() {
    TabletPreviewAppTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            NotRegisteredErrorScreen(
                modifier = Modifier
            )
        }
    }
}

@Preview(
    device = PreviewConstants.LANDSCAPE_TABLET_DEVICE_SPEC
)
@Composable
fun NotRegisteredErrorComponentTabletLPreview() {
    LandscapeTabletPreviewAppTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            NotRegisteredErrorScreen(
                modifier = Modifier
            )
        }
    }
}
