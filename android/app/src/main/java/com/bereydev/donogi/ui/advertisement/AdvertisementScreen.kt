package com.bereydev.donogi.ui.advertisement

import androidx.annotation.DrawableRes
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import coil.compose.SubcomposeAsyncImage
import com.bereydev.donogi.R
import com.bereydev.donogi.data.domain.model.AdType.FoundAPet
import com.bereydev.donogi.data.domain.model.AdType.LostMyPet
import com.bereydev.donogi.data.domain.model.Coordinates
import com.bereydev.donogi.data.domain.model.Gender.Female
import com.bereydev.donogi.data.domain.model.Gender.Male
import com.bereydev.donogi.data.domain.model.Gender.Unknown
import com.bereydev.donogi.data.domain.model.PetType.Cat
import com.bereydev.donogi.data.domain.model.PetType.Dog
import com.bereydev.donogi.data.domain.model.PetType.Parrot
import com.bereydev.donogi.ui.add.PageIndicator
import com.bereydev.donogi.ui.common.components.BottomBlurShadow
import com.bereydev.donogi.ui.common.components.DoNogiGlobalStateScreenWrapper
import com.bereydev.donogi.ui.common.components.GradientMaterialButtonV2
import com.bereydev.donogi.ui.common.components.MapCard
import com.bereydev.donogi.ui.common.components.PopupItem
import com.bereydev.donogi.ui.theme.BeigeShadow
import com.bereydev.donogi.ui.theme.Black_30A
import com.bereydev.donogi.ui.theme.Blue3
import com.bereydev.donogi.ui.theme.BurntMaroon
import com.bereydev.donogi.ui.theme.CrushedAlmond
import com.bereydev.donogi.ui.theme.Dimensions
import com.bereydev.donogi.ui.theme.DoNogiColor
import com.bereydev.donogi.ui.theme.DoombullBrown
import com.bereydev.donogi.ui.theme.DynamicBlack
import com.bereydev.donogi.ui.theme.Fulvous
import com.bereydev.donogi.ui.theme.GrayNo3
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.Percentage
import com.bereydev.donogi.ui.theme.PoppinsRegular14
import com.bereydev.donogi.ui.theme.PoppinsRegular16
import com.bereydev.donogi.ui.theme.PoppinsRegular20
import com.bereydev.donogi.ui.theme.PoppinsRegular28
import com.bereydev.donogi.ui.theme.PrimaryGradientBrush
import com.bereydev.donogi.ui.theme.White_30A
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme
import timber.log.Timber

private val itemsWidthPercent = Percentage.percent_90
private val itemsSmallerWidthPercent = Percentage.percent_80

