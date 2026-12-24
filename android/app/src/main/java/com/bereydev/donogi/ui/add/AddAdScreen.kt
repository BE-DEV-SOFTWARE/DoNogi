package com.bereydev.donogi.ui.add

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.add.pages.date.AddDatePage
import com.bereydev.donogi.ui.add.pages.details.DetailsPage
import com.bereydev.donogi.ui.add.pages.photos.PhotosPage
import com.bereydev.donogi.ui.add.pages.profile.PetProfilePage
import com.bereydev.donogi.ui.add.pages.type.TypePage
import com.bereydev.donogi.ui.common.components.HeaderComponent
import kotlinx.coroutines.launch
import timber.log.Timber

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AddAdScreen(
    state: AddAdState,
    onEvent: (AddAdEvent) -> Unit,
    onBackArrowClick: () -> Unit,
    onCloseClick: () -> Unit,
    onContinueClick: () -> Unit,
    onBreedClick: () -> Unit,
    onMapClick: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = {
        state.pageCount
    })
    val coroutineScope = rememberCoroutineScope()

    BackHandler {
        if(pagerState.canScrollBackward) {
            coroutineScope.launch {
                pagerState.animateScrollToPage(pagerState.currentPage - 1)
            }
        } else {
            Timber.d("BackHandler")
            onBackArrowClick()
        }
    }
    HeaderComponent(
        title = when(pagerState.currentPage) {
            0 -> stringResource(id = R.string.add_your_ad)
            1 -> stringResource(id = R.string.add_photos)
            2 -> stringResource(id = R.string.pet_profile)
            3 -> stringResource(id = R.string.add_date)
            4 -> stringResource(id = R.string.add_details)
            else -> ""
        },
        bottomButtonEnabled = !(pagerState.currentPage == 0 && state.adType == null)
                && !(pagerState.currentPage == 1 && state.pictures.isEmpty())
                && !(pagerState.currentPage == 2 && !state.petProfileMandatoryFieldsFilled),
        bottomButtonText = when {
            pagerState.currentPage == 1 && state.pictures.isEmpty() -> stringResource(id = R.string.add_at_least_one_image)
            pagerState.currentPage == 4 && state.description.isNullOrBlank() -> stringResource(id = R.string.continue_without_details)
            pagerState.currentPage == 2 && state.petColors.isEmpty() -> stringResource(id = R.string.select_at_least_one_color)
            pagerState.currentPage == 2 && state.petSize == null -> stringResource(id = R.string.select_a_pet_size)
            pagerState.currentPage == 2 && state.addressFromCoordinates == null -> stringResource(id = R.string.select_valid_location)
            else -> stringResource(id = R.string.continue_)
        },
        onBackArrowClick = {
            if(pagerState.canScrollBackward) {
                coroutineScope.launch {
                    pagerState.animateScrollToPage(pagerState.currentPage - 1)
                }
            } else {
                onBackArrowClick()
            }
        },
        onCloseClick = onCloseClick,
        onBottomButtonClick = {
            if(pagerState.canScrollForward) {
                coroutineScope.launch {
                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                }
            } else {
                onContinueClick()
            }
        },
    ) {
        HorizontalPager(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            state = pagerState,
            userScrollEnabled = false
        ) { page ->
            when(page) {
                0 -> TypePage(state.adType, onAdTypeClick = { onEvent(AddAdEvent.OnAdTypeClick(it)) })
                1 -> PhotosPage(
                    state.pictures,
                    onAddPictures = { onEvent(AddAdEvent.OnAddPictures(it)) },
                    onPictureDeleteClick = { onEvent(AddAdEvent.OnPictureDeleteClick(it)) }
                )
                2 -> PetProfilePage(
                    selectedPetType = state.petType,
                    selectedGender = state.gender,
                    selectedPetColors = state.petColors,
                    selectedPetSize = state.petSize,
                    selectedBreed = state.breed,
                    isAddressLoading = state.isAddressLoading,
                    currentLocation = state.userLocation,
                    selectedAddress = state.addressFromCoordinates,
                    onPetSaveClick = { petType, gender ->
                        onEvent(AddAdEvent.OnPetSaveClick(petType, gender))
                    },
                    onPetColorSaveClick = {
                        onEvent(AddAdEvent.OnPetColorsSaveClick(it))
                    },
                    onPetSizeSaveClick = {
                        onEvent(AddAdEvent.OnPetSizeSaveClick(it))
                    },
                    onBreedClick = onBreedClick,
                    onLocationPermissionsGranted = {
                        onEvent(AddAdEvent.OnLocationPermissionGranted)
                    },
                    onMapClick = onMapClick
                )
                3 -> AddDatePage(
                    selectedDate = state.date,
                    onDateClick = {
                        onEvent(AddAdEvent.OnDateClick(it))
                    }
                )
                4 -> {
                    onEvent(AddAdEvent.OnNearlyOnLastStep)
                    DetailsPage(
                        detailsText = state.description,
                        onDetailsTextChange = {
                            onEvent(AddAdEvent.OnDescriptionChange(it))
                        }
                    )
                }
                else -> {}
            }
        }
        Spacer(modifier = Modifier.height(25.dp))
        ProgressPageIndicator(
            pagerState = pagerState
        )
    }
}
