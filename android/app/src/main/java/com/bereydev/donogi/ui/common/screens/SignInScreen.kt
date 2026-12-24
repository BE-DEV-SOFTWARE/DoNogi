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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.BuildConfig
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.common.components.CommonOutlinedTextField
import com.bereydev.donogi.ui.common.components.HeaderComponent
import com.bereydev.donogi.ui.extensions.buildSpannable
import com.bereydev.donogi.ui.theme.BrownishRed
import com.bereydev.donogi.ui.theme.DoombullBrown
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.Percentage
import com.bereydev.donogi.ui.theme.PoppinsRegular14
import com.bereydev.donogi.ui.theme.PoppinsRegular16
import com.bereydev.donogi.ui.theme.PoppinsRegular18
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme
import com.bereydev.donogi.utils.openBrowser

private val widthPercentage = Percentage.percent_90

@Composable
fun SignInScreen(
    state: SignInState,
    onEvent: (event: SignInEvent) -> Unit,
    onBackArrowClick: () -> Unit,
    onCloseClick: () -> Unit,
    onLoggedIn: () -> Unit,
) {
    LaunchedEffect(state.isLoggedIn) {
        if (state.isLoggedIn) {
            onLoggedIn.invoke()
        }
    }

    HeaderComponent(
        title = stringResource(id = R.string.log_in),
        onBackArrowClick = onBackArrowClick,
        onCloseClick = onCloseClick,
        bottomButtonEnabled = !state.isLoading,
        bottomButtonText = stringResource(
            id = if (state.isCodeSent) R.string.log_in else R.string.send_me_a_code
        ),
        onBottomButtonClick = {
            onEvent(SignInEvent.OnContinueClick)
        }
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                modifier = Modifier.fillMaxWidth(widthPercentage),
                textAlign = TextAlign.Start,
                text = if (state.isCodeSent) {
                    stringResource(R.string.enter_code_info, state.email)
                } else {
                    stringResource(R.string.sign_in_screen_info)
                },
                style = PoppinsRegular18,
                color = GrayNo4
            )
            Spacer(modifier = Modifier.height(24.dp))
            Box {
                Column {
                    if (state.isCodeSent) {
                        CommonOutlinedTextField(
                            modifier = Modifier.fillMaxWidth(widthPercentage),
                            value = state.code,
                            textStyle = PoppinsRegular16,
                            placeHolderLabel = stringResource(id = R.string.six_digit_code),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number
                            ),
                            onValueChange = {
                                onEvent(SignInEvent.OnCodeChange(it))
                            },
                            error = state.error?.asString(),
                            enabled = !state.isLoading
                        )
                    } else {
                        CommonOutlinedTextField(
                            modifier = Modifier.fillMaxWidth(widthPercentage),
                            value = state.email,
                            textStyle = PoppinsRegular16,
                            placeHolderLabel = stringResource(id = R.string.your_email),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email
                            ),
                            onValueChange = {
                                onEvent(SignInEvent.OnEmailChange(it))
                            },
                            error = state.error?.asString(),
                            enabled = !state.isLoading
                        )
                    }
                }
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center), color = DoombullBrown
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (state.isCodeSent) {
                TextButton(
                    enabled = !state.isLoading,
                    onClick = {
                        onEvent(SignInEvent.OnChangeEmailClick)
                    }
                ) {
                    Text(
                        text = stringResource(id = R.string.use_another_email),
                        style = PoppinsRegular14.copy(color = BrownishRed, fontWeight = FontWeight.Bold),
                        textDecoration = TextDecoration.Underline
                    )
                }
            } else {
                AgreementsText(modifier = Modifier.fillMaxWidth(widthPercentage))
            }
            Spacer(modifier = Modifier.weight(1f))
            Image(
                painter = painterResource(id = R.drawable.dog_with_paws),
                contentDescription = null
            )
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun AgreementsText(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val termsSpanText = stringResource(id = R.string.terms_and_conditions_span).split(" ")
    val privacySpanText = stringResource(id = R.string.privacy_policy_span).split(" ")
    val text = stringResource(id = R.string.by_clicking_continue_you_accept).buildSpannable(
        spanTexts = termsSpanText + privacySpanText,
        spanTextStyle = PoppinsRegular14.copy(color = BrownishRed, fontWeight = FontWeight.Bold)
    )
    ClickableText(
        modifier = modifier,
        text = text,
        style = PoppinsRegular14.copy(color = GrayNo4, textAlign = TextAlign.Start),
        onClick = { offset ->
            text.getStringAnnotations(offset, offset).firstOrNull()?.let {
                when (it.item) {
                    in termsSpanText -> context.openBrowser(BuildConfig.TERMS_AND_CONDITIONS_URL)
                    in privacySpanText -> context.openBrowser(BuildConfig.PRIVACY_POLICY_URL)
                }
            }
        }
    )
}

@Preview(
    showBackground = true,
    backgroundColor = 0xFFFFF7DA
)
@Composable
fun SignInScreenPreview() {
    PhonePreviewAppTheme {
        SignInScreen(
            state = SignInState(),
            onEvent = {},
            onBackArrowClick = { },
            onCloseClick = { },
            onLoggedIn = {}
        )
    }
}
