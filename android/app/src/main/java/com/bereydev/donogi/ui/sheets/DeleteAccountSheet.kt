package com.bereydev.donogi.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.common.components.RoundedCornerShapeButton
import com.bereydev.donogi.ui.theme.Dimensions
import com.bereydev.donogi.ui.theme.DoNogiColor
import com.bereydev.donogi.ui.theme.GrayDisabled
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.PoppinsBold28
import com.bereydev.donogi.ui.theme.PoppinsRegular16
import com.bereydev.donogi.ui.theme.PoppinsSemiBold20
import com.bereydev.donogi.ui.theme.Spacing
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeleteAccountSheet(
    modifier: Modifier = Modifier,
    sheetState: SheetState,
    onDismissRequest: () -> Unit,
    onDeleteMyAccountClick: () -> Unit,
    onKeepMyAccountClick: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = Color.White,
        modifier = modifier,
        shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Spacer(modifier = Modifier.height(Spacing.spacing07))
            Text(
                text = "So... you won't help me?",
                style = PoppinsBold28,
                color = GrayNo4,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth(0.9f),
            )
            Spacer(modifier = Modifier.height(Spacing.spacing06))
            Image(
                painter = painterResource(id = R.drawable.sad_dog),
                contentDescription = "sad dog",
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .aspectRatio(Dimensions.ratio4x3)
            )
            Spacer(modifier = Modifier.height(Spacing.spacing06))
            // fixme spannable text
            Text(
                text = "After deleting your account, you will have " +
                        "1 month to reactivate your account. You can do it by login with your deleted account.",
                style = PoppinsRegular16,
                color = GrayNo4,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth(0.9f),
            )
            Spacer(modifier = Modifier.height(Spacing.spacing06))

            RoundedCornerShapeButton(
                modifier = Modifier
                    .height(59.dp)
                    .fillMaxWidth(0.9f)
                    .shadow(
                        elevation = Dimensions.CommonElevation,
                        spotColor = DoNogiColor.HotLips,
                        ambientColor = DoNogiColor.HotLips,
                        shape = ButtonDefaults.outlinedShape
                    ),
                border = BorderStroke(
                    width = 0.5.dp,
                    color = DoNogiColor.HotLips.copy(alpha = 0.1f),
                ),
                onClick = onDeleteMyAccountClick,
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color(color = 0xFFFF0000)
                )
            ) {
                Text(
                    text = stringResource(R.string.delete_my_account),
                    style = PoppinsSemiBold20,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(Spacing.spacing04))
            RoundedCornerShapeButton(
                modifier = Modifier
                    .height(59.dp)
                    .fillMaxWidth(0.9f),
                onClick = onKeepMyAccountClick,
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = GrayDisabled
                )
            ) {
                Text(
                    text = stringResource(R.string.keep_my_account),
                    style = PoppinsSemiBold20,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier
                .windowInsetsPadding(WindowInsets.navigationBars)
                .height(Spacing.spacing06)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview
fun DeleteAccountSheetPreview() {
    PhonePreviewAppTheme {
        DeleteAccountSheet(
            modifier = Modifier.fillMaxSize(),
            sheetState = rememberStandardBottomSheetState(skipHiddenState = true),
            onDismissRequest = { /*TODO*/ },
            onDeleteMyAccountClick = { /*TODO*/ }) {
        }
    }
}
