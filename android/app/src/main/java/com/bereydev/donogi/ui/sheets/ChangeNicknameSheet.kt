package com.bereydev.donogi.ui.sheets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.common.components.CommonOutlinedTextField
import com.bereydev.donogi.ui.common.components.GradientMaterialButtonV2
import com.bereydev.donogi.ui.common.components.GradientText
import com.bereydev.donogi.ui.common.components.RoundedCornerShapeButton
import com.bereydev.donogi.ui.theme.Dimensions
import com.bereydev.donogi.ui.theme.DynamicBlack
import com.bereydev.donogi.ui.theme.GrayNo1
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.Percentage
import com.bereydev.donogi.ui.theme.PoppinsBold24
import com.bereydev.donogi.ui.theme.PoppinsMedium15
import com.bereydev.donogi.ui.theme.PoppinsRegular14
import com.bereydev.donogi.ui.theme.PoppinsRegular20
import com.bereydev.donogi.ui.theme.PoppinsSemiBold16
import com.bereydev.donogi.ui.theme.Spacing
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme
import kotlinx.coroutines.launch

private val commonSheetWidthPercentage = Percentage.percent_90

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangeNicknameSheet(
    nickname: String,
    newUpdatedNickname: String,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    onDismissRequest: () -> Unit,
    onGenerateNicknameClick: () -> Unit,
    onNicknameInput: (input: String) -> Unit,
    onSaveClick: (newEmail: String) -> Unit,
    isLoading: Boolean
) {
    val enableChangeNickname = newUpdatedNickname.isNotBlank() && newUpdatedNickname != nickname
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = Color.White,
        modifier = modifier,
        shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp)
    ) {
        val focusManager = LocalFocusManager.current
        Column(
            modifier = Modifier
                .fillMaxWidth(commonSheetWidthPercentage)
                .align(Alignment.CenterHorizontally)
                // Issue with space left after clearing focus on modal bottom shett:
//                .clickableWithoutIndication {
//                    focusManager.clearFocus()
//                }
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(R.string.change_nickname),
                style = PoppinsBold24,
                color = DynamicBlack
            )
            Spacer(modifier = Modifier.height(Spacing.spacing06))
            Text(
                text = stringResource(R.string.current_nickname),
                style = PoppinsSemiBold16,
                color = DynamicBlack,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(Spacing.spacing08))
            CommonOutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = nickname,
                onValueChange = {},
                placeHolderLabel = stringResource(R.string.your_nickname),
                enabled = false
            )
            Spacer(modifier = Modifier.height(Spacing.spacing08))
            Text(
                text = stringResource(R.string.new_nickname),
                style = PoppinsSemiBold16,
                color = DynamicBlack,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(Spacing.spacing08))
            CommonOutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = newUpdatedNickname,
                onValueChange = {
                    onNicknameInput.invoke(it)
                },
                placeHolderLabel = stringResource(R.string.nickname),
                enabled = true
            )
            Spacer(modifier = Modifier.height(Spacing.spacing06))

            Row(
                modifier = Modifier.fillMaxWidth(0.9f),
                horizontalArrangement = Arrangement.spacedBy(Spacing.spacing04),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    thickness = 2.dp,
                    color = GrayNo1
                )
                Text(
                    text = stringResource(id = R.string.OR).uppercase(),
                    style = PoppinsRegular14,
                    color = GrayNo4,
                )
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    thickness = 2.dp,
                    color = GrayNo1
                )
            }
            Spacer(modifier = Modifier.height(Spacing.spacing06))

            GenerateNicknameButton(
                text = stringResource(id = R.string.generate_nickname),
                onClick = onGenerateNicknameClick,
                isEnabled = isLoading.not(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            )

            Spacer(modifier = Modifier.height(Spacing.spacing06))

            GradientMaterialButtonV2(
                modifier = Modifier
                    .fillMaxWidth(),
                enabled = enableChangeNickname && isLoading.not(),
                elevation = Dimensions.CommonElevation,
                onClick = {
                    onSaveClick.invoke(newUpdatedNickname)
                }
            ) {
                Text(
                    text = stringResource(R.string.save),
                    style = PoppinsRegular20,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
            Spacer(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
            )
        }
    }
}

@Composable
private fun GenerateNicknameButton(
    onClick: () -> Unit,
    text: String,
    isEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    RoundedCornerShapeButton(
        modifier = modifier,
        onClick = onClick,
        enabled = isEnabled,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.spacing02, Alignment.CenterHorizontally)
        ) {
            GradientText(
                text = text,
                style = PoppinsMedium15
            )
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.generate_icon),
                contentDescription = "generate",
                tint = Color.Unspecified
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
fun ChangeNicknameSheetPreview() {
    PhonePreviewAppTheme {
        val sheetstate = rememberModalBottomSheetState(skipPartiallyExpanded = false)
        val coroutinesScope = rememberCoroutineScope()
        LaunchedEffect(Unit) {
            coroutinesScope.launch {
                sheetstate.show()
            }
        }
        ChangeNicknameSheet(
            nickname = "currentnicnkname1",
            newUpdatedNickname = "updated",
            onDismissRequest = { },
            sheetState = sheetstate,
            onGenerateNicknameClick = {},
            onSaveClick = {},
            onNicknameInput = {},
            isLoading = false
        )
    }
}
