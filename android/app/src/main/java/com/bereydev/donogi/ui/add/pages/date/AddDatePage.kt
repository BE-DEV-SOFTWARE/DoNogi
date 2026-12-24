package com.bereydev.donogi.ui.add.pages.date

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.R
import com.bereydev.donogi.R.string
import com.bereydev.donogi.ui.common.components.Calendar
import com.bereydev.donogi.ui.theme.Dimensions
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.PoppinsRegular18
import com.bereydev.donogi.utils.formatToString
import java.time.LocalDate

@Composable
fun AddDatePage(
    selectedDate: LocalDate,
    onDateClick: (LocalDate) -> Unit
) {
    val locale = LocalContext.current.resources.configuration.locales[0]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 23.dp)
    ) {
        Text(
            text = stringResource(string.add_date_page_info),
            style = PoppinsRegular18,
            color = GrayNo4
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = Dimensions.CommonElevation, shape = RoundedCornerShape(100.dp)),
            enabled = false,
            shape = RoundedCornerShape(100.dp),
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = GrayNo4,
                disabledContainerColor = MaterialTheme.colorScheme.background,
                disabledBorderColor = Color.Transparent,
                disabledLeadingIconColor = Color.Unspecified
            ),
            value = selectedDate.formatToString(
                locale = locale
            ),
            onValueChange = {},
            readOnly = true,
            leadingIcon = {
                Spacer(modifier = Modifier.width(5.dp))
                Icon(
                    painter = painterResource(id = R.drawable.calendar),
                    contentDescription = null,
                    tint = Color.Unspecified
                )
            }
        )
        Spacer(modifier = Modifier.height(20.dp))
        Calendar(
            selectedDateDefault = selectedDate,
            onDateClick = {
                onDateClick(it)
            }
        )
    }
}