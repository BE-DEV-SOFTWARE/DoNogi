package com.bereydev.donogi.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState.Loading
import androidx.paging.compose.LazyPagingItems
import com.bereydev.donogi.BOTTOM_BAR_ROUNDED_EXTRA_PADDING
import com.bereydev.donogi.R
import com.bereydev.donogi.data.domain.model.AdType
import com.bereydev.donogi.data.domain.model.Advertisement
import com.bereydev.donogi.ui.common.components.AdvertisementCard
import com.bereydev.donogi.ui.common.components.CollapsingTopAppBar
import com.bereydev.donogi.ui.common.components.DoNogiGlobalStateScreenWrapper
import com.bereydev.donogi.ui.common.components.GradientMaterialButtonV2
import com.bereydev.donogi.ui.common.components.ImageTopAppBar
import com.bereydev.donogi.ui.common.components.LoadingNextPageItem
import com.bereydev.donogi.ui.common.components.PageLoader
import com.bereydev.donogi.ui.common.components.SelectedButton
import com.bereydev.donogi.ui.common.components.SwitchGradientButtons
import com.bereydev.donogi.ui.common.components.customScrollBehavior
import com.bereydev.donogi.ui.extensions.clickableWithoutIndication
import com.bereydev.donogi.ui.home.HomeEvent.CloseFilterSheet
import com.bereydev.donogi.ui.home.HomeEvent.OnClearAllFiltersClick
import com.bereydev.donogi.ui.home.HomeEvent.OnFilterGenderClick
import com.bereydev.donogi.ui.home.HomeEvent.OnFilterPetColorsChose
import com.bereydev.donogi.ui.home.HomeEvent.OnFilterSizeClick
import com.bereydev.donogi.ui.home.HomeEvent.OnFilterTypeClick
import com.bereydev.donogi.ui.home.HomeEvent.OnFoundAPetClick
import com.bereydev.donogi.ui.home.HomeEvent.OnLostMyPetClick
import com.bereydev.donogi.ui.home.HomeEvent.OnSaveFiltersClick
import com.bereydev.donogi.ui.home.HomeEvent.ShowFilterSheet
import com.bereydev.donogi.ui.home.uiModels.AdvertisementHeader
import com.bereydev.donogi.ui.home.uiModels.AdvertisementItem
import com.bereydev.donogi.ui.home.uiModels.AdvertisementNotPerfectMatchHeader
import com.bereydev.donogi.ui.home.uiModels.AdvertisementPerfectMatchHeader
import com.bereydev.donogi.ui.sheets.FilterBottomSheet
import com.bereydev.donogi.ui.theme.Cowpeas
import com.bereydev.donogi.ui.theme.Dimensions
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.Percentage
import com.bereydev.donogi.ui.theme.PoppinsBold16
import com.bereydev.donogi.ui.theme.PoppinsRegular16
import com.bereydev.donogi.ui.theme.PoppinsRegular24
import com.bereydev.donogi.ui.theme.PoppinsRegular32
import com.bereydev.donogi.utils.maps.LocationConstants
import com.bereydev.donogi.utils.maps.hasLocationPermission
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import kotlinx.coroutines.launch

private val itemsWidthPercent = Percentage.percent_90

