package com.bereydev.donogi.ui.add.pages.type

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.R
import com.bereydev.donogi.data.domain.model.AdType
import com.bereydev.donogi.ui.theme.Dimensions
import com.bereydev.donogi.ui.theme.DoNogiColor
import com.bereydev.donogi.ui.theme.PoppinsRegular24
import com.bereydev.donogi.ui.theme.PoppinsRegular36
import com.bereydev.donogi.ui.theme.PrimaryGradientBrush

@Composable
fun TypePage(
    selectedAdType: AdType?,
    onAdTypeClick: (AdType) -> Unit
) {
    Column(Modifier.padding(horizontal = 24.dp)) {
        AdTypeCard(
            selected = selectedAdType == AdType.LostMyPet,
            text = stringResource(id = R.string.pet).uppercase(),
            onClick = {
                onAdTypeClick(AdType.LostMyPet)
            }
        )
        Spacer(modifier = Modifier.height(26.dp))
        AdTypeCard(
            selected = selectedAdType == AdType.FoundAPet,
            stringResource(id = R.string.owner).uppercase(),
            onClick = {
                onAdTypeClick(AdType.FoundAPet)
            }
        )
    }
}

@Composable
fun AdTypeCard(
    selected: Boolean,
    text: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(270.dp)
            .shadow(elevation = Dimensions.CommonElevation, shape = RoundedCornerShape(25.dp))
            .then(
                if (selected) Modifier.background(
                    brush = PrimaryGradientBrush,
                    shape = RoundedCornerShape(25.dp)
                ) else Modifier.background(
                    color = Color.White,
                    shape = RoundedCornerShape(25.dp)
                )
            )
            .clip(RoundedCornerShape(25.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(id = R.string.im_looking_for),
                style = PoppinsRegular24,
                color = if (selected) Color.White else DoNogiColor.Brown
            )
            Text(
                text = text,
                style = PoppinsRegular36,
                color = if (selected) Color.White else DoNogiColor.Brown,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
