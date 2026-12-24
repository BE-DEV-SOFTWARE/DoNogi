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
fun SignUpScreen(
    state: SignUpState,
    onEvent: (SignUpEvent) -> Unit,
    onLoggedIn: () -> Unit,
    onBackArrowClick: () -> Unit,
    onCloseClick: () -> Unit,
    onLoginClick: () -> Unit
) {

    LaunchedEffect(state.isLoggedIn) {
        if (state.isLoggedIn) {
            onLoggedIn.invoke()
        }
    }

    val loginSpanText = stringResource(id = R.string.login)
    val loginAnnotatedString = stringResource(id = R.string.already_have_account_login).buildSpannable(
        spanTexts = loginSpanText.split(" "),
        spanTextStyle = PoppinsRegular14.copy(color = BrownishRed, fontWeight = FontWeight.Bold)
    )

    val termsAndConditionsSpanText = stringResource(id = R.string.terms_and_conditions_span)
    val privacyPolicySpanText = stringResource(id = R.string.privacy_policy_span)
    val termsConditionsPrivacyAnnotatedString =
        stringResource(id = R.string.by_clicking_continue_you_accept).buildSpannable(
            spanTexts = listOf(termsAndConditionsSpanText, privacyPolicySpanText),
            spanTextStyle = PoppinsRegular14.copy(color = BrownishRed, fontWeight = FontWeight.Bold)
        )

    HeaderComponent(
        title = stringResource(id = R.string.sign_up),
        onBackArrowClick = onBackArrowClick,
        onCloseClick = onCloseClick,
        bottomButtonEnabled = true,
        onBottomButtonClick = {
            onEvent(SignUpEvent.OnContinueClick)
        }
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    modifier = Modifier.fillMaxWidth(widthPercentage),
                    text = stringResource(R.string.sign_up_screen_info),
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
                                onEvent(SignUpEvent.OnUserEmailChange(it))
                            },
                            error = state.emailError?.asString(),
                            enabled = !state.isLoading
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        PasswordOutlinedTextField(
                            modifier = Modifier.fillMaxWidth(widthPercentage),
                            passwordText = state.userPassword,
                            onValueChange = {
                                onEvent(SignUpEvent.OnUserPasswordChange(it))
                            },
                            onKeyboardActionClick = {
                                onEvent(SignUpEvent.OnContinueClick)
                            },
                            error = state.passwordError?.asString(),
                            enabled = !state.isLoading
                        )
                    }
                    if(state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center), color = DoombullBrown
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                ClickableText(
                    modifier = Modifier.fillMaxWidth(widthPercentage),
                    text = loginAnnotatedString,
                    style = PoppinsRegular14.copy(color = GrayNo4, textAlign = TextAlign.Start),
                    onClick = { offset ->
                        loginAnnotatedString.getStringAnnotations(offset, offset)
                            .firstOrNull()?.let {
                                if (it.item in loginSpanText) onLoginClick()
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
fun SignUpScreenPreview() {
    PhonePreviewAppTheme {
        SignUpScreen(
            state = SignUpState(),
            onEvent = {},
            onLoggedIn = {},
            onBackArrowClick = { },
            onCloseClick = {  },
            onLoginClick = {  }
        )
    }
}
