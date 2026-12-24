package com.bereydev.donogi.ui.profile.editprofile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.common.components.DoNogiGlobalStateScreenWrapper
import com.bereydev.donogi.ui.common.components.EditTrailingIcon
import com.bereydev.donogi.ui.common.components.HeaderComponent
import com.bereydev.donogi.ui.extensions.clickableWithoutIndication
import com.bereydev.donogi.ui.sheets.ChangeNicknameSheet
import com.bereydev.donogi.ui.sheets.EditEmailSheet
import com.bereydev.donogi.ui.sheets.EditPasswordSheet
import com.bereydev.donogi.ui.theme.Cornsilk
import com.bereydev.donogi.ui.theme.DynamicBlack
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.Percentage
import com.bereydev.donogi.ui.theme.PoppinsRegular16
import com.bereydev.donogi.ui.theme.Spacing
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme

private val widthPercentage = Percentage.percent_90

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    editProfileState: EditProfileState,
    modifier: Modifier = Modifier,
    onBackArrowClick: () -> Unit,
    onGenerateUniqueUsernameClick: () -> Unit,
    onPasswordFieldUpdated: (String) -> Unit,
    onEmailUpdated: (String) -> Unit,
    onCreateAccountClick: () -> Unit,
    onLoginClick: () -> Unit,
    onNicknameInput: (input: String) -> Unit,
    onEmailInputChange: (input: String) -> Unit,
    onSaveNicknameClick: (String) -> Unit
) {
    val passwordSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val emailSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showEditPasswordSheet by remember { mutableStateOf(false) }
    var showEditEmailSheet by remember { mutableStateOf(false) }
    var showChangeNicknameSheet by remember { mutableStateOf(false) }

    val (isError, isLoading, username, newNickname, email, newEmail, passwordPlaceholder, isUserLoggedIn) = editProfileState

    DoNogiGlobalStateScreenWrapper(
        showError = isError,
        backButtonVisible = true,
        navBarShown = false,
        onBackButtonClick = onBackArrowClick,
        showAuthError = editProfileState.isUserLoggedIn.not(),
        showLoading = isLoading,
        onLoginClick = onLoginClick,
        onCreateAccountClick = onCreateAccountClick,
        doExtraOnError = {
            showEditPasswordSheet = false
            showEditEmailSheet = false
            showChangeNicknameSheet = false
        }
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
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

//                    UsernameTextField(
//                        modifier = Modifier.fillMaxWidth(widthPercentage),
//                        username = username,
//                        onGenerateClick = {
//                            // showChangeNicknameSheet
//                            showChangeNicknameSheet = true
//                        }
//                    )
//
//                    Spacer(modifier = Modifier.height(Spacing.spacing04))

                    PasswordTextField(
                        password = passwordPlaceholder,
                        modifier = Modifier.fillMaxWidth(widthPercentage),
                        onIconClick = {
                            showEditPasswordSheet = true
                        }
                    )
                    Spacer(modifier = Modifier.height(Spacing.spacing04))
                    EmailTextField(
                        email = email,
                        modifier = Modifier.fillMaxWidth(widthPercentage),
                        onIconClick = {
                            showEditEmailSheet = true
                        }
                    )

                    when {
                        showEditPasswordSheet -> {
                            EditPasswordSheet(
                                sheetState = passwordSheetState,
                                onDismissRequest = {
                                    showEditPasswordSheet = false
                                },
                                onChangePasswordClick = { newPassword ->
                                    // update fields here to prepare for save
                                    onPasswordFieldUpdated.invoke(newPassword)
                                    // currentPassword = newPassword
                                }
                            )
                        }
                        showEditEmailSheet -> {
                            EditEmailSheet(
                                email = email,
                                emailToUpdate = newEmail.orEmpty(),
                                sheetState = emailSheetState,
                                onDismissRequest = {
                                    showEditEmailSheet = false
                                },
                                onChangeEmailClick = onEmailUpdated,
                                onEmailInputChange = onEmailInputChange
                            )
                        }
                        showChangeNicknameSheet -> {
                            ChangeNicknameSheet(
                                nickname = username,
                                newUpdatedNickname = newNickname.orEmpty(),
                                sheetState = emailSheetState,
                                onDismissRequest = {
                                    showChangeNicknameSheet = false
                                },
                                onGenerateNicknameClick = onGenerateUniqueUsernameClick,
                                onNicknameInput = onNicknameInput,
                                onSaveClick = { newNickname ->
                                    onSaveNicknameClick.invoke(newNickname)
                                },
                                isLoading = isLoading
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UsernameTextField(
    modifier: Modifier = Modifier,
    username: String,
    onGenerateClick: () -> Unit
) {
    OutlinedTextField(
        value = username,
        textStyle = PoppinsRegular16,
        placeholder = {
            Text(text = stringResource(id = R.string.change_nickname))
        },
        onValueChange = { },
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
        trailingIcon = {
            EditTrailingIcon(
                modifier = Modifier.padding(end = Spacing.spacing06),
                onClick = onGenerateClick
            )
        },
        enabled = false
    )
}

@Composable
private fun PasswordTextField(
    password: String,
    modifier: Modifier = Modifier,
    onIconClick: () -> Unit
) {
    OutlinedTextField(
        value = password,
        textStyle = PoppinsRegular16,
        placeholder = {
            Text(text = "Password")
        },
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
        trailingIcon = {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.pen_regular),
                contentDescription = "edit profile",
                modifier = Modifier
                    .padding(end = Spacing.spacing06)
                    .clickableWithoutIndication {
                        onIconClick.invoke()
                    }
            )
        },
        visualTransformation = PasswordVisualTransformation(),
        enabled = false
    )
}

@Composable
private fun EmailTextField(
    modifier: Modifier = Modifier,
    email: String,
    onIconClick: () -> Unit
) {
    OutlinedTextField(
        value = email,
        textStyle = PoppinsRegular16,
        placeholder = {
            Text(text = "Change email")
        },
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
        trailingIcon = {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.pen_regular),
                contentDescription = "edit profile",
                modifier = Modifier
                    .padding(end = Spacing.spacing06)
                    .clickableWithoutIndication {
                        onIconClick.invoke()
                    }
            )
        },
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
            editProfileState = EditProfileState(),
            onBackArrowClick = {},
            onPasswordFieldUpdated = {},
            onEmailInputChange = {},
            onNicknameInput = {},
            onCreateAccountClick = {},
            onLoginClick = {},
            onEmailUpdated = {},
            onGenerateUniqueUsernameClick = {},
            onSaveNicknameClick = {}
        )
    }
}
