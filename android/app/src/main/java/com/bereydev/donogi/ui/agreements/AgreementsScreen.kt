package com.bereydev.donogi.ui.agreements

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.common.components.GradientMaterialButtonV2
import com.bereydev.donogi.ui.extensions.buildSpannable
import com.bereydev.donogi.ui.theme.Dimensions
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.Percentage
import com.bereydev.donogi.ui.theme.PoppinsBold48
import com.bereydev.donogi.ui.theme.PoppinsRegular14
import com.bereydev.donogi.ui.theme.PoppinsRegular18
import com.bereydev.donogi.ui.theme.PoppinsRegular20
import com.bereydev.donogi.ui.theme.PrimaryGradientBrush
import com.bereydev.donogi.ui.theme.Tabasco
import com.bereydev.donogi.ui.theme.White_73A
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme

private val itemsWidthPercent = Percentage.percent_90

@SuppressLint("CoroutineCreationDuringComposition")
@Composable
fun AgreementsScreen(
    onEvent: (event: AgreementsEvent) -> Unit,
    onTermsAndConditionsClick: () -> Unit,
    onPrivacyPolicyClick: () -> Unit,
    onRejectClick: () -> Unit
) {

    // fixme extension to splity by space
    val termsAndConditionsSpanText = stringResource(id = R.string.terms_and_conditions_span).split(" ")
    val privacyPolicySpanText = stringResource(id = R.string.privacy_policy_span).split(" ")
    val agreementsInfoString = stringResource(id = R.string.to_start_using_our_app_info).buildSpannable(
        spanTexts = termsAndConditionsSpanText + privacyPolicySpanText,
        spanTextStyle = PoppinsRegular18.copy(brush = PrimaryGradientBrush, fontWeight = FontWeight.Bold)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color.White)
    ) {
        Image(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
            painter = painterResource(id = R.drawable.data_collect_info_view),
            contentDescription = null,
            contentScale = ContentScale.FillWidth
        )
        Column(
            modifier = Modifier
                .fillMaxWidth(itemsWidthPercent)
                .align(Alignment.BottomCenter)
                .clip(RoundedCornerShape(16.dp))
                .background(White_73A),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(id = R.string.welcome),
                style = PoppinsBold48.copy(
                    brush = PrimaryGradientBrush,
                    textAlign = TextAlign.Start
                )
            )
            Spacer(modifier = Modifier.height(16.dp))
            ClickableText(
                modifier = Modifier.fillMaxWidth(),
                text = agreementsInfoString,
                style = PoppinsRegular18.copy(
                    color = GrayNo4,
                    textAlign = TextAlign.Start
                ),
                onClick = { offset ->
                    agreementsInfoString.getStringAnnotations(offset, offset)
                        .firstOrNull()?.let {
                            when (it.item) {
                                in termsAndConditionsSpanText -> onTermsAndConditionsClick()
                                in privacyPolicySpanText -> onPrivacyPolicyClick()
                            }
                        }
                }
            )
            Spacer(modifier = Modifier.height(20.dp))
            TextButton(
                onClick = {
                    onRejectClick()
                }
            ) {
                Text(
                    text = stringResource(id = R.string.reject_button_text),
                    style = PoppinsRegular14.copy(
                        color = Tabasco
                    ),
                    textDecoration = TextDecoration.Underline
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            GradientMaterialButtonV2(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                elevation = Dimensions.CommonElevation,
                onClick = {
                    onEvent(AgreementsEvent.OnAgreeClick)
                }
            ) {
                Text(
                    text = stringResource(id = R.string.accept_button_text),
                    style = PoppinsRegular20,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }
    }
}

@Preview(
    showBackground = true
)
@Composable
fun AgreementsScreenPreview() {
    PhonePreviewAppTheme {
        AgreementsScreen(
            onEvent = {},
            onTermsAndConditionsClick = {},
            onPrivacyPolicyClick = {},
            onRejectClick = {}
        )
    }
}
