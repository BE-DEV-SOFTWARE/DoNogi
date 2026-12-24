package com.bereydev.donogi.ui.common.components

import android.annotation.SuppressLint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.R.drawable
import com.bereydev.donogi.R.string
import com.bereydev.donogi.ui.common.components.SelectedButton.First
import com.bereydev.donogi.ui.common.components.SelectedButton.Second
import com.bereydev.donogi.ui.theme.Dimensions
import com.bereydev.donogi.ui.theme.GrayDisabled
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.PoppinsRegular18
import com.bereydev.donogi.ui.theme.PrimaryGradientBrush
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme

@SuppressLint("UnusedContentLambdaTargetStateParameter")
@Composable
fun SwitchGradientButtons(
    modifier: Modifier = Modifier,
    elevation: Dp = 0.dp,
    selectedButton: SelectedButton = First,
    firstButtonTitle: String,
    secondButtonTitle: String,
    onFirstButtonClick: () -> Unit,
    onSecondButtonClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .shadow(elevation = elevation, shape = RoundedCornerShape(15.dp))
            .background(
                color = Color.Transparent, shape = RoundedCornerShape(15.dp)
            )
    ) {
        GradientMaterialButton(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            onClick = {
                onFirstButtonClick()
            },
            shape = RoundedCornerShape(topStart = 15.dp, bottomStart = 15.dp),
            isSelected = selectedButton == First
        ) {
            Text(
                modifier = Modifier.padding(horizontal = 10.dp),
                text = firstButtonTitle,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontWeight = if (selectedButton == First) {
                        FontWeight.Bold
                    } else {
                        null
                    },
                    color = if (selectedButton == First) {
                        Color.White
                    } else {
                        MaterialTheme.colorScheme.onPrimary
                    },
                    textAlign = TextAlign.Center
                )
            )
        }
        GradientMaterialButton(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            onClick = {
                onSecondButtonClick()
            },
            shape = RoundedCornerShape(topEnd = 15.dp, bottomEnd = 15.dp),
            isSelected = selectedButton == Second
        ) {
            Text(
                modifier = Modifier.padding(horizontal = 10.dp),
                text = secondButtonTitle,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontWeight = if (selectedButton == Second) {
                        FontWeight.Bold
                    } else {
                        null
                    },
                    color = if (selectedButton == Second) {
                        Color.White
                    } else {
                        MaterialTheme.colorScheme.onPrimary
                    },
                    textAlign = TextAlign.Center
                )
            )
        }
    }
}

enum class SelectedButton {
    First, Second
}

@Composable
fun GradientMaterialButton(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
    shape: Shape = ButtonDefaults.outlinedShape,
    elevation: Dp = 0.dp,
    gradientColor: Brush = PrimaryGradientBrush,
    isSelected: Boolean = true,
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(
        containerColor = if (isSelected) Color.Transparent else Color.White
    ),
    content: @Composable (RowScope.() -> Unit),
) {
    Button(
        onClick = onClick,
        modifier = modifier.shadow(elevation = elevation, shape = shape).run {
            if(!enabled) {
                background(color = GrayDisabled, shape = shape)
            } else if (isSelected) {
                background(brush = gradientColor, shape = shape)
            } else background(color = Color.White, shape = shape)
        },
        enabled = enabled,
        shape = shape,
        colors = colors,
        contentPadding = PaddingValues(0.dp)
    ) {
        content()
    }
}

@Composable
fun GradientMaterialButtonV2(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
    shape: Shape = ButtonDefaults.outlinedShape,
    elevation: Dp = 0.dp,
    gradientColor: Brush = PrimaryGradientBrush,
    isSelected: Boolean = true,
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(
        containerColor = if(!enabled) GrayDisabled else if (isSelected) Color.Transparent else Color.White
    ),
    content: @Composable (RowScope.() -> Unit),
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = elevation
        ),
        enabled = enabled,
        shape = shape,
        colors = colors,
        contentPadding = PaddingValues()
    ) {
        Box(
            modifier = Modifier
                .heightIn(min = 55.dp)
                .weight(1f)
                .run {
                    if (!enabled) {
                        background(color = GrayDisabled, shape = shape)
                    } else if (isSelected) {
                        background(brush = gradientColor, shape = shape)
                    } else background(color = Color.White, shape = shape)
                }
                .clip(shape),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                content()
            }
        }

    }
}

@Composable
fun RoundedCornerShapeButton(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
    shape: Shape = ButtonDefaults.outlinedShape,
    elevation: Dp = Dimensions.CommonElevation,
    border: BorderStroke = BorderStroke(0.dp, Color.Transparent),
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(
        containerColor = Color.White
    ),
    content: @Composable RowScope.() -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = elevation
        ),
        border = border,
        enabled = enabled,
        shape = shape,
        colors = colors,
        contentPadding = PaddingValues()
    ) {
        Box(
            modifier = Modifier
                .heightIn(min = 55.dp)
                .weight(1f)
                .clip(shape),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                horizontalArrangement = Arrangement.Center
            ) {
                content()
            }
        }
    }
}

@Composable
fun GoToRoundedButton(
    modifier: Modifier = Modifier,
    elevation: Dp = 0.dp,
    backgroundColor: Color = MaterialTheme.colorScheme.background,
    painter: Painter,
    contentDescription: String? = null,
    iconTint: Color = GrayNo4,
    text: String,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .shadow(elevation = elevation, shape = RoundedCornerShape(20.dp))
            .background(
                color = backgroundColor, shape = RoundedCornerShape(20.dp)
            )
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painter,
                contentDescription = contentDescription,
                tint = iconTint
            )
            Spacer(modifier = Modifier.width(9.dp))
            Text(
                text = text,
                style = PoppinsRegular18,
                color = GrayNo4,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                painter = painterResource(id = drawable.arrow_front),
                contentDescription = null,
                tint = Color.Unspecified
            )
        }
    }
}

@Preview
@Composable
fun SwitchGradientButtonsPreview() {
    PhonePreviewAppTheme {
        SwitchGradientButtons(
            modifier = Modifier
                .height(58.dp)
                .width(367.dp),
            firstButtonTitle = stringResource(id = string.i_lost_my_pet),
            secondButtonTitle = stringResource(id = string.i_found_a_pet),
            onFirstButtonClick = {},
            onSecondButtonClick = {}
        )
    }
}
