package com.bereydev.donogi.ui.common.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bereydev.donogi.BOTTOM_BAR_ROUNDED_EXTRA_PADDING
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.common.components.GradientMaterialButtonV2
import com.bereydev.donogi.ui.common.components.RoundedCornerShapeButton
import com.bereydev.donogi.ui.theme.Dimensions
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.Percentage
import com.bereydev.donogi.ui.theme.PoppinsBold48
import com.bereydev.donogi.ui.theme.PoppinsRegular16
import com.bereydev.donogi.ui.theme.PoppinsSemiBold20
import com.bereydev.donogi.ui.theme.PrimaryGradientBrush
import com.bereydev.donogi.ui.theme.Tabasco
import com.bereydev.donogi.ui.utils.LandscapeTabletPreviewAppTheme
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme
import com.bereydev.donogi.ui.utils.PreviewConstants
import com.bereydev.donogi.ui.utils.TabletPreviewAppTheme

private val widthPercentage = Percentage.percent_90

@Composable
fun UpdateScreen(
    state: UpdateState,
    onEvent: (UpdateEvent) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .paint(
                painter = painterResource(id = R.drawable.dog_butterlflies_background),
                contentScale = ContentScale.Crop,
                alignment = Alignment.BottomCenter
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(widthPercentage)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom
        ) {
            Text(
                text = stringResource(R.string.new_version_is_avaiable),
                style = PoppinsBold48,
                color = Tabasco,
                lineHeight = 52.8.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.please_update_the_app),
                style = PoppinsRegular16,
                color = GrayNo4,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(37.dp))
            if(!state.isMandatoryUpdate) {
                RoundedCornerShapeButton(
                    modifier = Modifier
                        .fillMaxWidth(),
                    elevation = Dimensions.CommonElevation,
                    onClick = {
                        onEvent(UpdateEvent.OnSkipUpdateClick)
                    }
                ) {
                    Text(
                        text = stringResource(id = R.string.maybe_later),
                        style = PoppinsSemiBold20.copy(brush = PrimaryGradientBrush),
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
            GradientMaterialButtonV2(
                modifier = Modifier
                    .fillMaxWidth(),
                elevation = Dimensions.CommonElevation,
                onClick = {
                    onEvent(UpdateEvent.OnUpdateClick)
                }
            ) {
                Text(
                    text = stringResource(id = R.string.update_app),
                    style = PoppinsSemiBold20.copy(color = Color.White)
                )
            }
            Spacer(modifier = Modifier.height(BOTTOM_BAR_ROUNDED_EXTRA_PADDING))
        }
    }
}


@Preview
@Composable
fun UpdateScreenPreview() {
    PhonePreviewAppTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            UpdateScreen(
                state = UpdateState(),
                onEvent = {}
            )
        }
    }
}

@Preview(
    device = PreviewConstants.TABLET_DEVICE_SPEC
)
@Composable
fun UpdateScreenTabletPreview() {
    TabletPreviewAppTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            UpdateScreen(
                state = UpdateState(),
                onEvent = {}
            )
        }
    }
}

@Preview(
    device = PreviewConstants.LANDSCAPE_TABLET_DEVICE_SPEC
)
@Composable
fun UpdateScreenTabletLPreview() {
    LandscapeTabletPreviewAppTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            UpdateScreen(
                state = UpdateState(),
                onEvent = {}
            )
        }
    }
}
