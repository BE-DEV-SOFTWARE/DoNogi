package com.bereydev.donogi.ui.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.R.drawable
import com.bereydev.donogi.R.string
import com.bereydev.donogi.ui.theme.Dimensions
import com.bereydev.donogi.ui.theme.DoNogiColor
import com.bereydev.donogi.ui.theme.Percentage
import com.bereydev.donogi.ui.theme.PoppinsRegular18
import com.bereydev.donogi.ui.theme.PoppinsRegular20
import com.bereydev.donogi.ui.theme.PrimaryGradientBrush

private val itemsWidthPercent = Percentage.percent_90

private val topPadding = 20.dp
private val bottomPadding = 20.dp

@Composable
fun HeaderComponent(
    title: String,
    closeButtonVisible: Boolean = true,
    bottomButtonVisible: Boolean = true,
    bottomButtonEnabled: Boolean = false,
    bottomButtonText: String = stringResource(id = string.continue_),
    onBackArrowClick: () -> Unit,
    onCloseClick: (() -> Unit)? = null,
    onBottomButtonClick: (() -> Unit)? = null,
    bottomButton: @Composable (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(topPadding))
        ScreenHeader(
            modifier = Modifier
                .fillMaxWidth(itemsWidthPercent),
            title = title,
            leadingButtonIconPainter = painterResource(id = drawable.arrow_back),
            leadingIconContentDescription = stringResource(id = string.cont_desc_go_back),
            onLeadingButtonClick = {
                onBackArrowClick()
            },
            trailingButtonVisible = closeButtonVisible,
            trailingButtonIconPainter = painterResource(id = drawable.close),
            trailingIconContentDescription = stringResource(id = string.cont_desc_close),
            onTrailingButtonClick = {
                if (onCloseClick != null) {
                    onCloseClick()
                }
            }
        )
        Spacer(modifier = Modifier.height(24.dp))
        Column(modifier = Modifier.weight(1f)) {
            content()
        }
        if (bottomButtonVisible) {
            Spacer(modifier = Modifier.height(15.dp))
            bottomButton?.invoke() ?: run {
                GradientMaterialButtonV2(
                    modifier = Modifier
                        .fillMaxWidth(itemsWidthPercent),
                    enabled = bottomButtonEnabled,
                    elevation = Dimensions.CommonElevation,
                    onClick = {
                        if (onBottomButtonClick != null) {
                            onBottomButtonClick()
                        }
                    }
                ) {
                    Text(
                        text = bottomButtonText,
                        style = PoppinsRegular18,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
            Spacer(modifier = Modifier.height(bottomPadding))
        }
    }
}

@Composable
fun HeaderBlurryComponent(
    customHeader: @Composable ((Modifier) -> Unit)? = null,
    customHeaderHeight: Dp? = null,
    title: String? = null,
    closeButtonVisible: Boolean = true,
    bottomButtonVisible: Boolean = true,
    bottomButtonEnabled: Boolean = false,
    bottomButtonText: String = stringResource(id = string.continue_),
    onBackArrowClick: (() -> Unit)? = null,
    onCloseClick: (() -> Unit)? = null,
    onBottomButtonClick: (() -> Unit)? = null,
    bottomButton: @Composable (() -> Unit)? = null,
    content: @Composable BoxScope.(PaddingValues) -> Unit
) {
    val localDensity = LocalDensity.current

    var screenHeaderHeightDp by remember {
        mutableStateOf(0.dp)
    }

    var bottomButtonHeightDp by remember {
        mutableStateOf(0.dp)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        content(PaddingValues(top = screenHeaderHeightDp + topPadding, bottom = bottomButtonHeightDp + 20.dp))
        TopBlurShadow(
            height = screenHeaderHeightDp + topPadding,
            brush = DoNogiColor.TopBackgroundBlurBrush
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height((customHeaderHeight ?: 100.dp) + topPadding)
                .background(brush = DoNogiColor.TopBackgroundBlurBrush)
                .align(Alignment.TopCenter)
        ) {
            customHeader?.invoke(
                Modifier
                    .fillMaxWidth(itemsWidthPercent)
                    .align(Alignment.TopCenter)
                    .padding(top = topPadding)
                    .onGloballyPositioned { coordinates ->
                        screenHeaderHeightDp = with(localDensity) { coordinates.size.height.toDp() }
                    }
            )?: ScreenHeader(
                modifier = Modifier
                    .fillMaxWidth(itemsWidthPercent)
                    .align(Alignment.TopCenter)
                    .padding(top = topPadding)
                    .onGloballyPositioned { coordinates ->
                        screenHeaderHeightDp = with(localDensity) { coordinates.size.height.toDp() }
                    },
                title = title ?: "",
                leadingButtonIconPainter = painterResource(id = drawable.arrow_back),
                leadingIconContentDescription = stringResource(id = string.cont_desc_go_back),
                onLeadingButtonClick = {
                    if (onBackArrowClick != null) {
                        onBackArrowClick()
                    }
                },
                trailingButtonVisible = closeButtonVisible,
                trailingButtonIconPainter = painterResource(id = drawable.close),
                trailingIconContentDescription = stringResource(id = string.cont_desc_close),
                onTrailingButtonClick = {
                    if (onCloseClick != null) {
                        onCloseClick()
                    }
                }
            )
        }
        if (bottomButtonVisible) {
            BottomBlurShadow(
                height = bottomButtonHeightDp + bottomPadding,
                brush = DoNogiColor.BottomBackgroundBlurBrush
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(brush = DoNogiColor.BottomBackgroundBlurBrush)
                    .align(Alignment.BottomCenter)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(itemsWidthPercent)
                        .align(Alignment.BottomCenter)
                        .padding(bottom = bottomPadding)
                        .onGloballyPositioned { coordinates ->
                            bottomButtonHeightDp = with(localDensity) { coordinates.size.height.toDp() }
                        }
                ) {
                    bottomButton?.invoke() ?: run {
                        GradientMaterialButtonV2(
                            modifier = Modifier
                                .fillMaxWidth(),
                            enabled = bottomButtonEnabled,
                            elevation = Dimensions.CommonElevation,
                            onClick = {
                                onBottomButtonClick?.invoke()
                            }
                        ) {
                            Text(
                                text = bottomButtonText,
                                style = PoppinsRegular20,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ScreenHeader(
    modifier: Modifier,
    title: String,
    leadingButtonVisible: Boolean = true,
    leadingButtonIconPainter: Painter? = null,
    leadingIconContentDescription: String? = null,
    onLeadingButtonClick: (() -> Unit) = {},
    trailingButtonVisible: Boolean = true,
    trailingButtonIconPainter: Painter? = null,
    trailingIconContentDescription: String? = null,
    onTrailingButtonClick: (() -> Unit) = {},
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingButtonVisible) {
            Button(
                modifier = Modifier.size(55.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White
                ),
                contentPadding = PaddingValues(0.dp),
                elevation = ButtonDefaults.buttonElevation(Dimensions.CommonElevation),
                onClick = onLeadingButtonClick
            ) {
                if (leadingButtonIconPainter != null) {
                    Icon(
                        painter = leadingButtonIconPainter,
                        contentDescription = leadingIconContentDescription,
                        tint = Color.Unspecified
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.width(55.dp))
        }
        Text(
            modifier = Modifier.weight(1f),
            text = title,
            style = MaterialTheme.typography.headlineLarge.copy(
                brush = PrimaryGradientBrush,
                textAlign = TextAlign.Center
            ),
            fontWeight = FontWeight.Bold
        )
        if (trailingButtonVisible) {
            Button(
                modifier = Modifier.size(55.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White
                ),
                contentPadding = PaddingValues(0.dp),
                elevation = ButtonDefaults.buttonElevation(Dimensions.CommonElevation),
                onClick = onTrailingButtonClick
            ) {
                if (trailingButtonIconPainter != null) {
                    Icon(
                        painter = trailingButtonIconPainter,
                        contentDescription = trailingIconContentDescription,
                        tint = Color.Unspecified
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.width(55.dp))
        }
    }
}
