package com.bereydev.donogi.ui.add.pages.details

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.common.components.doNogiDefaultColors
import com.bereydev.donogi.ui.theme.Dimensions
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.PoppinsRegular16
import com.bereydev.donogi.ui.theme.PoppinsRegular18

@Composable
fun DetailsPage(
    detailsText: String?,
    onDetailsTextChange: (String) -> Unit
) {
    val maxDetailsTextLength = 500
    var details by remember {
        mutableStateOf(detailsText?:"")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        Text(
            text = stringResource(R.string.details_page_info),
            style = PoppinsRegular18,
            color = GrayNo4
        )
        Spacer(modifier = Modifier.height(32.dp))
        OutlinedTextField(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 270.dp)
                .shadow(elevation = Dimensions.CommonElevation, shape = RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = OutlinedTextFieldDefaults.doNogiDefaultColors(),
            value = details,
            onValueChange = {
                if(it.length <= maxDetailsTextLength) {
                    details = it
                    onDetailsTextChange(it)
                }
            },
            textStyle = PoppinsRegular16.copy(color = GrayNo4),
            placeholder = {
                Text(
                    text = stringResource(id = R.string.type_here___),
                    style = PoppinsRegular16.copy(color = GrayNo4)
                )
            }
        )
    }
}
