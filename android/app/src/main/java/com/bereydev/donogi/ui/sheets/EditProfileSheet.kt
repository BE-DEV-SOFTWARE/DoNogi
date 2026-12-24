package com.bereydev.donogi.ui.sheets

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.common.components.CommonOutlinedTextField
import com.bereydev.donogi.ui.common.components.GradientMaterialButtonV2
import com.bereydev.donogi.ui.common.components.PasswordOutlinedTextField
import com.bereydev.donogi.ui.theme.Dimensions
import com.bereydev.donogi.ui.theme.DynamicBlack
import com.bereydev.donogi.ui.theme.Percentage
import com.bereydev.donogi.ui.theme.PoppinsBold24
import com.bereydev.donogi.ui.theme.PoppinsRegular20
import com.bereydev.donogi.ui.theme.PoppinsSemiBold16
import com.bereydev.donogi.ui.theme.Spacing

private val commonSheetWidthPercentage = Percentage.percent_90

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPasswordSheet(
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    onDismissRequest: () -> Unit,
    onChangePasswordClick: (newPassword: String) -> Unit
) {
    val currentPasswordState = rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue())
    }
    val confirmPasswordState = rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue())
    }

    val enableChangePassword by remember {
        derivedStateOf {
            currentPasswordState.value.text.isBlank().not()
                    && currentPasswordState.value.text == confirmPasswordState.value.text
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = Color.White,
        modifier = modifier,
        shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(commonSheetWidthPercentage)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(R.string.new_password),
                style = PoppinsBold24,
                color = DynamicBlack
            )
            Spacer(modifier = Modifier.height(Spacing.spacing06))
            Text(
                text = stringResource(R.string.current_password),
                style = PoppinsSemiBold16,
                color = DynamicBlack,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(Spacing.spacing08))
            PasswordOutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                passwordText = currentPasswordState.value.text,
                onValueChange = {
                    currentPasswordState.value = TextFieldValue(it)
                }
            )
            Spacer(modifier = Modifier.height(Spacing.spacing08))
            Text(
                text = stringResource(R.string.new_password),
                style = PoppinsSemiBold16,
                color = DynamicBlack,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(Spacing.spacing08))
            PasswordOutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                passwordText = confirmPasswordState.value.text,
                onValueChange = {
                    confirmPasswordState.value = TextFieldValue(it)
                }
            )
            Spacer(modifier = Modifier.height(Spacing.spacing06))
            GradientMaterialButtonV2(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = Spacing.spacing06, end = Spacing.spacing06),
                enabled = enableChangePassword,
                elevation = Dimensions.CommonElevation,
                onClick = {
                    onChangePasswordClick.invoke(confirmPasswordState.value.text)
                    onDismissRequest.invoke()
                }
            ) {
                Text(
                    text = stringResource(R.string.change_my_password),
                    style = PoppinsRegular20,
                    fontWeight = FontWeight.SemiBold,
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
fun EditEmailSheet(
    email: String,
    emailToUpdate: String,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false),
    onDismissRequest: () -> Unit,
    onChangeEmailClick: (newEmail: String) -> Unit,
    onEmailInputChange: (input: String) -> Unit
) {
    val currentEmail = rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(email))
    }
    val newEmail = rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(emailToUpdate))
    }

    val enableChangeEmail by remember {
        derivedStateOf {
            newEmail.value.text.isBlank().not()
                    && currentEmail.value != newEmail.value
                    && Patterns.EMAIL_ADDRESS.matcher(newEmail.value.text).matches()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = Color.White,
        modifier = modifier,
        shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp),
        //properties = ModalBottomSheetDefaults.properties()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(commonSheetWidthPercentage)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(R.string.change_email),
                style = PoppinsBold24,
                color = DynamicBlack
            )
            Spacer(modifier = Modifier.height(Spacing.spacing06))
            Text(
                text = stringResource(R.string.current_email),
                style = PoppinsSemiBold16,
                color = DynamicBlack,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(Spacing.spacing08))
            CommonOutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = email,
                onValueChange = {},
                placeHolderLabel = stringResource(R.string.your_email),
                enabled = false
            )
            Spacer(modifier = Modifier.height(Spacing.spacing08))
            Text(
                text = stringResource(R.string.new_email),
                style = PoppinsSemiBold16,
                color = DynamicBlack,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(Spacing.spacing08))
            CommonOutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = emailToUpdate,
                onValueChange = {
                    newEmail.value = TextFieldValue(it)
                    onEmailInputChange.invoke(it)
                },
                placeHolderLabel = stringResource(R.string.your_email),
                enabled = true
            )
            Spacer(modifier = Modifier.height(Spacing.spacing06))
            GradientMaterialButtonV2(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = Spacing.spacing06, end = Spacing.spacing06),
                enabled = enableChangeEmail,
                elevation = Dimensions.CommonElevation,
                onClick = {
                    onChangeEmailClick.invoke(newEmail.value.text)
                    onDismissRequest.invoke()
                }
            ) {
                Text(
                    text = stringResource(R.string.send_confirmation_email),
                    style = PoppinsRegular20,
                    fontWeight = FontWeight.SemiBold,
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
