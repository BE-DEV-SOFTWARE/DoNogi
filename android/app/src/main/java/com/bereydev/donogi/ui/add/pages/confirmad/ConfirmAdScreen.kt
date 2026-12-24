package com.bereydev.donogi.ui.add.pages.confirmad

import android.location.Address
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickMultipleVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.R
import com.bereydev.donogi.data.domain.model.AdType
import com.bereydev.donogi.data.domain.model.AdType.LostMyPet
import com.bereydev.donogi.data.domain.model.Breed
import com.bereydev.donogi.data.domain.model.Gender
import com.bereydev.donogi.data.domain.model.PetColor
import com.bereydev.donogi.data.domain.model.PetColor.White
import com.bereydev.donogi.data.domain.model.PetSize
import com.bereydev.donogi.data.domain.model.PetType
import com.bereydev.donogi.ui.add.AddAdEvent
import com.bereydev.donogi.ui.add.AddAdState
import com.bereydev.donogi.ui.add.MAX_PHOTOS_NO
import com.bereydev.donogi.ui.add.pages.photos.AddImageTile
import com.bereydev.donogi.ui.add.pages.photos.ImageTile
import com.bereydev.donogi.ui.add.pages.profile.GoToRoundedAssignableButton
import com.bereydev.donogi.ui.add.pages.profile.PetTypeGenderBox
import com.bereydev.donogi.ui.common.components.GradientMaterialButtonV2
import com.bereydev.donogi.ui.common.components.HeaderBlurryComponent
import com.bereydev.donogi.ui.common.components.InteractiveMapCard
import com.bereydev.donogi.ui.common.components.doNogiDefaultColors
import com.bereydev.donogi.ui.sheets.AdSubmittedBottomSheet
import com.bereydev.donogi.ui.sheets.CalendarBottomSheet
import com.bereydev.donogi.ui.sheets.PetColorBottomSheet
import com.bereydev.donogi.ui.sheets.PetSizeBottomSheet
import com.bereydev.donogi.ui.sheets.PetTypeBottomSheet
import com.bereydev.donogi.ui.theme.Beige
import com.bereydev.donogi.ui.theme.BurntMaroon
import com.bereydev.donogi.ui.theme.Cowpeas
import com.bereydev.donogi.ui.theme.Dimensions
import com.bereydev.donogi.ui.theme.DoombullBrown
import com.bereydev.donogi.ui.theme.Fulvous
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.GrayNo4_73A
import com.bereydev.donogi.ui.theme.Percentage
import com.bereydev.donogi.ui.theme.PoppinsRegular16
import com.bereydev.donogi.ui.theme.PoppinsRegular20
import com.bereydev.donogi.utils.formatToString
import com.bereydev.donogi.utils.maps.getPrettyAddress
import com.google.android.gms.maps.model.LatLng
import java.time.LocalDate

