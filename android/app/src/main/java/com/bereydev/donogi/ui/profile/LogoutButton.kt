package com.bereydev.donogi.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.theme.Dimensions
import com.bereydev.donogi.ui.theme.DoNogiColor
import com.bereydev.donogi.ui.theme.PoppinsRegular18

@Composable
fun LogoutButton(
    modifier: Modifier,
    onClick: () -> Unit
) {
    Button(
        modifier = modifier.shadow(
            elevation = Dimensions.SmallCommonElevation,
            spotColor = DoNogiColor.HotLips,
            ambientColor = DoNogiColor.HotLips,
            shape = ButtonDefaults.outlinedShape
        ),
        border = BorderStroke(
            width = 0.5.dp,
            color = DoNogiColor.HotLips.copy(alpha = 0.1f),
        ),
        onClick = onClick,
        shape = ButtonDefaults.outlinedShape,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(15.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.log_out),
                contentDescription = "description",
                tint = Color.Red
            )
            Text(
                modifier = Modifier.padding(
                    start = 10.dp
                ),
                text = stringResource(id = R.string.log_out),
                style = PoppinsRegular18,
                color = Color.Red
            )
        }
    }
}
