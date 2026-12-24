package com.bereydev.donogi.ui.add.pages.profile

import android.location.Address
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.R
import com.bereydev.donogi.data.domain.model.Breed
import com.bereydev.donogi.data.domain.model.Gender
import com.bereydev.donogi.data.domain.model.PetColor
import com.bereydev.donogi.data.domain.model.PetSize
import com.bereydev.donogi.data.domain.model.PetType
import com.bereydev.donogi.ui.common.components.InteractiveMapCard
import com.bereydev.donogi.ui.sheets.PetColorBottomSheet
import com.bereydev.donogi.ui.sheets.PetSizeBottomSheet
import com.bereydev.donogi.ui.sheets.PetTypeBottomSheet
import com.bereydev.donogi.ui.theme.Beige
import com.bereydev.donogi.ui.theme.BurntMaroon
import com.bereydev.donogi.ui.theme.Dimensions
import com.bereydev.donogi.ui.theme.Fulvous
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.PoppinsRegular16
import com.bereydev.donogi.ui.theme.PoppinsRegular18
import com.bereydev.donogi.ui.theme.White_85A
import com.bereydev.donogi.ui.theme.WildBamboo
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme
import com.bereydev.donogi.utils.maps.getPrettyAddress
import com.google.android.gms.maps.model.LatLng

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetProfilePage(
    selectedPetType: PetType,
    selectedGender: Gender,
    selectedPetColors: List<PetColor>,
    selectedPetSize: PetSize?,
    selectedBreed: Breed,
    isAddressLoading: Boolean,
    currentLocation: LatLng?,
    selectedAddress: Address?,
    onPetSaveClick: (PetType, Gender) -> Unit,
    onPetColorSaveClick: (List<PetColor>) -> Unit,
    onPetSizeSaveClick: (PetSize?) -> Unit,
    onBreedClick: () -> Unit,
    onLocationPermissionsGranted: () -> Unit,
    onMapClick: () -> Unit,
) {

    val petTypeBottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showPetTypeBottomSheet by remember { mutableStateOf(false) }

    val petColorBottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showPetColorBottomSheet by remember { mutableStateOf(false) }

    val petSizeBottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showPetSizeBottomSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        Text(
            text = stringResource(R.string.pet_profile_page_info),
            style = PoppinsRegular18,
            color = GrayNo4
        )
        Spacer(modifier = Modifier.height(24.dp))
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(if(selectedPetColors.size > 2) 2 else selectedPetColors.size) { index ->
                                    val selectedPetColor = selectedPetColors[index]
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        modifier = if (selectedPetColor == PetColor.White) Modifier.border(
                                            width = 1.dp,
                                            color = Fulvous,
                                            shape = CircleShape
                                        ) else Modifier,
                                        painter = painterResource(id = R.drawable.color_container_small),
                                        contentDescription = null,
                                        tint = selectedPetColor.colorValue
                                    )
                                }
                                if (selectedPetColors.size > 2) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "+${selectedPetColors.size.minus(2)}",
                                        style = PoppinsRegular18.copy(
                                            color = GrayNo4
                                        )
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
        if(selectedPetType == PetType.Dog || selectedPetType == PetType.Cat) {
            GoToRoundedAssignableButton(
                modifier = Modifier.height(80.dp),
                elevation = Dimensions.CommonElevation,
                backgroundColor = Beige,
                painter = painterResource(id = if(selectedBreed != Breed.noBreed) R.drawable.breed_icon_gradient else R.drawable.breed_icon),
                text = stringResource(id = selectedBreed.nameResId),
                onClick = onBreedClick
            )
        }
        Spacer(modifier = Modifier.height(15.dp))
        MapSection(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            currentLocation = currentLocation,
            isAddressLoading = isAddressLoading,
            selectedAddress = selectedAddress,
            onLocationPermissionGranted = onLocationPermissionsGranted,
            onClick = onMapClick
        )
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

