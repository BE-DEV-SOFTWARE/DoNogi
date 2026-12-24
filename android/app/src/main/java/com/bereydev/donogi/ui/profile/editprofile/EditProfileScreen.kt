package com.bereydev.donogi.ui.profile.editprofile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.common.components.DoNogiGlobalStateScreenWrapper
import com.bereydev.donogi.ui.common.components.HeaderComponent
import com.bereydev.donogi.ui.theme.Cornsilk
import com.bereydev.donogi.ui.theme.DynamicBlack
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.Percentage
import com.bereydev.donogi.ui.theme.PoppinsRegular16
import com.bereydev.donogi.ui.theme.Spacing
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme

private val widthPercentage = Percentage.percent_90

@Composable
fun EditProfileScreen(
    editProfileState: EditProfileState,
    modifier: Modifier = Modifier,
    onBackArrowClick: () -> Unit,
    onLoginClick: () -> Unit
) {
    DoNogiGlobalStateScreenWrapper(
        showError = editProfileState.isError,
        backButtonVisible = true,
        navBarShown = false,
        onBackButtonClick = onBackArrowClick,
        showAuthError = editProfileState.isUserLoggedIn.not(),
        showLoading = editProfileState.isLoading,
        onLoginClick = onLoginClick
    ) {
        HeaderComponent(
            title = stringResource(R.string.edit_profile),
            closeButtonVisible = false,
            onBackArrowClick = onBackArrowClick,
            bottomButtonText = stringResource(R.string.go_back),
            bottomButtonVisible = true,
            bottomButtonEnabled = true,
            onBottomButtonClick = onBackArrowClick
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 4.dp)
                    .then(modifier),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.height(Spacing.spacing08))
                ReadOnlyTextField(
                    value = editProfileState.username,
                    modifier = Modifier.fillMaxWidth(widthPercentage)
                )
                Spacer(modifier = Modifier.height(Spacing.spacing04))
                ReadOnlyTextField(
                    value = editProfileState.email,
                    modifier = Modifier.fillMaxWidth(widthPercentage)
                )
            }
        }
    }
}

@Composable
private fun ReadOnlyTextField(
    value: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        textStyle = PoppinsRegular16,
        onValueChange = {},
        modifier = modifier
            .shadow(
                elevation = 21.dp,
                shape = CircleShape,
            )
            .background(
                color = Color.White,
                shape = CircleShape,
            ),
        shape = RoundedCornerShape(25.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color.White,
            unfocusedBorderColor = Color.White,
            cursorColor = DynamicBlack,
            disabledTrailingIconColor = Color.Unspecified,
            disabledTextColor = GrayNo4
        ),
        enabled = false
    )
}

@Preview
@Composable
fun EditProfileScreenPreview() {
    PhonePreviewAppTheme(
        previewBackgroundColor = Cornsilk
    ) {
        EditProfileScreen(
            editProfileState = EditProfileState(
                username = "SzybkiPies042",
                email = "ania@example.com"
            ),
            onBackArrowClick = {},
            onLoginClick = {}
        )
    }
}
