package com.bereydev.donogi.ui.common.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.common.components.CommonOutlinedTextField
import com.bereydev.donogi.ui.common.components.HeaderComponent
import com.bereydev.donogi.ui.extensions.clickableWithoutIndication
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.Percentage
import com.bereydev.donogi.ui.theme.PoppinsMedium15
import com.bereydev.donogi.ui.theme.PoppinsRegular16
import com.bereydev.donogi.ui.theme.PoppinsRegular18
import com.bereydev.donogi.ui.theme.PrimaryGradientBrush
import com.bereydev.donogi.ui.theme.Spacing

private val widthPercentage = Percentage.percent_90
@Composable
fun NicknameScreen(
    onBackArrowClick: () -> Unit,
    onCloseClick: () -> Unit,
    onContinueClick: () -> Unit
) {
    var userName by remember {
        mutableStateOf("")
    }

    HeaderComponent(
        title = stringResource(id = R.string.your_nickname),
        onBackArrowClick = onBackArrowClick,
        onCloseClick = onCloseClick,
        bottomButtonEnabled = true,
        onBottomButtonClick = onContinueClick
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Column(modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            ) {
                Text(
                    text = stringResource(R.string.your_nickname_info),
                    style = PoppinsRegular18,
                    color = GrayNo4
                )
                Spacer(modifier = Modifier.height(24.dp))
                CommonOutlinedTextField(
                    modifier = Modifier.fillMaxWidth(widthPercentage),
                    value = userName,
                    textStyle = PoppinsRegular16,
                    placeHolderLabel = stringResource(id = R.string.nickname),
                    onValueChange = {
                        userName = it
                    },
                    trailingIcon = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(id = R.string.generate),
                                style = PoppinsMedium15.copy(
                                    brush = PrimaryGradientBrush
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = ImageVector.vectorResource(R.drawable.generate_icon),
                                contentDescription = "edit profile",
                                modifier = Modifier
                                    .padding(end = Spacing.spacing06)
                                    .clickableWithoutIndication {
                                        //TODO: Generate nickname here
                                    }
                            )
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