@Composable
fun PetTypeGenderBox(
    modifier: Modifier = Modifier,
    selectedPetType: PetType,
    selectedGender: Gender,
    onClick: () -> Unit
) {
    val petIcon = painterResource(
        id = when (selectedPetType) {
            PetType.Dog -> R.drawable.dog_big
            PetType.Cat -> R.drawable.cat_big
            PetType.Parrot -> R.drawable.parrot_big
            else -> R.drawable.other_animal_big
        }
    )
    Box(
        modifier = modifier
            .shadow(elevation = Dimensions.CommonElevation, shape = RoundedCornerShape(25.dp))
            .background(color = WildBamboo, shape = RoundedCornerShape(25.dp))
            .clip(shape = RoundedCornerShape(25.dp))
            .clickable { onClick() }
    ) {
        Icon(
            modifier = Modifier.align(Alignment.Center),
            painter = petIcon,
            contentDescription = "Camera icon",
            tint = BurntMaroon
        )
        Box(
            modifier = Modifier
                .size(45.dp)
                .align(Alignment.BottomEnd)
                .padding(bottom = 10.dp, end = 10.dp)
                .background(color = Beige, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(
                    id = when (selectedGender) {
                        Gender.Male -> R.drawable.mars_small_red
                        Gender.Female -> R.drawable.venus_small_red
                        Gender.Unknown -> R.drawable.venus_mars_small_red
                    }
                ),
                contentDescription = "Camera icon",
                tint = Color.Unspecified
            )
        }
    }
}

@Composable
fun GoToRoundedAssignableButton(
    modifier: Modifier = Modifier,
    elevation: Dp = 0.dp,
    backgroundColor: Color = MaterialTheme.colorScheme.background,
    painter: Painter,
    contentDescription: String? = null,
    text: String,
    selectedItemsLabel: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .shadow(elevation = elevation, shape = RoundedCornerShape(20.dp))
            .background(
                color = backgroundColor, shape = RoundedCornerShape(20.dp)
            )
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f, fill = false),
                verticalAlignment = Alignment.CenterVertically
            ) {
                selectedItemsLabel?.let {
                    it()
                } ?: run {
                    Icon(
                        painter = painter,
                        contentDescription = contentDescription,
                        tint = Color.Unspecified
                    )
                    Spacer(modifier = Modifier.width(9.dp))
                    Text(
                        text = text,
                        style = PoppinsRegular18,
                        color = GrayNo4,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(9.dp))
            }
            Icon(
                painter = painterResource(id = R.drawable.arrow_front),
                contentDescription = null,
                tint = Color.Unspecified
            )
        }
    }
}

@Composable
private fun MapSection(
    modifier: Modifier = Modifier,
    isAddressLoading: Boolean,
    currentLocation: LatLng?,
    selectedAddress: Address?,
    onLocationPermissionGranted: () -> Unit,
    onClick: () -> Unit
) {
    InteractiveMapCard(
        modifier = modifier,
        selectedAddress = selectedAddress,
        currentLocation = currentLocation,
        isAddressLoading = isAddressLoading,
        onClick = onClick,
        headerContentBackgroundColor = White_85A,
        onLocationPermissionsGranted = {
            onLocationPermissionGranted()
        },
        headerContent = {
            Spacer(modifier = Modifier.width(18.dp))
            Icon(
                painter = painterResource(id = R.drawable.location_icon_medium),
                contentDescription = null,
                tint = Color.Unspecified,
            )
            Spacer(modifier = Modifier.width(15.dp))
            Text(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .weight(1f, fill = false),
                text = selectedAddress?.getPrettyAddress()
                    ?: stringResource(id = R.string.where_have_you_seen_your_pet_last),
                style = PoppinsRegular16,
                color = BurntMaroon
            )
            Spacer(modifier = Modifier.width(15.dp))
            Icon(
                painter = painterResource(id = R.drawable.arrow_front),
                contentDescription = null,
                tint = Color.Unspecified
            )
            Spacer(modifier = Modifier.width(18.dp))
        }
    )
}

@Preview(
    showBackground = true
)
@Composable
fun PetProfilePagePreview() {
    PhonePreviewAppTheme {
        PetProfilePage(
            selectedPetType = PetType.Dog,
            selectedGender = Gender.Female,
            selectedPetColors = listOf(PetColor.Black),
            selectedPetSize = PetSize.Medium,
            selectedBreed = Breed.noBreed,
            isAddressLoading = false,
            currentLocation = null,
            selectedAddress = null,
            onPetSaveClick = { _, _ -> },
            onPetColorSaveClick = { },
            onPetSizeSaveClick = { },
            onBreedClick = { },
            onLocationPermissionsGranted = { },
            onMapClick = { }
        )
    }
}
