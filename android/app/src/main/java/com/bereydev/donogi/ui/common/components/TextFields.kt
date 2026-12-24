package com.bereydev.donogi.ui.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.R.drawable
import com.bereydev.donogi.R.string
import com.bereydev.donogi.ui.extensions.clickableWithoutIndication
import com.bereydev.donogi.ui.theme.DoombullBrown
import com.bereydev.donogi.ui.theme.GrayNo1
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.LightStone
import com.bereydev.donogi.ui.theme.PoppinsRegular12
import com.bereydev.donogi.ui.theme.PoppinsRegular16
import com.bereydev.donogi.ui.theme.Spacing
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme

@Composable
fun PasswordOutlinedTextField(
    modifier: Modifier = Modifier,
    passwordText: String,
    onValueChange: (String) -> Unit,
    error: String? = null,
    enabled: Boolean = true,
    onKeyboardActionClick: () -> Unit = {}
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    var passwordVisibility by remember { mutableStateOf(false) }
    val visualTransformation = if (passwordVisibility) {
        VisualTransformation.None
    } else {
        PasswordVisualTransformation()
    }

    CommonOutlinedTextField(
        modifier = modifier,
        value = passwordText,
        textStyle = PoppinsRegular16,
        placeHolderLabel = stringResource(id = string.password),
        keyboardOptions = KeyboardOptions.Default.copy(
            keyboardType = KeyboardType.Password
        ),
        keyboardActions = KeyboardActions(onDone = {
            onKeyboardActionClick()
            keyboardController?.hide()
        }),
        onValueChange = {
            onValueChange(it)
        },
        trailingIcon = {
            if(passwordText.isNotEmpty()) {
                if (passwordVisibility) {
                    Icon(
                        painter = painterResource(id = drawable.eye_slash),
                        contentDescription = null,
                        modifier = Modifier
                            .padding(end = Spacing.spacing06)
                            .clickableWithoutIndication { passwordVisibility = false },
                        tint = Color.Unspecified
                    )
                } else {
                    Icon(
                        painter = painterResource(id = drawable.eye),
                        contentDescription = null,
                        modifier = Modifier
                            .padding(end = Spacing.spacing06)
                            .clickableWithoutIndication { passwordVisibility = true },
                        tint = Color.Unspecified
                    )
                }
            }
        },
        visualTransformation = visualTransformation,
        error = error,
        enabled = enabled
    )
}

@Composable
fun CommonOutlinedTextField(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    textStyle: TextStyle = PoppinsRegular16,
    errorStyle: TextStyle = PoppinsRegular12.copy(
        color = Color.Red
    ),
    placeHolderLabel: String,
    trailingIcon: @Composable (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    error: String? = null,
    enabled: Boolean = true
) {
    Column {
        OutlinedTextField(
            value = value,
            textStyle = textStyle,
            placeholder = {
                Text(
                    text = placeHolderLabel,
                    style = textStyle,
                    color = GrayNo4
                )
            },
            onValueChange = onValueChange,
            modifier = modifier
                .shadow(
                    elevation = if(enabled) 21.dp else 0.dp,
                    shape = RoundedCornerShape(25.dp)
                ),
            shape = RoundedCornerShape(25.dp),
            colors = OutlinedTextFieldDefaults.doNogiDefaultColors(),
            trailingIcon = trailingIcon,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            visualTransformation = visualTransformation,
            enabled = enabled,
            singleLine = true,
            isError = error != null,
        )
        error?.let {
            Text(
                modifier = Modifier.padding(start = 10.dp, top = 5.dp),
                text = it,
                style = errorStyle
            )
        }
    }
}

@Composable
fun OutlinedTextFieldDefaults.doNogiDefaultColors() = colors(
    focusedTextColor = GrayNo4,
    unfocusedTextColor = GrayNo4,
    disabledTextColor = GrayNo4,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    disabledContainerColor = GrayNo1,
    focusedBorderColor = Color.Transparent,
    unfocusedBorderColor = Color.Transparent,
    disabledBorderColor = Color.White,
    cursorColor = GrayNo4,
    selectionColors = TextSelectionColors(
        handleColor = DoombullBrown,
        backgroundColor = LightStone
    ),
    disabledTrailingIconColor = Color.Unspecified,
    focusedTrailingIconColor = Color.Unspecified,
    unfocusedTrailingIconColor = Color.Unspecified,
    errorContainerColor = Color.White
)

@Preview
@Composable
fun CommonOutlinedTextFieldPreview() {
    PhonePreviewAppTheme {
        var textField by remember { mutableStateOf("") }
        Box(modifier = Modifier.background(Color.White)) {
            CommonOutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = textField,
                onValueChange = {
                    textField = it
                },
                placeHolderLabel = "Placeholder",
                trailingIcon = {
                    GenerateTrailingIcon(
                        modifier = Modifier.padding(end = 24.dp)
                    ) {}
                }
            )
        }
    }
}

@Preview(
    showBackground = true,
    backgroundColor = 0xFFFFF7DA
)
@Composable
fun CommonOutlinedTextFieldWithErrorPreview() {
    PhonePreviewAppTheme {
        var textField by remember { mutableStateOf("") }
        Box(modifier = Modifier.background(Color.White)) {
            CommonOutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = textField,
                onValueChange = {
                    textField = it
                },
                placeHolderLabel = "Placeholder",
                trailingIcon = {
                    GenerateTrailingIcon(
                        modifier = Modifier.padding(end = 24.dp)
                    ) {}
                },
                error = "This field cannot be empty"
            )
        }
    }
}

@Preview
@Composable
fun PasswordOutlinedTextFieldPreview() {
    PhonePreviewAppTheme {
        var textField by remember { mutableStateOf("") }
        Box(modifier = Modifier.background(Color.White)) {
            PasswordOutlinedTextField(
                passwordText = textField,
                onValueChange = {
                    textField = it
                }
            )
        }
    }
}
