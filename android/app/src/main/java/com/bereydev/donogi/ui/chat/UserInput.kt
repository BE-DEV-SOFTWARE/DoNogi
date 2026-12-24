package com.bereydev.donogi.ui.chat

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.extensions.clickableWithoutIndication
import com.bereydev.donogi.ui.theme.GrayNo3
import com.bereydev.donogi.ui.theme.PoppinsRegular16
import com.bereydev.donogi.ui.theme.PrimaryGradientBrush
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme

private val inputShape = RoundedCornerShape(topStart = 25.dp, bottomStart = 25.dp)
@Composable
fun UserInputDoNogi(
    onMessageSent: (String) -> Unit,
    modifier: Modifier = Modifier,
    resetScroll: () -> Unit = {},
    focusRequester: FocusRequester = FocusRequester()
) {
    var currentInputSelector by rememberSaveable { mutableStateOf(InputSelector.NONE) }
    val dismissKeyboard = { currentInputSelector = InputSelector.NONE }

    // Intercept back navigation if there's a InputSelector visible
    if (currentInputSelector != InputSelector.NONE) {
        BackHandler(onBack = dismissKeyboard)
    }

    var textState by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue())
    }

    // Used to decide if the keyboard should be shown
    var textFieldFocusState by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .height(54.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .border(width = 1.dp, color = GrayNo3, shape = inputShape)
                .background(color = Color.White, shape = inputShape),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.width(20.dp))
            UserInputTextDoNogi(
                textFieldValue = textState,
                onTextChanged = { textState = it },
                keyboardActions = KeyboardActions(
                    onSend = {
                        onMessageSent.invoke(textState.text)
                    }
                ),
                // Only show the keyboard if there's no input selector and text field has focus
                keyboardShown = currentInputSelector == InputSelector.NONE && textFieldFocusState,
                // Close extended selector if text field receives focus
                onTextFieldFocused = { focused ->
                    if (focused) {
                        currentInputSelector = InputSelector.NONE
                        resetScroll()
                    }
                    textFieldFocusState = focused
                },
                focusState = textFieldFocusState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .height(54.dp),
                focusRequester = focusRequester
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .background(
                    brush = PrimaryGradientBrush,
                    shape = RoundedCornerShape(topEnd = 25.dp, bottomEnd = 25.dp)
                )
                .clickableWithoutIndication {
                    onMessageSent.invoke(textState.text)
                    // Reset text field and close keyboard
                    textState = TextFieldValue()
                    // Move scroll to bottom
                    resetScroll()
                    dismissKeyboard()
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.send_message),
                contentDescription = "send",
                tint = Color.White,
                modifier = Modifier.padding(vertical = 16.dp, horizontal = 20.dp)
            )
        }
    }
}

@Composable
private fun UserInputTextDoNogi(
    keyboardType: KeyboardType = KeyboardType.Text,
    keyboardActions: KeyboardActions = KeyboardActions(),
    onTextChanged: (TextFieldValue) -> Unit,
    textFieldValue: TextFieldValue,
    keyboardShown: Boolean,
    onTextFieldFocused: (Boolean) -> Unit,
    focusState: Boolean,
    modifier: Modifier,
    focusRequester: FocusRequester
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.CenterStart
    ) {
        UserInputTextFieldDoNogi(
            textFieldValue = textFieldValue,
            onTextChanged = onTextChanged,
            onTextFieldFocused = onTextFieldFocused,
            keyboardType = keyboardType,
            keyboardActions = keyboardActions,
            focusState = focusState,
            modifier = Modifier,
            focusRequester = focusRequester
        )
    }
}

@Composable
private fun BoxScope.UserInputTextFieldDoNogi(
    textFieldValue: TextFieldValue,
    onTextChanged: (TextFieldValue) -> Unit,
    onTextFieldFocused: (Boolean) -> Unit,
    keyboardType: KeyboardType,
    keyboardActions: KeyboardActions,
    focusState: Boolean,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester
) {
    var lastFocusState by remember { mutableStateOf(false) }
    BasicTextField(
        value = textFieldValue,
        onValueChange = { onTextChanged(it) },
        modifier = modifier
            .fillMaxWidth()
            .align(Alignment.CenterStart)
            .onFocusChanged { state ->
                if (lastFocusState != state.isFocused) {
                    onTextFieldFocused(state.isFocused)
                }
                lastFocusState = state.isFocused
            }
            .focusRequester(focusRequester),
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = ImeAction.Send
        ),
        keyboardActions = keyboardActions,
        maxLines = 1,
        cursorBrush = SolidColor(LocalContentColor.current),
        textStyle = LocalTextStyle.current.copy(color = Color.Black)
    )

    if (textFieldValue.text.isEmpty() && !focusState) {
        Text(
            text = stringResource(R.string.chat_message_input_placeholder),
            color = GrayNo3,
            style = PoppinsRegular16,
            modifier = Modifier.align(Alignment.CenterStart)
        )
    }
}

@Preview
@Composable
fun UserInputDoNogiPreview() {
    PhonePreviewAppTheme {
        UserInputDoNogi({})
    }
}