private val widthPercentage = Percentage.percent_90
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmAdScreen(
    state: AddAdState,
    onEvent: (AddAdEvent) -> Unit,
    onBackArrowClick: () -> Unit,
    onBreedClick: () -> Unit,
    onMapClick: () -> Unit,
    onAdPosted: () -> Unit
) {
    val context =  LocalContext.current

    val adSubmittedBottomSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { false }
    )
    var showAdSubmittedBottomSheet by remember { mutableStateOf(false) }

    LaunchedEffect(key1 = state) {
        if(state.postedAd != null) {
            showAdSubmittedBottomSheet = true
        }

        if(state.errorMessage != null) {
            Toast.makeText(context, state.errorMessage, Toast.LENGTH_LONG).show()
            onEvent(AddAdEvent.ErrorMessageShown)
        }
    }


    Box(modifier = Modifier.fillMaxSize()) {
        HeaderBlurryComponent(
            title = stringResource(id = R.string.confirm_your_ad),
            closeButtonVisible = false,
            onBackArrowClick = onBackArrowClick,
            bottomButtonEnabled = state.petProfileMandatoryFieldsFilled,
            bottomButtonText = when {
                state.pictures.isEmpty() -> stringResource(id = R.string.add_at_least_one_image)
                state.description.isNullOrBlank() -> stringResource(id = R.string.continue_without_details)
                state.petColors.isEmpty() -> stringResource(id = R.string.select_at_least_one_color)
                state.petSize == null -> stringResource(id = R.string.select_a_pet_size)
                state.addressFromCoordinates == null -> stringResource(id = R.string.select_valid_location)
                else -> stringResource(id = R.string.publish_my_ad_now)
            },
            onBottomButtonClick = {
                onEvent(AddAdEvent.OnPublishAdClick)
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Spacer(modifier = Modifier.height(innerPadding.calculateTopPadding()))
                }
                item {
                    Spacer(modifier = Modifier.height(20.dp))
                    PhotosSection(
                        modifier = Modifier
                            .fillMaxWidth(widthPercentage), //TODO: fix to use wrapcontentheight
                        pictures = state.pictures,
                        onPictureDeleteClick = { onEvent(AddAdEvent.OnPictureDeleteClick(it)) },
                        onAddPictures = { onEvent(AddAdEvent.OnAddPictures(it)) }
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                }
                item {
                    TypeSection(
                        selectedAdType = state.adType,
                        onAdTypeClick = { onEvent(AddAdEvent.OnAdTypeClick(it)) }
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                }
                item {
                    DescriptionSection(
                        detailsText = state.description,
                        onDetailsTextChange = { onEvent(AddAdEvent.OnDescriptionChange(it)) }
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                }
                item {
                    PetProfileSection(
                        selectedPetType = state.petType,
                        selectedGender = state.gender,
                        selectedPetColors = state.petColors,
                        selectedPetSize = state.petSize,
                        selectedBreed = state.breed,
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
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                }
                item {
                    DateAndLocationSection(
                        selectedDate = state.date,
                        onDateSaveClick = {
                            onEvent(AddAdEvent.OnDateClick(it))
                        },
                        selectedAddress = state.addressFromCoordinates,
                        currentLocation = state.userLocation,
                        onLocationPermissionsGranted = {
                            onEvent(AddAdEvent.OnLocationPermissionGranted)
                        },
                        onMapClick = onMapClick
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Spacer(modifier = Modifier.height(innerPadding.calculateBottomPadding()))
                }
            }
        }
        if(state.postingAdInProgress) {
            Surface(
                modifier = Modifier
                    .fillMaxSize(),
                color = GrayNo4_73A
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center), color = DoombullBrown
                    )
                }
            }
        }
    }

    if (showAdSubmittedBottomSheet) {
        AdSubmittedBottomSheet(
            onConfirmButtonClick = {
                onAdPosted()
            },
            sheetState = adSubmittedBottomSheetState
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PhotosSection(
    modifier: Modifier,
    pictures: List<Uri>,
    onPictureDeleteClick: (Uri) -> Unit,
    onAddPictures: (pictures: List<Uri>) -> Unit
) {
    val multiplePhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = PickMultipleVisualMedia(5),
        onResult = {
            onAddPictures(it)
        }
    )
    FlowRow(
        modifier = modifier,
        maxItemsInEachRow = 3
    ) {
        pictures.map {
            Box(modifier = Modifier.size(120.dp)) {
                ImageTile(
                    uri = it,
                    onDeleteClick = { onPictureDeleteClick(it) }
                )
            }
        }
        if(pictures.size < MAX_PHOTOS_NO) {
            AddImageTile {
                multiplePhotoPickerLauncher.launch(
                    PickVisualMediaRequest(ImageOnly)
                )
            }
        }
    }
}

@Composable
fun TypeSection(
    selectedAdType: AdType?,
    onAdTypeClick: (AdType) -> Unit
) {
    Section(title = stringResource(id = R.string.you_are_looking_for)) {
        Row {
            GradientMaterialButtonV2(
                modifier = Modifier
                    .weight(1f)
                    .height(59.dp),
                onClick = { onAdTypeClick(LostMyPet) },
                elevation = Dimensions.CommonElevation,
                shape = RoundedCornerShape(20.dp),
                isSelected = selectedAdType == LostMyPet
            ) {
                Text(
                    text = stringResource(id = R.string.pet),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = if (selectedAdType == LostMyPet) {
                            FontWeight.Bold
                        } else {
                            null
                        },
                        color = if (selectedAdType == LostMyPet) {
                            Color.White
                        } else {
                            MaterialTheme.colorScheme.onPrimary
                        }
                    )
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            GradientMaterialButtonV2(
                modifier = Modifier
                    .weight(1f)
                    .height(59.dp),
                onClick = { onAdTypeClick(AdType.FoundAPet) },
                elevation = Dimensions.CommonElevation,
                shape = RoundedCornerShape(20.dp),
                isSelected = selectedAdType == AdType.FoundAPet
            ) {
                Text(
                    text = stringResource(id = R.string.owner),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = if (selectedAdType == AdType.FoundAPet) {
                            FontWeight.Bold
                        } else {
                            null
                        },
                        color = if (selectedAdType == AdType.FoundAPet) {
                            Color.White
                        } else {
                            MaterialTheme.colorScheme.onPrimary
                        }
                    )
                )
            }
        }
    }
}

@Composable
fun DescriptionSection(
    detailsText: String?,
    onDetailsTextChange: (String) -> Unit
) {
    val maxDetailsTextLength = 500
    var details by remember {
        mutableStateOf(detailsText?:"")
    }

    Section(title = stringResource(id = R.string.description)) {
        OutlinedTextField(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 109.dp)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetProfileSection(
    selectedPetType: PetType,
    selectedGender: Gender,
    selectedPetColors: List<PetColor>,
    selectedPetSize: PetSize?,
    selectedBreed: Breed,
    onPetSaveClick: (PetType, Gender) -> Unit,
    onPetColorSaveClick: (List<PetColor>) -> Unit,
    onPetSizeSaveClick: (PetSize?) -> Unit,
    onBreedClick: () -> Unit,
) {

    val petTypeBottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showPetTypeBottomSheet by remember { mutableStateOf(false) }

    val petColorBottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showPetColorBottomSheet by remember { mutableStateOf(false) }

    val petSizeBottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showPetSizeBottomSheet by remember { mutableStateOf(false) }

    Section(title = stringResource(id = R.string.pet_profile)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                PetTypeGenderBox(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f),
                    selectedPetType = selectedPetType,
                    selectedGender = selectedGender,
                    onClick = {
                        showPetTypeBottomSheet = true
                    }
                )
                Spacer(modifier = Modifier.width(15.dp))
                Column(modifier = Modifier.weight(1f)) {
                    GoToRoundedAssignableButton(
                        modifier = Modifier.height(80.dp),
                        elevation = Dimensions.CommonElevation,
                        backgroundColor = Beige,
                        painter = painterResource(id = R.drawable.color_icon),
                        text = stringResource(id = R.string.colors),
                        selectedItemsLabel = if (selectedPetColors.isNotEmpty()) {
                            {
                                Row {
                                    selectedPetColors.map {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Icon(
                                            modifier = if (it == White) Modifier.border(
                                                width = 1.dp,
                                                color = Fulvous,
                                                shape = CircleShape
                                            ) else Modifier,
                                            painter = painterResource(id = R.drawable.color_container_small),
                                            contentDescription = null,
                                            tint = it.colorValue
                                        )
                                    }
                                }
                            }
                        } else null,
                        onClick = {
                            showPetColorBottomSheet = true
                        }
                    )
                    Spacer(modifier = Modifier.height(15.dp))
                    GoToRoundedAssignableButton(
                        modifier = Modifier.height(80.dp),
                        elevation = Dimensions.CommonElevation,
                        backgroundColor = Beige,
                        painter = painterResource(
                            id = if(selectedPetSize != null) R.drawable.size_icon_gradient else R.drawable.size_icon
                        ),
                        text = stringResource(id = selectedPetSize?.stringResId ?: R.string.size),
                        onClick = {
                            showPetSizeBottomSheet = true
                        }
                    )
                }
            }
            if(selectedPetType == PetType.Dog || selectedPetType == PetType.Cat) {
                Spacer(modifier = Modifier.height(15.dp))
                GoToRoundedAssignableButton(
                    modifier = Modifier.height(80.dp),
                    elevation = Dimensions.CommonElevation,
                    backgroundColor = Beige,
                    painter = painterResource(
                        id = if(selectedBreed != Breed.noBreed) R.drawable.breed_icon_gradient else R.drawable.breed_icon
                    ),
                    text = stringResource(id = selectedBreed.nameResId),
                    onClick = onBreedClick
                )
            }
        }
    }

    if (showPetTypeBottomSheet) {
        PetTypeBottomSheet(
            onDismissRequest = { showPetTypeBottomSheet = false },
            sheetState = petTypeBottomSheetState,
            selectedTypeDefault = selectedPetType,
            selectedGenderDefault = selectedGender,
            onPetSaveClick = onPetSaveClick
        )
    }

    if (showPetColorBottomSheet) {
        PetColorBottomSheet(
            onDismissRequest = { showPetColorBottomSheet = false },
            sheetState = petColorBottomSheetState,
            selectedColorsDefault = selectedPetColors,
            onColorSaveClick = onPetColorSaveClick
        )
    }

    if (showPetSizeBottomSheet) {
        PetSizeBottomSheet(
            onDismissRequest = { showPetSizeBottomSheet = false },
            sheetState = petSizeBottomSheetState,
            selectedPetSizeDefault = selectedPetSize,
            onPetSizeClick = onPetSizeSaveClick
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateAndLocationSection(
    selectedDate: LocalDate,
    onDateSaveClick: (LocalDate) -> Unit,
    selectedAddress: Address?,
    currentLocation: LatLng?,
    onLocationPermissionsGranted: () -> Unit,
    onMapClick: () -> Unit
) {
    val locale = LocalContext.current.resources.configuration.locales[0]

    val dateSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var dateBottomSheet by remember { mutableStateOf(false) }

    Section(title = stringResource(id = R.string.date_and_location)) {
        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            shape = RoundedCornerShape(100.dp),
            elevation = ButtonDefaults.buttonElevation(Dimensions.CommonElevation),
            colors = ButtonDefaults.buttonColors(
                containerColor = Beige
            ),
            onClick = {
                dateBottomSheet = true
            }
        ) {
            Icon(
                painter = painterResource(id = R.drawable.calendar),
                contentDescription = null,
                tint = Color.Unspecified
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                modifier = Modifier.weight(1f),
                text = selectedDate.formatToString(
                    locale = locale
                ),
                style = PoppinsRegular16.copy(color = GrayNo4),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(12.dp))
            Icon(
                painter = painterResource(id = R.drawable.arrow_front),
                contentDescription = null,
                tint = Color.Unspecified
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        MapSection(
            modifier = Modifier
                .fillMaxWidth()
                .height(333.dp),
            selectedAddress = selectedAddress,
            currentLocation = currentLocation,
            onLocationPermissionsGranted = onLocationPermissionsGranted,
            onClick = onMapClick
        )
    }

    if (dateBottomSheet) {
        CalendarBottomSheet(
            onDismissRequest = { dateBottomSheet = false },
            sheetState = dateSheetState,
            date = selectedDate,
            onDateSaveClick = onDateSaveClick
        )
    }
}

@Composable
fun Section(
    title: String,
    content: @Composable (ColumnScope.() -> Unit)
) {
    Column(modifier = Modifier.fillMaxWidth(widthPercentage)) {
        Text(
            text = title,
            style = PoppinsRegular20.copy(color = Cowpeas, fontWeight = FontWeight.SemiBold)
        )
        Spacer(modifier = Modifier.height(20.dp))
        content()
    }
}

@Composable
private fun MapSection(
    modifier: Modifier = Modifier,
    selectedAddress: Address?,
    currentLocation: LatLng?,
    onLocationPermissionsGranted: () -> Unit,
    onClick: () -> Unit
) {
    InteractiveMapCard(
        modifier = modifier,
        selectedAddress = selectedAddress,
        currentLocation = currentLocation,
        onClick = onClick,
        headerContentBackgroundColor = Color.White,
        onLocationPermissionsGranted = onLocationPermissionsGranted,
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
                text = selectedAddress?.getPrettyAddress()
                    ?: stringResource(id = R.string.where_have_you_seen_your_pet_last),
                style = PoppinsRegular16,
                color = BurntMaroon
            )
            Spacer(modifier = Modifier.width(18.dp))
        }
    )
}