private const val KEY_TOOLBAR_VISIBILITY_ITEM_TRIGGER = "toolbarVisibilityTrigger"

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class, ExperimentalPermissionsApi::class)
@Composable
fun HomeScreen(
    state: HomeState,
    onEvent: (HomeEvent) -> Unit,
    advertisementPagingItems: LazyPagingItems<AdvertisementItem>,
    onCreateAccountClick: () -> Unit,
    onLoginClick: () -> Unit = {},
    onAdvertisementClick: (advertisementId: String) -> Unit,
    onAddAdClick: () -> Unit,
    onSelectPetsBreedClick: () -> Unit,
    onSelectLocationClick: () -> Unit,
) {
    val pullRefreshState = rememberPullRefreshState(
        refreshing = state.isRefreshing,
        refreshThreshold = 120.dp,
        onRefresh = {
            onEvent(HomeEvent.Refresh)
        }
    )

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val selectedButton = when (state.savedFilters.selectedAdType) {
        AdType.FoundAPet -> SelectedButton.First
        AdType.LostMyPet -> SelectedButton.Second
    }

    val context = LocalContext.current
    val permissionState = rememberMultiplePermissionsState(
        permissions = LocationConstants.locationPermissions
    )

    val scrollState = rememberTopAppBarState()
    val scrollBehavior = customScrollBehavior(scrollState)

    LaunchedEffect(!context.hasLocationPermission(), key2 = state.filterSheetShown) {
        if (state.filterSheetShown) {
            permissionState.launchMultiplePermissionRequest()
            onEvent(ShowFilterSheet)
        }
    }

    DoNogiGlobalStateScreenWrapper(
        showError = state.isError,
        showAuthError = state.isAuthError,
        backButtonVisible = false,
        navBarShown = true,
        showLoading = state.isLoading,
        onCreateAccountClick = onCreateAccountClick,
        onLoginClick = onLoginClick
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pullRefresh(pullRefreshState)
        ) {
            val coroutineContext = rememberCoroutineScope()
            val lazyListState = rememberLazyListState()
            val isItemWithKeyInView by remember {
                derivedStateOf {
                    lazyListState.layoutInfo
                        .visibleItemsInfo
                        .any { it.key == KEY_TOOLBAR_VISIBILITY_ITEM_TRIGGER }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .nestedScroll(scrollBehavior.nestedScrollConnection),
                horizontalAlignment = Alignment.CenterHorizontally,
                state = lazyListState
            ) {
                item {
                    ImageTopAppBar(
                        imageRes = R.drawable.home_top_bar_background
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(20.dp))
                    SwitchGradientButtons(
                        modifier = Modifier
                            .fillMaxWidth(itemsWidthPercent)
                            .height(58.dp),
                        elevation = Dimensions.CommonElevation,
                        selectedButton = selectedButton,
                        firstButtonTitle = stringResource(id = R.string.i_lost_my_pet),
                        secondButtonTitle = stringResource(id = R.string.i_found_a_pet),
                        onFirstButtonClick = {
                            onEvent(OnLostMyPetClick(true))
                        },
                        onSecondButtonClick = {
                            onEvent(OnFoundAPetClick(true))
                        }
                    )
                }
                item(key = KEY_TOOLBAR_VISIBILITY_ITEM_TRIGGER) {
                    Spacer(modifier = Modifier.height(20.dp))
                }

                if(advertisementPagingItems.loadState.refresh is Loading || state.isRefreshing) {
                    item {
                        Spacer(modifier = Modifier.height(5.dp))
                        PageLoader()
                        Spacer(modifier = Modifier.height(5.dp))
                    }
                }

                if (advertisementPagingItems.itemCount > 0) {
                    items(advertisementPagingItems.itemCount) { index ->
                        advertisementPagingItems[index]?.let { advertisementItem ->
                            when (advertisementItem) {
                                is AdvertisementPerfectMatchHeader -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(itemsWidthPercent)
                                    ) {
                                        Text(
                                            text = stringResource(id = R.string.best_match),
                                            style = PoppinsRegular24,
                                            color = Cowpeas,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.weight(1f))
                                        Icon(
                                            modifier = Modifier.clickableWithoutIndication {
                                                onEvent(ShowFilterSheet)
                                            },
                                            painter = painterResource(id = R.drawable.filter),
                                            contentDescription = stringResource(id = R.string.cont_desc_filter),
                                            tint = Color.Unspecified
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(20.dp))
                                    advertisementPagingItems.run {
                                        when {
                                            loadState.refresh is Loading || state.isRefreshing -> {

                                            }
                                        }
                                    }
                                    if (advertisementItem.isEmpty) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth(itemsWidthPercent)
                                                .height(120.dp)
                                                .shadow(
                                                    elevation = Dimensions.CommonElevation,
                                                    shape = RoundedCornerShape(size = 15.dp)
                                                )
                                                .background(
                                                    color = Color.White, shape = RoundedCornerShape(15.dp)
                                                )
                                                .padding(horizontal = 15.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Image(
                                                painter = painterResource(id = R.drawable.confused_dog),
                                                contentDescription = null
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = stringResource(id = R.string.currently_no_best_matches),
                                                style = PoppinsBold16.copy(
                                                    color = Cowpeas
                                                )
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(20.dp))
                                    }
                                }

                                is AdvertisementNotPerfectMatchHeader -> {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Column(
                                        modifier = Modifier.fillMaxWidth(itemsWidthPercent)
                                    ) {
                                        Text(
                                            text = stringResource(id = R.string.similar_pets),
                                            style = PoppinsRegular24,
                                            color = Cowpeas,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(20.dp))
                                }

                                is AdvertisementHeader -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(itemsWidthPercent)
                                    ) {
                                        Text(
                                            text = stringResource(
                                                id = if(state.savedFilters.selectedAdType == AdType.FoundAPet) {
                                                    R.string.recently_found
                                                } else R.string.recently_lost
                                            ),
                                            style = PoppinsRegular24,
                                            color = Cowpeas,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.weight(1f))
                                        Icon(
                                            modifier = Modifier.clickableWithoutIndication {
                                                onEvent(ShowFilterSheet)
                                            },
                                            painter = painterResource(id = R.drawable.filter),
                                            contentDescription = stringResource(id = R.string.cont_desc_filter),
                                            tint = Color.Unspecified
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(20.dp))
                                }

                                is Advertisement -> {
                                    AdvertisementCard(
                                        modifier = Modifier.fillMaxWidth(itemsWidthPercent),
                                        advertisement = advertisementItem,
                                        elevation = CardDefaults.cardElevation(21.dp),
                                        onClick = {
                                            onAdvertisementClick(advertisementItem.id)
                                        },
                                    )
                                    Spacer(modifier = Modifier.height(20.dp))
                                }
                            }
                            if(advertisementPagingItems.loadState.append is Loading) {
                                LoadingNextPageItem()
                            }
                        }
                    }
                } else if (advertisementPagingItems.itemCount == 0 &&
                    advertisementPagingItems.loadState.refresh !is Loading
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(itemsWidthPercent)
                        ) {
                            Text(
                                text = stringResource(id = R.string.recently_found),
                                style = PoppinsRegular24,
                                color = Cowpeas,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(
                                modifier = Modifier.clickableWithoutIndication {
                                    onEvent(ShowFilterSheet)
                                },
                                painter = painterResource(id = R.drawable.filter),
                                contentDescription = stringResource(id = R.string.cont_desc_filter),
                                tint = Color.Unspecified
                            )
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                        Image(
                            modifier = Modifier.fillMaxWidth(0.5f),
                            painter = painterResource(id = R.drawable.confused_dog),
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            modifier = Modifier.fillMaxWidth(itemsWidthPercent),
                            text = stringResource(id = R.string.no_pets_matching_your_categories),
                            style = PoppinsRegular16.copy(
                                color = GrayNo4
                            )
                        )
                    }
                }

                if (!state.isRefreshing && advertisementPagingItems.loadState.refresh !is Loading) {
                    if (advertisementPagingItems.itemCount > 0) {
                        item {
                            Spacer(modifier = Modifier.height(20.dp))
                            Text(
                                modifier = Modifier.padding(horizontal = 80.dp),
                                text = stringResource(id = R.string.no_more_pets),
                                style = MaterialTheme.typography.displayLarge,
                                color = GrayNo4,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(40.dp))
                        GradientMaterialButtonV2(
                            modifier = Modifier
                                .fillMaxWidth(itemsWidthPercent),
                            elevation = 21.dp,
                            onClick = onAddAdClick,
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(
                                    start = 24.dp,
                                    end = 24.dp,
                                    top = 15.dp,
                                    bottom = 10.dp
                                )
                            ) {
                                Text(
                                    text = stringResource(id = R.string.you_didnt_find_your_pet),
                                    color = Color.White,
                                    style = PoppinsRegular16
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(id = R.string.add_ad),
                                        style = PoppinsRegular32,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Icon(
                                        painter = painterResource(id = R.drawable.arrow_front_long),
                                        contentDescription = null,
                                        tint = Color.Unspecified
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(40.dp + BOTTOM_BAR_ROUNDED_EXTRA_PADDING))
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .clipToBounds()
            ) {
                // wrapping so we don't see a toolbar flick
                if (isItemWithKeyInView.not()) {
                    CollapsingTopAppBar(
                        topBarHeight = 92.dp,
                        show = isItemWithKeyInView.not(),
                        textRes = when (state.savedFilters.selectedAdType) {
                            AdType.LostMyPet -> R.string.i_lost_my_pet
                            AdType.FoundAPet -> R.string.i_found_a_pet
                        },
                        onFilterIconClick = {
                            onEvent(ShowFilterSheet)
                        },
                        scrollBehavior = scrollBehavior,
                        onLogoIconClick = {
                            coroutineContext.launch {
                                lazyListState.animateScrollToItem(0, 0)
                            }
                        }
                    )
                }
            }
            PullRefreshIndicator(
                modifier = Modifier.align(Alignment.TopCenter),
                refreshing = state.isRefreshing,
                state = pullRefreshState,
                contentColor = Cowpeas,
                scale = true
            )
        }
    }

    if (state.filterSheetShown) {
        FilterBottomSheet(
            sheetState = sheetState,
            onDismissRequest = {
                onEvent(CloseFilterSheet)
            },
            selectedButton = selectedButton,
            selectedGender = state.savedFilters.selectedGender,
            selectedSize = state.savedFilters.selectedSize,
            selectedColors = state.savedFilters.selectedColors,
            selectedType = state.savedFilters.selectedPetType,
            selectedBreed = state.savedFilters.selectedBreed,
            selectedAddress = state.savedFilters.selectedAddress,
            onLostMyPetButtonClick = {
                onEvent(OnLostMyPetClick())
            },
            onFoundAPetButtonClick = {
                onEvent(OnFoundAPetClick())
            },
            onGenderClick = {
                onEvent(OnFilterGenderClick(it))
            },
            onSizeClick = {
                onEvent(OnFilterSizeClick(it))
            },
            onColorClick = {
                onEvent(OnFilterPetColorsChose(it))
            },
            onTypeClick = {
                onEvent(OnFilterTypeClick(it))
            },
            onSelectPetsBreedClick = onSelectPetsBreedClick,
            onSelectLocationClick = onSelectLocationClick,
            onClearAllFiltersClick = { onEvent(OnClearAllFiltersClick) },
            onSaveFiltersClick = { onEvent(OnSaveFiltersClick) }
        )
    }
}
