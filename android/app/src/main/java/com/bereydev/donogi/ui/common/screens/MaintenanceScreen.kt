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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.bereydev.donogi.BOTTOM_BAR_ROUNDED_EXTRA_PADDING
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.common.components.GradientText
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.PoppinsBold40
import com.bereydev.donogi.ui.theme.PoppinsRegular18
import com.bereydev.donogi.ui.utils.LandscapeTabletPreviewAppTheme
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme
import com.bereydev.donogi.ui.utils.PreviewConstants
import com.bereydev.donogi.ui.utils.TabletPreviewAppTheme

@Composable
fun MaintenanceScreen(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .paint(
                painter = painterResource(id = R.drawable.dog_digging_background),
                contentScale = ContentScale.Crop
            )
            .then(modifier)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight(0.9f)
                .fillMaxWidth(0.9f)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom
        ) {
            GradientText(
                text = stringResource(R.string.maintenance_label),
                style = PoppinsBold40,
                textAlign = TextAlign.Start
            )
            Text(
                text = stringResource(R.string.maintenance_info),
                style = PoppinsRegular18,
                color = GrayNo4,
                textAlign = TextAlign.Start
            )
            Spacer(modifier = Modifier.height(BOTTOM_BAR_ROUNDED_EXTRA_PADDING))
        }
    }
}


@Preview
@Composable
fun MaintenanceScreenPreview() {
    PhonePreviewAppTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            MaintenanceScreen(
                modifier = Modifier
            )
        }
    }
}

@Preview(
    device = PreviewConstants.TABLET_DEVICE_SPEC
)
@Composable
fun MaintenanceScreenTabletPreview() {
    TabletPreviewAppTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            MaintenanceScreen(
                modifier = Modifier
            )
        }
    }
}

@Preview(
    device = PreviewConstants.LANDSCAPE_TABLET_DEVICE_SPEC
)
@Composable
fun MaintenanceScreenTabletLPreview() {
    LandscapeTabletPreviewAppTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            MaintenanceScreen(
                modifier = Modifier
            )
        }
    }
}
