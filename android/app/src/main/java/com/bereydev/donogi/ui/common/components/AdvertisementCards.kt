package com.bereydev.donogi.ui.common.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.bereydev.donogi.R
import com.bereydev.donogi.data.domain.model.Advertisement
import com.bereydev.donogi.data.domain.model.Gender.Female
import com.bereydev.donogi.data.domain.model.Gender.Male
import com.bereydev.donogi.data.domain.model.Gender.Unknown
import com.bereydev.donogi.data.domain.model.Mocks
import com.bereydev.donogi.ui.theme.Black_45A
import com.bereydev.donogi.ui.theme.Dimensions
import com.bereydev.donogi.ui.theme.DoombullBrown
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.PoppinsRegular14
import com.bereydev.donogi.ui.theme.PoppinsRegular16
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvertisementCard(
    modifier: Modifier = Modifier,
    advertisement: Advertisement,
    elevation: CardElevation = CardDefaults.cardElevation(),
    onClick: () -> Unit,
) {
    Card(
        modifier = modifier
            .height(485.dp)
            .shadow(elevation = Dimensions.SmallCommonElevation, shape = RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp)),
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        elevation = elevation
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if(advertisement.pictures.isEmpty()) {
                Image(
                    modifier = Modifier.fillMaxSize(),
                    painter = painterResource(id = R.drawable.pet_image),
                    contentDescription = null,
                    contentScale = ContentScale.Crop
                )
            } else {
                SubcomposeAsyncImage(
                    model = advertisement.pictures.first(),
                    loading = {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                modifier = Modifier.fillMaxSize(),
                                painter = painterResource(id = R.drawable.pet_image),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                alpha = 0.5f
                            )
                            CircularProgressIndicator(
                                modifier = Modifier.align(Alignment.Center), color = DoombullBrown
                            )
                        }
                    },
                    error = {
                        Image(
                            modifier = Modifier.fillMaxSize(),
                            painter = painterResource(id = R.drawable.pet_image),
                            contentDescription = null,
                            contentScale = ContentScale.Crop
                        )
                    },
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth(),
                    contentScale = ContentScale.Crop
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    //.background(color = Black_35A)
                    .align(Alignment.TopCenter),
                verticalAlignment = Alignment.Top
            ) {
                Spacer(modifier = Modifier.weight(1f))
                Row(
                    modifier = Modifier
                        .width(162.dp)
                        .height(59.dp)
                        .background(
                            color = Black_45A, shape = RoundedCornerShape(bottomStart = 20.dp)
                        )
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(
                        painter = painterResource(id = R.drawable.clock_regular),
                        contentDescription = stringResource(id = R.string.cont_desc_post_date_and_time_icon),
                        tint = Color.Unspecified
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = advertisement.creationDate ?: "",
                        style = PoppinsRegular14.copy(
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    )
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(67.dp)
                    .background(color = Black_45A)
                    .align(Alignment.BottomCenter),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    modifier = Modifier.padding(start = 24.dp),
                    painter = painterResource(
                        id = when (advertisement.gender) {
                            Female -> R.drawable.venus_small
                            Male -> R.drawable.mars_small
                            Unknown -> R.drawable.venus_mars_small
                        }
                    ),
                    contentDescription = stringResource(
                        id = when (advertisement.gender) {
                            Female -> R.string.cont_desc_female_icon
                            Male -> R.string.cont_desc_male_icon
                            Unknown -> R.string.cont_desc_unknown_gender_icon
                        }
                    ),
                    tint = Color.Unspecified
                )
                Text(
                    modifier = Modifier
                        .widthIn(max = 146.dp)
                        .padding(start = 9.dp, end = 9.dp),
                    text = stringResource(id = advertisement.gender.stringResId) +
                            " ${stringResource(id = advertisement.petType.stringResId)}",
                    style = PoppinsRegular16.copy(
                        color = Color.White
                    ),
                    color = Color.White
                )
                Spacer(modifier = Modifier.weight(1f))
                if(advertisement.address != null) {
                    Icon(
                        painter = painterResource(id = R.drawable.location_icon_small),
                        contentDescription = null,
                        tint = Color.Unspecified
                    )
                    Text(
                        modifier = Modifier
                            .widthIn(max = 157.dp)
                            .padding(start = 9.dp, end = 23.dp),
                        text = advertisement.address,
                        style = PoppinsRegular16.copy(
                            hyphens = Hyphens.Auto,
                            lineBreak = LineBreak.Heading.copy(

                            ),
                            color = Color.White
                        ),
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 2,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationCard(
    advertisement: Advertisement,
    elevation: CardElevation = CardDefaults.cardElevation(),
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .width(381.dp)
            .height(366.dp)
            .clip(RoundedCornerShape(20.dp)),
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        elevation = elevation
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                modifier = Modifier.fillMaxSize(),
                painter = painterResource(id = R.drawable.pet_image),
                contentDescription = null,
                contentScale = ContentScale.Crop
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(67.dp)
                    .align(Alignment.TopCenter),
                verticalAlignment = Alignment.Top
            ) {
                Spacer(
                    modifier = Modifier
                        .weight(1f)
                        .height(35.dp)
                    //.background(color = Black_35A)
                )
                Row(
                    modifier = Modifier
                        .width(162.dp)
                        .height(59.dp)
                        .background(
                            color = Black_45A, shape = RoundedCornerShape(bottomStart = 20.dp)
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(
                        painter = painterResource(id = R.drawable.clock_regular),
                        contentDescription = stringResource(id = R.string.cont_desc_post_date_and_time_icon),
                        tint = Color.Unspecified
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = advertisement.creationDate ?: "",
                        style = MaterialTheme.typography.displayMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .align(Alignment.BottomCenter)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .background(color = Black_45A),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        modifier = Modifier.padding(start = 24.dp),
                        painter = painterResource(
                            id = when (advertisement.gender) {
                                Female -> R.drawable.venus_small
                                Male -> R.drawable.mars_small
                                Unknown -> R.drawable.venus_mars_small
                            }
                        ),
                        contentDescription = stringResource(
                            id = when (advertisement.gender) {
                                Female -> R.string.cont_desc_female_icon
                                Male -> R.string.cont_desc_male_icon
                                Unknown -> R.string.cont_desc_unknown_gender_icon
                            }
                        ),
                        tint = Color.Unspecified
                    )
                    Text(
                        modifier = Modifier
                            .widthIn(max = 146.dp)
                            .padding(start = 9.dp),
                        text = stringResource(id = advertisement.gender.stringResId) +
                                " ${stringResource(id = advertisement.petType.stringResId)}",
                        style = MaterialTheme.typography.displayLarge,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(
                        painter = painterResource(id = R.drawable.location_icon_small), // here condition to chose icon by gender
                        contentDescription = null,
                        tint = Color.Unspecified
                    )
                    Text(
                        modifier = Modifier
                            .widthIn(max = 157.dp)
                            .padding(start = 9.dp, end = 23.dp),
                        text = advertisement.coordinates.toString(),
                        style = MaterialTheme.typography.displayLarge,
                        color = Color.White,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 2,
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .background(color = Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        modifier = Modifier.padding(horizontal = 24.dp),
                        text = "There is new ad with an pet that resembles your search offer.", // TODO: notification text here
                        style = PoppinsRegular16,
                        color = GrayNo4,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 2,
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun AdvertisementCardPreview() {
    PhonePreviewAppTheme {
        AdvertisementCard(
            advertisement = Mocks.advertisement,
            onClick = {},
        )
    }
}

@Preview
@Composable
fun NotificationCardPreview() {
    PhonePreviewAppTheme {
        NotificationCard(
            advertisement = Mocks.advertisement,
            onClick = {}
        )
    }
}