private val bottomPadding = 20.dp

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun AdvertisementScreen(
    state: AdvertisementState,
    onEvent: (AdvertisementEvent) -> Unit,
    onBackButtonClick: () -> Unit,
    onEditClick: (adId: String) -> Unit,
    onShareClick: (adId: String) -> Unit,
    onReportClick: (adId: String) -> Unit,
    onSendMessageClick: (adId: String) -> Unit,
) {
    val pagerState = rememberPagerState(
        pageCount = {
            state.advertisement.pictures.size
        }
    )

    var photosLoadingError by remember {
        mutableStateOf(false)
    }

    val localDensity = LocalDensity.current

    var bottomButtonHeightDp by remember {
        mutableStateOf(0.dp)
    }

    DoNogiGlobalStateScreenWrapper(
        showError = state.isError,
        backButtonVisible = true,
        showLoading = state.isLoading,
        onBackButtonClick = onBackButtonClick
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if(!state.isLoading) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (pagerState.pageCount > 0 && !photosLoadingError) {
                            Box {
                                HorizontalPager(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(570.dp),
                                    state = pagerState,
                                    userScrollEnabled = true
                                ) {
                                    SubcomposeAsyncImage(
                                        model = state.advertisement.pictures[it],
                                        loading = {
                                            Box(modifier = Modifier.matchParentSize()) {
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
                                        onError = { error ->
                                            photosLoadingError = true
                                            Timber.e(error.result.throwable)
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxWidth(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                if (pagerState.pageCount > 1) {
                                    PageIndicator(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = 49.dp),
                                        pagerState = pagerState,
                                        currentPageColor = Color.White,
                                        otherPageColor = White_30A
                                    )
                                }
                            }
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = if (pagerState.pageCount > 0) 530.dp else 0.dp)
                                .background(
                                    color = Color.White, shape = if (pagerState.pageCount > 0) {
                                        RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp)
                                    } else RectangleShape
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Spacer(modifier = Modifier.height(if (pagerState.pageCount > 0) 24.dp else 120.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth(itemsSmallerWidthPercent),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${stringResource(id = R.string.added)} ${state.advertisement.creationDate}",
                                    style = PoppinsRegular14.copy(color = GrayNo3)
                                )
                                Text(
                                    modifier = Modifier.padding(start = 10.dp),
                                    text = state.advertisement.author?.username ?: "",
                                    style = PoppinsRegular16.copy(
                                        brush = PrimaryGradientBrush,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.height(17.dp))
                            Text(
                                modifier = Modifier
                                    .fillMaxWidth(itemsWidthPercent),
                                textAlign = TextAlign.Start,
                                text = when (state.advertisement.adType) {
                                    LostMyPet -> stringResource(id = R.string.look_for_my_pet)
                                    FoundAPet -> stringResource(id = R.string.looking_for_owner)
                                },
                                style = PoppinsRegular28.copy(
                                    color = DynamicBlack,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            if(state.advertisement.description.isNotBlank()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    modifier = Modifier
                                        .fillMaxWidth(itemsWidthPercent),
                                    textAlign = TextAlign.Start,
                                    text = state.advertisement.description,
                                    style = PoppinsRegular16.copy(
                                        color = GrayNo4
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth(itemsWidthPercent)
                                    .shadow(
                                        elevation = Dimensions.CommonElevation,
                                        shape = RoundedCornerShape(size = 25.dp),
                                        spotColor = BeigeShadow,
                                        ambientColor = BeigeShadow
                                    )
                                    .background(
                                        color = Color.White,
                                        shape = RoundedCornerShape(size = 25.dp)
                                    )
                                    .padding(
                                        start = 18.dp,
                                        top = 16.dp,
                                        end = 18.dp,
                                        bottom = 16.dp
                                    ),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.calendar),
                                    contentDescription = null,
                                    tint = Color.Unspecified
                                )
                                Spacer(modifier = Modifier.width(7.dp))
                                Text(
                                    text = when (state.advertisement.adType) {
                                        LostMyPet -> stringResource(id = R.string.lost_date)
                                        FoundAPet -> stringResource(id = R.string.found_date)
                                    },
                                    style = PoppinsRegular16.copy(
                                        brush = PrimaryGradientBrush,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = state.advertisement.date,
                                    style = PoppinsRegular16.copy(
                                        color = GrayNo3
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                HorizontalDivider(
                                    modifier = Modifier.weight(1f),
                                    thickness = 1.dp,
                                    color = CrushedAlmond
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(
                                    text = stringResource(id = R.string.categories),
                                    style = PoppinsRegular20,
                                    color = GrayNo4
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                HorizontalDivider(
                                    modifier = Modifier.weight(1f),
                                    thickness = 1.dp,
                                    color = CrushedAlmond
                                )
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(itemsWidthPercent),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CategoryItem(
                                    painterId = when (state.advertisement.petType) {
                                        Cat -> R.drawable.cat_smallest
                                        Dog -> R.drawable.dog_smallest
                                        Parrot -> R.drawable.parrot_smallest
                                        else -> R.drawable.other_animal_smallest
                                    },
                                    text = stringResource(id = state.advertisement.petType.stringResId)
                                )
                                CategoryItem(
                                    painterId = when (state.advertisement.gender) {
                                        Male -> R.drawable.mars_smallest
                                        Female -> R.drawable.venus_smallest
                                        Unknown -> R.drawable.venus_mars_smallest
                                    },
                                    text = stringResource(id = state.advertisement.gender.stringResId)
                                )
                                state.advertisement.petColors?.forEach {
                                    CategoryItem(
                                        painterId = R.drawable.size_icon_small,
                                        tint = it.colorValue,
                                        text = stringResource(id = it.stringResId)
                                    )
                                }
                                CategoryItem(
                                    painterId = R.drawable.size_icon_small,
                                    text = stringResource(id = state.advertisement.petSize.stringResId)
                                )
                                state.advertisement.breed?.let {
                                    CategoryItem(
                                        painterId = R.drawable.breed_ison_smallest,
                                        text = stringResource(id = it.nameResId)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(32.dp))
                            Text(
                                modifier = Modifier
                                    .fillMaxWidth(itemsWidthPercent),
                                textAlign = TextAlign.Start,
                                text = when (state.advertisement.adType) {
                                    LostMyPet -> stringResource(id = R.string.lost_in)
                                    FoundAPet -> stringResource(id = R.string.found_in)
                                },
                                style = PoppinsRegular20.copy(
                                    color = DynamicBlack,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Spacer(modifier = Modifier.height(32.dp))
                            MapSection(
                                modifier = Modifier
                                    .fillMaxWidth(itemsWidthPercent)
                                    .height(333.dp),
                                address = state.advertisement.address,
                                coordinates = state.advertisement.coordinates
                            )
                            Spacer(modifier = Modifier.height(32.dp))
                            HorizontalDivider(
                                modifier = Modifier.fillMaxWidth(),
                                thickness = 1.dp,
                                color = CrushedAlmond
                            )
                            Spacer(modifier = Modifier.height(32.dp))
                            Text(
                                modifier = Modifier.fillMaxWidth(itemsWidthPercent),
                                textAlign = TextAlign.Center,
                                text = "ID ${state.advertisement.id}",
                                style = PoppinsRegular14.copy(
                                    color = GrayNo3
                                )
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(bottomButtonHeightDp + 20.dp))
                }
            }
            ScreenHeader(
                modifier = Modifier
                    .fillMaxWidth(itemsWidthPercent)
                    .padding(top = 25.dp)
                    .align(Alignment.TopCenter),
                state = state,
                onBackButtonClick = onBackButtonClick,
                onEditClick = { onEditClick(state.advertisement.id) },
                onShareClick = { onShareClick(state.advertisement.id) },
                onMarkAsFoundClick = { onEvent(AdvertisementEvent.OnMarkAsFoundClick) },
                onDeleteClick = { onEvent(AdvertisementEvent.OnDeleteAdvertisementClick) },
                onReportClick = { onReportClick(state.advertisement.id) }
            )
            if (!state.isCurrentUserOwner) {
                BottomBlurShadow(
                    height = 56.dp + 20.dp,
                    brush = DoNogiColor.BottomBackgroundBlurWhiteBrush
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .background(brush = DoNogiColor.BottomBackgroundBlurWhiteBrush)
                        .align(Alignment.BottomCenter)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(itemsWidthPercent)
                            .align(Alignment.BottomCenter)
                            .padding(bottom = bottomPadding)
                            .onGloballyPositioned { coordinates ->
                                bottomButtonHeightDp =
                                    with(localDensity) { coordinates.size.height.toDp() }
                            }
                    ) {
                        GradientMaterialButtonV2(
                            modifier = Modifier
                                .fillMaxWidth(),
                            enabled = true,
                            elevation = Dimensions.CommonElevation,
                            onClick = {
                                onSendMessageClick(state.advertisement.id)
                            }
                        ) {
                            Text(
                                text = stringResource(id = R.string.send_a_message),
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
    modifier: Modifier = Modifier,
    state: AdvertisementState,
    onBackButtonClick: () -> Unit,
    onEditClick: () -> Unit,
    onShareClick: () -> Unit,
    onMarkAsFoundClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onReportClick: () -> Unit
) {
    var popupControl by remember { mutableStateOf(false) }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(55.dp)
                .background(color = Black_30A, shape = CircleShape)
                .clip(CircleShape)
                .clickable {
                    onBackButtonClick()
                }
        ) {
            Icon(
                modifier = Modifier.align(Alignment.Center),
                painter = painterResource(id = R.drawable.arrow_back),
                contentDescription = stringResource(id = R.string.cont_desc_go_back),
                tint = Color.White
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        if(state.isCurrentUserOwner) {
            Box(
                modifier = Modifier
                    .size(55.dp)
                    .background(color = Black_30A, shape = CircleShape)
                    .clip(CircleShape)
                    .clickable {
                        popupControl = true
                    }
            ) {
                Icon(
                    modifier = Modifier.align(Alignment.Center),
                    painter = painterResource(id = R.drawable.more_icon),
                    contentDescription = stringResource(id = R.string.cont_desc_more),
                    tint = Color.Unspecified
                )

                if (popupControl) {
                    Popup(
                        alignment = Alignment.BottomStart,
                        offset = if ("4eaa4f03-ceb5-4c74-89fd-324d88b3dd05" == state.currentUser?.id) {
                            IntOffset(-400, 620)
                        } else IntOffset(-400, 320),
                        onDismissRequest = { popupControl = false }
                    ) {
                        //if (state.isCurrentUserOwner) {
                        OwnerPopup(
                            onEditClick = {
                                onEditClick()
                                popupControl = false
                            },
                            onShareClick = {
                                onShareClick()
                                popupControl = false
                            },
                            onMarkAsFoundClick = {
                                onMarkAsFoundClick()
                                popupControl = false
                            },
                            onDeleteClick = {
                                onDeleteClick()
                                popupControl = false
                            }
                        )
                        //}
//                    else {
//                        NotOwnerPopup(
//                            onShareClick = onShareClick,
//                            onReportClick = onReportClick
//                        )
//                    }
                    }
                }
            }
        }
    }
}

@Composable
fun OwnerPopup(
    onEditClick: () -> Unit,
    onShareClick: () -> Unit,
    onMarkAsFoundClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(205.dp)
            .border(width = 1.dp, color = Blue3, shape = RoundedCornerShape(15.dp))
            .background(color = Color.White, shape = RoundedCornerShape(15.dp))
    ) {
//        PopupItem(
//            modifier = Modifier.clip(RoundedCornerShape(topStart = 15.dp, topEnd = 15.dp)),
//            painter = painterResource(id = R.drawable.pen_regular),
//            text = stringResource(id = R.string.edit),
//            onClick = onEditClick
//        )
//        HorizontalDivider(
//            thickness = 1.dp,
//            color = Blue3
//        )
//        PopupItem(
//            painter = painterResource(id = R.drawable.share),
//            text = stringResource(id = R.string.share),
//            onClick = onShareClick
//        )
//        HorizontalDivider(
//            thickness = 1.dp,
//            color = Blue3
//        )
        PopupItem(
            painter = painterResource(id = R.drawable.check_regular),
            text = stringResource(id = R.string.mark_as_found),
            onClick = onMarkAsFoundClick
        )
        HorizontalDivider(
            thickness = 1.dp,
            color = Blue3
        )
        PopupItem(
            modifier = Modifier.clip(RoundedCornerShape(bottomStart = 15.dp, bottomEnd = 15.dp)),
            painter = painterResource(id = R.drawable.trash_regular),
            text = stringResource(id = R.string.delete),
            onClick = onDeleteClick
        )
    }
}

@Composable
fun NotOwnerPopup(
    onShareClick: () -> Unit,
    onReportClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(205.dp)
            .border(width = 1.dp, color = Blue3, shape = RoundedCornerShape(15.dp))
            .background(color = Color.White, shape = RoundedCornerShape(15.dp))
    ) {
        PopupItem(
            modifier = Modifier.clip(RoundedCornerShape(topStart = 15.dp, topEnd = 15.dp)),
            painter = painterResource(id = R.drawable.share),
            text = stringResource(id = R.string.share),
            onClick = onShareClick
        )
        HorizontalDivider(
            thickness = 1.dp,
            color = Blue3
        )
        PopupItem(
            modifier = Modifier.clip(RoundedCornerShape(bottomStart = 15.dp, bottomEnd = 15.dp)),
            painter = painterResource(id = R.drawable.report),
            text = stringResource(id = R.string.report),
            onClick = onReportClick
        )
    }
}

@Composable
fun CategoryItem(
    @DrawableRes painterId: Int,
    tint: Color = Color.Unspecified,
    text: String
) {
    Row(
        modifier = Modifier
            .wrapContentWidth()
            .shadow(
                elevation = Dimensions.CommonElevation, shape = RoundedCornerShape(size = 25.dp)
            )
            .background(color = Color.White, shape = RoundedCornerShape(size = 25.dp))
            .padding(start = 18.dp, top = 16.dp, end = 18.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = painterId),
            modifier = if(tint == Color.White) Modifier.border(
                width = 1.dp,
                color = Fulvous,
                shape = CircleShape
            ) else Modifier,
            contentDescription = null,
            tint = tint
        )
        Spacer(modifier = Modifier.width(7.dp))
        Text(
            text = text.lowercase(),
            style = PoppinsRegular16.copy(
                color = GrayNo3,
            )
        )
    }
}

@Composable
private fun MapSection(
    modifier: Modifier = Modifier,
    address: String?,
    coordinates: Coordinates?
) {
    MapCard(
        modifier = modifier,
        address = address,
        coordinates = coordinates,
        headerContentBackgroundColor = Color.White,
        headerContent = {
            Spacer(modifier = Modifier.width(18.dp))
            Icon(
                painter = painterResource(id = R.drawable.location_icon_small_gradient),
                contentDescription = null,
                tint = Color.Unspecified,
            )
            Spacer(modifier = Modifier.width(15.dp))
            Text(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .weight(1f),
                text = address ?: "",
                style = PoppinsRegular16,
                color = BurntMaroon
            )
            Spacer(modifier = Modifier.width(18.dp))
        }
    )
}

@Preview(
    showBackground = true,
    backgroundColor = 0xFFFFF7DA
)
@Composable
fun AdvertisementScreenPreview() {
    PhonePreviewAppTheme {
        AdvertisementScreen(
            state = AdvertisementState(),
            onEvent = { },
            onBackButtonClick = { },
            onEditClick = { },
            onShareClick = { },
            onReportClick = { },
            onSendMessageClick = { }
        )
    }
}
