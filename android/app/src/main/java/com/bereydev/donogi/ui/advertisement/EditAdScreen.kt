package com.bereydev.donogi.ui.advertisement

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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.bereydev.donogi.R
import com.bereydev.donogi.data.domain.model.AdType
import com.bereydev.donogi.data.domain.model.Breed
import com.bereydev.donogi.data.domain.model.Gender
import com.bereydev.donogi.data.domain.model.PetColor
import com.bereydev.donogi.data.domain.model.PetColor.White
import com.bereydev.donogi.data.domain.model.PetSize
import com.bereydev.donogi.data.domain.model.PetType
import com.bereydev.donogi.ui.add.pages.photos.AddImageTile
import com.bereydev.donogi.ui.add.pages.profile.GoToRoundedAssignableButton
import com.bereydev.donogi.ui.add.pages.profile.PetTypeGenderBox
import com.bereydev.donogi.ui.advertisement.EditAdEvent.OnAdTypeClick
import com.bereydev.donogi.ui.advertisement.EditAdEvent.OnAddPictures
import com.bereydev.donogi.ui.advertisement.EditAdEvent.OnDateClick
import com.bereydev.donogi.ui.advertisement.EditAdEvent.OnDescriptionChange
import com.bereydev.donogi.ui.advertisement.EditAdEvent.OnPetColorsSaveClick
import com.bereydev.donogi.ui.advertisement.EditAdEvent.OnPetSaveClick
import com.bereydev.donogi.ui.advertisement.EditAdEvent.OnPetSizeSaveClick
import com.bereydev.donogi.ui.advertisement.EditAdEvent.OnSaveAdClick
import com.bereydev.donogi.ui.common.components.DoNogiGlobalStateScreenWrapper
import com.bereydev.donogi.ui.common.components.GradientMaterialButton
import com.bereydev.donogi.ui.common.components.HeaderComponent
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
fun EditAdScreen(
    state: EditAdState,
    onEvent: (EditAdEvent) -> Unit,
    onBackButtonClick: () -> Unit,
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
        if(state.updatedAd != null) {
            showAdSubmittedBottomSheet = true
        }

        if(state.errorMessage != null) {
            Toast.makeText(context, state.errorMessage, Toast.LENGTH_LONG).show()
            onEvent(EditAdEvent.ErrorMessageShown)
        }
    }


    DoNogiGlobalStateScreenWrapper(
        showError = state.isError,
        backButtonVisible = true,
        showLoading = state.isLoading,
        onBackButtonClick = onBackButtonClick
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            HeaderComponent(
                title = stringResource(id = R.string.edit_ad),
                closeButtonVisible = false,
                onBackArrowClick = onBackButtonClick,
                bottomButtonEnabled = state.petProfileMandatoryFieldsFilled,
                bottomButtonText = stringResource(id = R.string.save),
                onBottomButtonClick = {
                    onEvent(OnSaveAdClick)
                }
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item {
                        PhotosSection(
                            modifier = Modifier
                                .fillMaxWidth(widthPercentage), //TODO: fix to use wrapcontentheight
                            pictures = state.pictures,
                            onAddPictures = { onEvent(OnAddPictures(it)) }
                        )
                        Spacer(modifier = Modifier.height(48.dp))
                    }
                    item {
                        TypeSection(
                            selectedAdType = state.adType,
                            onAdTypeClick = { onEvent(OnAdTypeClick(it)) }
                        )
                        Spacer(modifier = Modifier.height(32.dp))
                    }
                    item {
                        DescriptionSection(
                            details = state.description?:"",
                            onDetailsTextChange = {
                                onEvent(OnDescriptionChange(it))
                            }
                        )
                        Spacer(modifier = Modifier.height(32.dp))
                    }
                    item {
                        PetProfileSection(
                            selectedPetType = state.petType,
                            selectedGender = state.gender,
                            selectedPetColors = state.petColors,
                            selectedPetSize = state.petSize,
                            selectedBreed = state.breed,
                            onPetSaveClick = { petType, gender ->
                                onEvent(OnPetSaveClick(petType, gender))
                            },
                            onPetColorSaveClick = {
                                onEvent(OnPetColorsSaveClick(it))
                            },
                            onPetSizeSaveClick = {
                                onEvent(OnPetSizeSaveClick(it))
                            },
                            onBreedClick = onBreedClick,
                        )
                        Spacer(modifier = Modifier.height(32.dp))
                    }
                    item {
                        DateAndLocationSection(
                            selectedDate = state.date,
                            onDateSaveClick = {
                                onEvent(OnDateClick(it))
                            },
                            isAddressLoading = state.isAddressLoading,
                            currentLocation = state.userLocation,
                            selectedAddress = state.advertisementAddress,
                            onLocationPermissionsGranted = {
                                onEvent(EditAdEvent.OnLocationPermissionGranted)
                            },
                            onMapClick = onMapClick
                        )
                    }
                }
            }
            if (state.postingAdInProgress) {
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
    onAddPictures: (pictures: List<Uri>) -> Unit
) {
    val multiplePhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = PickMultipleVisualMedia(5),
        onResult = {
            onAddPictures(it)
        }
    )
    //Multipart:
    // file -> File
    // fileName -> name of the file ONLY jpeg
    FlowRow(
        modifier = modifier,
        //horizontalArrangement = Arrangement.SpaceBetween,
        maxItemsInEachRow = 3
    ) {
        pictures.forEach {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, start = 5.dp, end = 5.dp, bottom = 10.dp)
                    .size(110.dp)
                    .clip(RoundedCornerShape(25))
            ) {
                AsyncImage(
                    model = it,
                    contentDescription = "Disposable image",
                    modifier = Modifier.fillMaxWidth(),
                    contentScale = ContentScale.Crop
                )
            }
        }
        AddImageTile {
            multiplePhotoPickerLauncher.launch(
                PickVisualMediaRequest(ImageOnly)
            )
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
            GradientMaterialButton(
                modifier = Modifier
                    .weight(1f)
                    .height(59.dp),
                onClick = { onAdTypeClick(AdType.LostMyPet) },
                shape = RoundedCornerShape(20.dp),
                isSelected = selectedAdType == AdType.LostMyPet
            ) {
                Text(
                    text = stringResource(id = R.string.pet),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = if (selectedAdType == AdType.LostMyPet) {
                            FontWeight.Bold
                        } else {
                            null
                        },
                        color = if (selectedAdType == AdType.LostMyPet) {
                            Color.White
                        } else {
                            MaterialTheme.colorScheme.onPrimary
                        }
                    )
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            GradientMaterialButton(
                modifier = Modifier
                    .weight(1f)
                    .height(59.dp),
                onClick = { onAdTypeClick(AdType.FoundAPet) },
                shape = RoundedCornerShape(15.dp),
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
    details: String,
    onDetailsTextChange: (String) -> Unit
) {
    val maxDetailsTextLength = 500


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
    onPetSaveClick: (PetType?, Gender?) -> Unit,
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
    currentLocation: LatLng?,
    selectedDate: LocalDate?,
    onDateSaveClick: (LocalDate) -> Unit,
    isAddressLoading: Boolean,
    selectedAddress: Address?,
    onLocationPermissionsGranted: () -> Unit,
    onMapClick: () -> Unit
) {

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
                text = selectedDate?.formatToString() ?: "",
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
            currentLocation = currentLocation,
            isAddressLoading = isAddressLoading,
            selectedAddress = selectedAddress,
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
    isAddressLoading: Boolean,
    currentLocation: LatLng?,
    selectedAddress: Address?,
    onLocationPermissionsGranted: () -> Unit,
    onClick: () -> Unit
) {
    InteractiveMapCard(
        modifier = modifier,
        selectedAddress = selectedAddress,
        currentLocation = currentLocation,
        isAddressLoading = isAddressLoading,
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
                text = selectedAddress?.getPrettyAddress() ?: "",
                style = PoppinsRegular16,
                color = BurntMaroon
            )
            Spacer(modifier = Modifier.width(18.dp))
        }
    )
}
