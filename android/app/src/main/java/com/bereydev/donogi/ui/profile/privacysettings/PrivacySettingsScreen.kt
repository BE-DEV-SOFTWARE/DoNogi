package com.bereydev.donogi.ui.profile.privacysettings

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.common.components.DoNogiGlobalStateScreenWrapper
import com.bereydev.donogi.ui.common.components.HeaderComponent
import com.bereydev.donogi.ui.common.components.RoundedCornerShapeButton
import com.bereydev.donogi.ui.extensions.clickableWithoutIndication
import com.bereydev.donogi.ui.sheets.DeleteAccountSheet
import com.bereydev.donogi.ui.theme.Beige
import com.bereydev.donogi.ui.theme.CrushedAlmond
import com.bereydev.donogi.ui.theme.Dimensions
import com.bereydev.donogi.ui.theme.DoNogiColor
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.IconDimens
import com.bereydev.donogi.ui.theme.Percentage
import com.bereydev.donogi.ui.theme.PoppinsRegular18
import com.bereydev.donogi.ui.theme.PoppinsRegular20
import com.bereydev.donogi.ui.theme.PrimaryGradientBrush
import com.bereydev.donogi.ui.theme.ShapeCornerDimens
import com.bereydev.donogi.ui.theme.Spacing
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme

private val itemsElevation = 21.dp

private val settingsItemShape = RoundedCornerShape(
    ShapeCornerDimens.l_corner
)

private val widthPercentage = Percentage.percent_90

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacySettingsScreen(
    state: PrivacySettingsScreenState,
    modifier: Modifier = Modifier,
    onBackArrowClick: () -> Unit,
    onPushNotificationsToggle: (Boolean) -> Unit,
    onEmailToggle: (Boolean) -> Unit,
    onDeleteAccountClick: () -> Unit,
    onAccountDeleted: () -> Unit,
    onCreateAccountClick: () -> Unit,
    onLoginClick: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showDeleteAccountSheet by remember { mutableStateOf(false) }

    LaunchedEffect(state.isAccountDeleted) {
        if (state.isAccountDeleted) {
            onAccountDeleted.invoke()
        }
    }

    DoNogiGlobalStateScreenWrapper(
        showError = state.isError,
        backButtonVisible = true,
        onBackButtonClick = onBackArrowClick,
        showAuthError = state.isUserLoggedIn.not(),
        showLoading = state.isLoading,
        onLoginClick = onLoginClick,
        onCreateAccountClick = onCreateAccountClick
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            HeaderComponent(
                title = stringResource(R.string.privacy_settings),
                closeButtonVisible = false,
                onBackArrowClick = onBackArrowClick,
                bottomButtonVisible = true,
                bottomButton = {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        RoundedCornerShapeButton(
                            modifier = Modifier
                                .height(59.dp)
                                .fillMaxWidth(0.9f)
                                .shadow(
                                    elevation = Dimensions.CommonElevation,
                                    spotColor = DoNogiColor.HotLips,
                                    ambientColor = DoNogiColor.HotLips,
                                    shape = ButtonDefaults.outlinedShape
                                ),
                            border = BorderStroke(
                                width = 0.5.dp,
                                color = DoNogiColor.HotLips.copy(alpha = 0.1f),
                            ),
                            onClick = {
                                showDeleteAccountSheet = true
                            },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White
                            )
                        ) {
                            Text(
                                text = stringResource(R.string.delete_my_account),
                                style = PoppinsRegular18,
                                color = Color.Red
                            )
                        }
                    }
                }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .then(modifier),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Spacing.spacing06)

                ) {
                    SettingsToggleButton(
                        text = "Push notifications",
                        isChecked = state.isPushNotificationEnabled,
                        onCheckedChange = onPushNotificationsToggle,
                        modifier = Modifier
                            .fillMaxWidth(widthPercentage),
                    )
                    SettingsToggleButton(
                        text = "Email",
                        isChecked = state.isEmailEnabled,
                        onCheckedChange = onEmailToggle,
                        modifier = Modifier
                            .fillMaxWidth(widthPercentage)
                    )
                }
                if (showDeleteAccountSheet) {
                    DeleteAccountSheet(
                        sheetState = sheetState,
                        onDismissRequest = { showDeleteAccountSheet = false },
                        onKeepMyAccountClick = { showDeleteAccountSheet = false },
                        onDeleteMyAccountClick = {
                            showDeleteAccountSheet = false
                            onDeleteAccountClick.invoke()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsToggleButton(
    modifier: Modifier = Modifier,
    text: String,
    onCheckedChange: (Boolean) -> Unit = {},
    isChecked: Boolean = false
) {
    Column(
        modifier = modifier
            .shadow(
                elevation = itemsElevation,
                shape = settingsItemShape,
            )
            .background(
                color = Beige,
                shape = settingsItemShape
            )
            .then(modifier)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = Spacing.spacing05,
                    vertical = Spacing.spacing04
                ),
            horizontalArrangement = Arrangement.spacedBy(Spacing.spacing04),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                style = PoppinsRegular20,
                color = GrayNo4,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Start,
                modifier = Modifier
                    .weight(1f)
            )
            CustomSwitch(
                checked = isChecked,
                onCheckedChange = { isOn ->
                    onCheckedChange.invoke(isOn)
                }
            )
        }
    }
}

