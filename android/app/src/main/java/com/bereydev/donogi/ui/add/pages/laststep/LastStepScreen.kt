package com.bereydev.donogi.ui.add.pages.laststep

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.add.AddAdEvent
import com.bereydev.donogi.ui.add.AddAdState
import com.bereydev.donogi.ui.common.components.HeaderComponent
import com.bereydev.donogi.ui.common.components.RoundedCornerShapeButton
import com.bereydev.donogi.ui.extensions.buildSpannable
import com.bereydev.donogi.ui.theme.AutumnAvenue
import com.bereydev.donogi.ui.theme.BrownishRed
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.PoppinsRegular14
import com.bereydev.donogi.ui.theme.PoppinsRegular18
import com.bereydev.donogi.ui.theme.Tabasco
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme

@Composable
fun LastStepScreen(
    state: AddAdState,
    onEvent: (AddAdEvent) -> Unit,
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onContinueFacebookClick: () -> Unit,
    onContinueGoogleClick: () -> Unit,
    onContinueEmailClick: () -> Unit,
    onSignUpClick: () -> Unit
) {
    val signUpSpanText = stringResource(id = R.string.sign_up_span).split(" ")
    val annotatedString = stringResource(id = R.string.you_dont_have_account_sign_up).buildSpannable(
        spanTexts = signUpSpanText,
        spanTextStyle = PoppinsRegular14.copy(color = BrownishRed, fontWeight = FontWeight.Bold)
    )

    HeaderComponent(
        title = stringResource(id = R.string.last_step),
        bottomButtonVisible = false,
        onBackArrowClick = onBackClick,
        onCloseClick = onCloseClick,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            Column(modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
            ) {
                Text(
                    text = stringResource(R.string.last_step_screen_info),
                    style = PoppinsRegular18,
                    color = GrayNo4
                )
                Spacer(modifier = Modifier.height(30.dp))
                RoundedCornerShapeButton(
                    modifier = Modifier
                        .height(59.dp)
                        .fillMaxWidth(),
                    onClick = onContinueFacebookClick
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.facebook),
                        contentDescription = null,
                        tint = Color.Unspecified
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(id = R.string.continue_with_facebook),
                        style = PoppinsRegular18,
                        color = GrayNo4
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                RoundedCornerShapeButton(
                    modifier = Modifier
                        .height(59.dp)
                        .fillMaxWidth(),
                    onClick = onContinueGoogleClick
                ) {
                    Icon(painter = painterResource(
                        id = R.drawable.google),
                        contentDescription = null,
                        tint = Color.Unspecified
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(id = R.string.continue_with_google),
                        style = PoppinsRegular18,
                        color = GrayNo4
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Divider(
                        modifier = Modifier.weight(1f),
                        color = AutumnAvenue,
                        thickness = 1.dp
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = stringResource(id = R.string.OR),
                        style = PoppinsRegular14,
                        color = Tabasco
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Divider(
                        modifier = Modifier.weight(1f),
                        color = AutumnAvenue,
                        thickness = 1.dp
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                RoundedCornerShapeButton(
                    modifier = Modifier
                        .height(59.dp)
                        .fillMaxWidth(),
                    onClick = onContinueEmailClick
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.email),
                        contentDescription = null,
                        tint = Color.Unspecified
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(id = R.string.continue_with_email),
                        style = PoppinsRegular18,
                        color = GrayNo4
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                ClickableText(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    text = annotatedString,
                    style = PoppinsRegular14.copy(color = GrayNo4),
                    onClick = { offset ->
                        annotatedString.getStringAnnotations(offset, offset)
                            .firstOrNull()?.let {
                                if (it.item in signUpSpanText) onSignUpClick()
                            }
                    }
                )
            }
            Spacer(modifier = Modifier.height(5.dp))
            Image(
                modifier = Modifier.fillMaxWidth(), //TODO: Move image down a little bit so is not cut by the upper column
                contentScale = ContentScale.FillWidth,
                painter = painterResource(id = R.drawable.new_friends_image),
                contentDescription = null
            )
        }
    }
}

@Preview(
    showBackground = true,
    backgroundColor = 0xFFFFF7DA
)
@Composable
fun SignUpScreenPreview() {
    PhonePreviewAppTheme {
        LastStepScreen(
            state = AddAdState(),
            onEvent = { },
            onBackClick = { },
            onCloseClick = { },
            onContinueFacebookClick = { },
            onContinueGoogleClick = { },
            onContinueEmailClick = { },
            onSignUpClick = { }
        )
    }
}
