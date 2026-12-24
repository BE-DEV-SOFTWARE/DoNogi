package com.bereydev.donogi.ui.common.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.common.components.CommonOutlinedTextField
import com.bereydev.donogi.ui.common.components.HeaderComponent
import com.bereydev.donogi.ui.common.components.PasswordOutlinedTextField
import com.bereydev.donogi.ui.extensions.buildSpannable
import com.bereydev.donogi.ui.theme.BrownishRed
import com.bereydev.donogi.ui.theme.DoombullBrown
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.Percentage
import com.bereydev.donogi.ui.theme.PoppinsRegular14
import com.bereydev.donogi.ui.theme.PoppinsRegular16
import com.bereydev.donogi.ui.theme.PoppinsRegular18
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme

private val widthPercentage = Percentage.percent_90
@Composable
fun SignInScreen(
    state: SignInState,
    onEvent: (event: SignInEvent) -> Unit,
    onBackArrowClick: () -> Unit,
    onCloseClick: () -> Unit,
    onSignUpClick: () -> Unit,
    onLoggedIn: () -> Unit,
) {
    val signUpSpanText = stringResource(id = R.string.sign_up_span).split(" ")
    val annotatedString = stringResource(id = R.string.you_dont_have_account_sign_up).buildSpannable(
        spanTexts = signUpSpanText,
        spanTextStyle = PoppinsRegular14.copy(color = BrownishRed, fontWeight = FontWeight.Bold)
    )

    LaunchedEffect(state.isLoggedIn) {
        if (state.isLoggedIn) {
            onLoggedIn.invoke()
        }
    }

    HeaderComponent(
        title = stringResource(id = R.string.sign_in),
        onBackArrowClick = onBackArrowClick,
        onCloseClick = onCloseClick,
        bottomButtonEnabled = true,
        bottomButtonText = stringResource(id = R.string.log_in),
        onBottomButtonClick = {
            onEvent(SignInEvent.OnLoginClick)
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    modifier = Modifier.fillMaxWidth(widthPercentage),
                    textAlign = TextAlign.Start,
                    text = stringResource(R.string.sign_in_screen_info),
                    style = PoppinsRegular18,
                    color = GrayNo4
                )
                Spacer(modifier = Modifier.height(24.dp))
                Box {
                    Column {
                        CommonOutlinedTextField(
                            modifier = Modifier.fillMaxWidth(widthPercentage),
                            value = state.userEmail,
                            textStyle = PoppinsRegular16,
                            placeHolderLabel = stringResource(id = R.string.your_email),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email
                            ),
                            onValueChange = {
                                onEvent(SignInEvent.OnUserEmailChange(it))
                            },
                            error = state.emailError?.asString(),
                            enabled = !state.isLoading
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        PasswordOutlinedTextField(
                            modifier = Modifier.fillMaxWidth(widthPercentage),
                            passwordText = state.userPassword,
                            onValueChange = {
                                onEvent(SignInEvent.OnUserPasswordChange(it))
                            },
                            onKeyboardActionClick = {
                                onEvent(SignInEvent.OnLoginClick)
                            },
                            error = state.passwordError?.asString(),
                            enabled = !state.isLoading
                        )
                    }
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center), color = DoombullBrown
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                ClickableText(
                    modifier = Modifier
                        .fillMaxWidth(widthPercentage),
                    text = annotatedString,
                    style = PoppinsRegular14.copy(color = GrayNo4, textAlign = TextAlign.Start),
                    onClick = { offset ->
                        annotatedString.getStringAnnotations(offset, offset)
                            .firstOrNull()?.let {
                                if (it.item in signUpSpanText) onSignUpClick()
                            }
                    }
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Image(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                painter = painterResource(id = R.drawable.dog_with_paws),
                contentDescription = null
            )
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Preview(
    showBackground = true,
    backgroundColor = 0xFFFFF7DA
)
@Composable
fun SignIpScreenPreview() {
    PhonePreviewAppTheme {
        SignInScreen(
            state = SignInState(),
            onEvent = {},
            onBackArrowClick = { },
            onCloseClick = { },
            onSignUpClick = { },
            onLoggedIn = {}
        )
    }
}