// fixme commonize
@Composable
fun CustomSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    gapBetweenThumbAndTrackEdge: Dp = 5.dp,
    borderWidth: Dp = 3.dp,
    cornerSize: Int = 50,
    width: Dp = 87.dp,
    height: Dp = 46.dp,
) {
    // for moving the thumb
    val bias by animateFloatAsState(
        targetValue = if (checked) 1f else -1f,
        label = "toggle animation"
    )
    val alignment by remember {
        derivedStateOf { BiasAlignment(horizontalBias = bias, verticalBias = 0f) }
    }

    // outer rectangle with border
    Box(
        modifier = Modifier
            .size(width = width, height = height)
            .border(
                width = borderWidth,
                // brush or color
                brush = if (checked) PrimaryGradientBrush else Brush.horizontalGradient(
                    listOf(
                        CrushedAlmond,
                        CrushedAlmond
                    )
                ),
                shape = RoundedCornerShape(percent = cornerSize)
            )
            .clickableWithoutIndication {
                onCheckedChange?.invoke(!checked)
            },
        contentAlignment = Alignment.Center
    ) {
        // this is to add padding at the each horizontal side
        Box(
            modifier = Modifier
                .padding(
                    start = gapBetweenThumbAndTrackEdge,
                    end = gapBetweenThumbAndTrackEdge
                )
                .fillMaxSize(),
            contentAlignment = alignment
        ) {
            // thumb with icon
            if (checked) {
                PawThumb()
            } else {
                GrayThumb()
            }
        }
    }
}

@Composable
private fun GrayThumb() {
    Box(
        modifier = Modifier
            .size(IconDimens.xl_size)
            .background(
                color = CrushedAlmond,
                shape = RoundedCornerShape(ShapeCornerDimens.xxl_corner)
            )
    )
}

@Composable
private fun PawThumb() {
    Box(
        modifier = Modifier
            .size(IconDimens.xl_size)
            .background(
                brush = PrimaryGradientBrush,
                shape = RoundedCornerShape(ShapeCornerDimens.xxl_corner)
            )
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.paw_solid),
            contentDescription = null,
            modifier = Modifier
                .size(size = IconDimens.standard)
                .align(Alignment.Center),
            tint = Color.White
        )
    }
}

@Composable
@Preview
fun CustomSwitchPreview() {
    PhonePreviewAppTheme {
        var isActive by remember {
            mutableStateOf(true)
        }
        CustomSwitch(
            checked = isActive,
            onCheckedChange = {
                isActive = it
            }
        )
    }
}


@Preview
@Composable
fun PrivacySettingsScreenPreview() {
    PhonePreviewAppTheme(
        previewBackgroundColor = Beige
    ) {
        PrivacySettingsScreen(
            state = PrivacySettingsScreenState(),
            onBackArrowClick = {  },
            onPushNotificationsToggle = {},
            onEmailToggle = {},
            onDeleteAccountClick = {},
            onAccountDeleted = {},
            onCreateAccountClick = {},
            onLoginClick = {}
        )
    }
}
