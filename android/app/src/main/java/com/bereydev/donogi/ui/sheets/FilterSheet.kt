package com.bereydev.donogi.ui.sheets

import android.location.Address
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.R
import com.bereydev.donogi.data.domain.model.Breed
import com.bereydev.donogi.data.domain.model.PetColor
import com.bereydev.donogi.data.domain.model.PetType
import com.bereydev.donogi.ui.common.components.GradientMaterialButtonV2
import com.bereydev.donogi.ui.common.components.RoundedCornerShapeButton
import com.bereydev.donogi.ui.common.components.SelectedButton
import com.bereydev.donogi.ui.common.components.SwitchGradientButtons
import com.bereydev.donogi.ui.extensions.clickableWithoutIndication
import com.bereydev.donogi.ui.theme.CrushedAlmond
import com.bereydev.donogi.ui.theme.Dimensions
import com.bereydev.donogi.ui.theme.FrailFuchsia
import com.bereydev.donogi.ui.theme.Gray
import com.bereydev.donogi.ui.theme.GrayNo3
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.GreenishBeige
import com.bereydev.donogi.ui.theme.LightStone
import com.bereydev.donogi.ui.theme.PoppinsRegular16
import com.bereydev.donogi.ui.theme.PoppinsRegular18
import com.bereydev.donogi.ui.theme.PrimaryGradientBrush
import com.bereydev.donogi.ui.theme.Shimmer
import com.bereydev.donogi.ui.theme.Sunrise
import com.bereydev.donogi.ui.theme.UnknownPetColor
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme
import com.bereydev.donogi.utils.maps.getPrettyAddress
import kotlinx.coroutines.launch

const val FEMALE = "female"
const val MALE = "male"
const val ANY_GENDER = "unknown"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterBottomSheet(
    sheetState: SheetState,
    onDismissRequest: () -> Unit,
    selectedButton: SelectedButton,
    selectedGender: String?,
    selectedSize: String?,
    selectedColors: List<PetColor>,
    selectedType: PetType?,
    selectedBreed: Breed,
    selectedAddress: Address?,
    onLostMyPetButtonClick: () -> Unit,
    onFoundAPetButtonClick: () -> Unit,
    onGenderClick: (String) -> Unit,
    onSizeClick: (String) -> Unit,
    onColorClick: (PetColor) -> Unit,
    onTypeClick: (PetType) -> Unit,
    onSelectPetsBreedClick: () -> Unit,
    onSelectLocationClick: () -> Unit,
    onClearAllFiltersClick: () -> Unit,
    onSaveFiltersClick: () -> Unit
) {
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .padding(
                    bottom = 24.dp, start = 24.dp, end = 24.dp
                )
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(id = R.string.filters),
                style = MaterialTheme.typography.headlineLarge.copy(
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                ),
            )
            Spacer(modifier = Modifier.height(24.dp))
            SwitchGradientButtons(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                elevation = Dimensions.CommonElevation,
                selectedButton = selectedButton,
                firstButtonTitle = stringResource(id = R.string.i_lost_my_pet),
                secondButtonTitle = stringResource(id = R.string.i_found_a_pet),
                onFirstButtonClick = onLostMyPetButtonClick,
                onSecondButtonClick = onFoundAPetButtonClick
            )
            Spacer(modifier = Modifier.height(15.dp))
            GenderFilterItemSelectable(
                elevation = Dimensions.CommonElevation,
                selectedGender = selectedGender,
                onGenderClick = onGenderClick
            )
            Spacer(modifier = Modifier.height(15.dp))
            SizeFilterItemSelectable(
                elevation = Dimensions.CommonElevation,
                selectedSize = selectedSize,
                onSizeClick = onSizeClick
            )
            Spacer(modifier = Modifier.height(15.dp))
            ColorFilterItemSelectable(
                elevation = Dimensions.CommonElevation,
                selectedColors = selectedColors,
                onColorClick = onColorClick
            )
            Spacer(modifier = Modifier.height(15.dp))
            TypeFilterItemSelectable(
                elevation = Dimensions.CommonElevation,
                selectedType = selectedType,
                onTypeClick = { onTypeClick(it) }
            )
            Spacer(modifier = Modifier.height(15.dp))
            if(selectedType == PetType.Dog || selectedType == PetType.Cat) {
                BreedFilterItemPicker(
                    elevation = Dimensions.CommonElevation,
                    selectedBreed = selectedBreed,
                    onSelectPetsBreedClick = onSelectPetsBreedClick
                )
                Spacer(modifier = Modifier.height(15.dp))
            }
            FilterItem(
                elevation = Dimensions.CommonElevation,
                painter = painterResource(id = R.drawable.location_icon),
                text = selectedAddress?.getPrettyAddress() ?: stringResource(id = R.string.select_location),
                onClick = onSelectLocationClick
            )
            Spacer(modifier = Modifier.height(24.dp))
            ClearAllFiltersButton(
                onClick = {
                    onClearAllFiltersClick()
                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                        if (!sheetState.isVisible) {
                            onDismissRequest()
                        }
                    }
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
            SaveFiltersButton(
                onClick = {
                    onSaveFiltersClick()
                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                        if (!sheetState.isVisible) {
                            onDismissRequest()
                        }
                    }
                }
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun GenderFilterItemSelectable(
    elevation: Dp = 0.dp,
    selectedGender: String?,
    onGenderClick: (String) -> Unit,
) {
    FilterItemSingleLabelSelectable(
        elevation = elevation,
        painter = painterResource(id = when(selectedGender) {
            FEMALE -> R.drawable.venus_regular
            MALE -> R.drawable.mars_regular
            else -> R.drawable.venus_mars_regular
        }),
        text = when (selectedGender) {
            FEMALE -> stringResource(id = R.string.female)
            MALE -> stringResource(id = R.string.male)
            ANY_GENDER -> stringResource(id = R.string.any_gender)
            else -> stringResource(id = R.string.select_pets_gender)
        },
        exposedText = stringResource(id = R.string.select_pets_gender),
        selectionItem = { onClick ->
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = 1.dp,
                color = CrushedAlmond
            )
            RadioSelectionItem(
                selected = selectedGender == FEMALE,
                painter = painterResource(id = R.drawable.venus_regular),
                text = stringResource(id = R.string.female),
                onClick = {
                    onGenderClick(FEMALE)
                    onClick()
                }
            )
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = 1.dp,
                color = CrushedAlmond
            )
            RadioSelectionItem(
                selected = selectedGender == MALE,
                painter = painterResource(id = R.drawable.mars_regular),
                text = stringResource(id = R.string.male),
                onClick = {
                    onGenderClick(MALE)
                    onClick()
                }
            )
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = 1.dp,
                color = CrushedAlmond
            )
            RadioSelectionItem(
                selected = selectedGender == ANY_GENDER,
                painter = painterResource(id = R.drawable.venus_mars_regular),
                text = stringResource(id = R.string.any_gender),
                onClick = {
                    onGenderClick(ANY_GENDER)
                    onClick()
                }
            )
        }
    )
}

@Composable
fun SizeFilterItemSelectable(
    elevation: Dp = 0.dp,
    selectedSize: String?,
    onSizeClick: (String) -> Unit
) {
    FilterItemSingleLabelSelectable(
        elevation = elevation,
        painter = when (selectedSize) {
            "small", "medium", "big" -> painterResource(id = R.drawable.size_icon_small)
            else -> painterResource(id = R.drawable.size_icon)
        },
        iconTint = when (selectedSize) {
            "small", "medium", "big" -> Color.Unspecified
            else -> GrayNo3
        },
        text = when (selectedSize) {
            "small" -> stringResource(id = R.string.small_size)
            "medium" -> stringResource(id = R.string.medium_size)
            "big" -> stringResource(id = R.string.big_size)
            else -> stringResource(id = R.string.select_pets_size)
        },
        exposedText = stringResource(id = R.string.select_pets_size),
        selectionItem = { onClick ->
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = 1.dp,
                color = CrushedAlmond
            )
            RadioSelectionItem(
                selected = selectedSize == "small",
                painter = painterResource(id = R.drawable.size_icon_small),
                text = stringResource(id = R.string.small_size),
                onClick = {
                    onSizeClick("small")
                    onClick()
                }
            )
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = 1.dp,
                color = CrushedAlmond
            )
            RadioSelectionItem(
                selected = selectedSize == "medium",
                painter = painterResource(id = R.drawable.size_icon_small),
                text = stringResource(id = R.string.medium_size),
                onClick = {
                    onSizeClick("medium")
                    onClick()
                }
            )
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = 1.dp,
                color = CrushedAlmond
            )
            RadioSelectionItem(
                selected = selectedSize == "big",
                painter = painterResource(id = R.drawable.size_icon_small),
                text = stringResource(id = R.string.big_size),
                onClick = {
                    onSizeClick("big")
                    onClick()
                }
            )
        }
    )
}

@Composable
fun ColorFilterItemSelectable(
    elevation: Dp = 0.dp,
    selectedColors: List<PetColor>,
    onColorClick: (PetColor) -> Unit
) {
    FilterItemMultipleLabelsSelectable(
        elevation = elevation,
        painter = painterResource(id = R.drawable.color_icon),
        selectedItemsLabel = if(selectedColors.isNotEmpty()) {
            {
                Row {
                    selectedColors.map {
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            modifier = if(it.colorValue == Color.White) Modifier.border(
                                width = 1.dp,
                                color = Gray,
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
        text = stringResource(id = R.string.select_pets_colors),
        selectionItems = listOf {
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = 1.dp,
                color = CrushedAlmond
            )
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 15.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    BoxColorSelectionItem(
                        modifier = Modifier.weight(1f),
                        selected = selectedColors.contains(PetColor.White),
                        petColor = PetColor.White,
                        onClick = { onColorClick(PetColor.White) }
                    )
                    BoxColorSelectionItem(
                        modifier = Modifier.weight(1f),
                        selected = selectedColors.contains(PetColor.Gray),
                        petColor = PetColor.Gray,
                        onClick = { onColorClick(PetColor.Gray) }
                    )
                    BoxColorSelectionItem(
                        modifier = Modifier.weight(1f),
                        selected = selectedColors.contains(PetColor.Black),
                        petColor = PetColor.Black,
                        onClick = { onColorClick(PetColor.Black) }
                    )
                    BoxColorSelectionItem(
                        modifier = Modifier.weight(1f),
                        selected = selectedColors.contains(PetColor.Brown),
                        petColor = PetColor.Brown,
                        onClick = { onColorClick(PetColor.Brown) }
                    )
                    BoxColorSelectionItem(
                        modifier = Modifier.weight(1f),
                        selected = selectedColors.contains(PetColor.Pink),
                        petColor = PetColor.Pink,
                        onClick = { onColorClick(PetColor.Pink) }
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 15.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    BoxColorSelectionItem(
                        modifier = Modifier.weight(1f),
                        selected = selectedColors.contains(PetColor.Blue),
                        petColor = PetColor.Blue,
                        onClick = { onColorClick(PetColor.Blue) }
                    )
                    BoxColorSelectionItem(
                        modifier = Modifier.weight(1f),
                        selected = selectedColors.contains(PetColor.Green),
                        petColor = PetColor.Green,
                        onClick = { onColorClick(PetColor.Green) }
                    )
                    BoxColorSelectionItem(
                        modifier = Modifier.weight(1f),
                        selected = selectedColors.contains(PetColor.Yellow),
                        petColor = PetColor.Yellow,
                        onClick = { onColorClick(PetColor.Yellow) }
                    )
                    BoxColorSelectionItem(
                        modifier = Modifier.weight(1f),
                        selected = selectedColors.contains(PetColor.Orange),
                        petColor = PetColor.Orange,
                        onClick = { onColorClick(PetColor.Orange) }
                    )
                    BoxColorSelectionItem(
                        modifier = Modifier.weight(1f),
                        selected = selectedColors.contains(PetColor.Red),
                        petColor = PetColor.Red,
                        onClick = { onColorClick(PetColor.Red) }
                    )
                }
            }
        }
    )
}

@Composable
fun TypeFilterItemSelectable(
    elevation: Dp = 0.dp,
    selectedType: PetType?,
    onTypeClick: (PetType) -> Unit
) {
    FilterItemSingleLabelSelectable(
        elevation = elevation,
        painter = painterResource(id =  when (selectedType) {
            PetType.Dog -> R.drawable.dog_small
            PetType.Cat -> R.drawable.cat_small
            PetType.Parrot -> R.drawable.parrot_small
            else -> R.drawable.other_animal_small
        }),
        iconTint = when (selectedType) {
            PetType.Dog, PetType.Cat, PetType.Parrot, PetType.Other -> Color.Unspecified
            else -> GrayNo3
        },
        text = stringResource(id = selectedType?.stringResId ?: R.string.select_pets_type),
        exposedText = stringResource(id = R.string.select_pets_type),
        selectionItem = { onClick ->
            Column {
                HorizontalDivider(
                    modifier = Modifier.fillMaxWidth(),
                    thickness = 1.dp,
                    color = CrushedAlmond
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 15.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    BoxSingleSelectionItem(
                        modifier = Modifier
                            .width(160.dp)
                            .height(128.dp),
                        painter = painterResource(id = R.drawable.dog_regular),
                        text = stringResource(id = R.string.dog),
                        selectionColor = Shimmer,
                        isSelected = selectedType == PetType.Dog,
                        onClick = {
                            onTypeClick(PetType.Dog)
                            onClick()
                        }
                    )
                    BoxSingleSelectionItem(
                        modifier = Modifier
                            .width(160.dp)
                            .height(128.dp),
                        painter = painterResource(id = R.drawable.cat_regular),
                        text = stringResource(id = R.string.cat),
                        selectionColor = Sunrise,
                        isSelected = selectedType == PetType.Cat,
                        onClick = {
                            onTypeClick(PetType.Cat)
                            onClick()
                        }
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 17.dp, bottom = 15.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    BoxSingleSelectionItem(
                        modifier = Modifier
                            .width(160.dp)
                            .height(128.dp),
                        painter = painterResource(id = R.drawable.parrot_regular),
                        text = stringResource(id = R.string.parrot),
                        selectionColor = GreenishBeige,
                        isSelected = selectedType == PetType.Parrot,
                        onClick = {
                            onTypeClick(PetType.Parrot)
                            onClick()
                        }
                    )
                    BoxSingleSelectionItem(
                        modifier = Modifier
                            .width(160.dp)
                            .height(128.dp),
                        painter = painterResource(id = R.drawable.other_animal),
                        text = stringResource(id = R.string.other),
                        selectionColor = FrailFuchsia,
                        isSelected = selectedType == PetType.Other,
                        onClick = {
                            onTypeClick(PetType.Other)
                            onClick()
                        }
                    )
                }
            }
        }
    )
}

@Composable
fun BreedFilterItemPicker(
    elevation: Dp = 0.dp,
    selectedBreed: Breed,
    onSelectPetsBreedClick: () -> Unit
) {
    FilterItem(
        elevation = elevation,
        painter = painterResource(id = R.drawable.breed_icon),
        text = if (selectedBreed == Breed.noBreed) {
            stringResource(id = R.string.select_pets_breed)
        } else {
            stringResource(id = selectedBreed.nameResId)
        },
        onClick = onSelectPetsBreedClick
    )
}

@Composable
fun FilterItemSingleLabelSelectable(
    modifier: Modifier = Modifier,
    elevation: Dp = 0.dp,
    painter: Painter, // fixme rename this to startIcon
    contentDescription: String? = null,
    iconTint: Color = Color.Unspecified,
    text: String,
    exposedText: String,
    isItemExposedDefault: Boolean = false,
    selectionItem: @Composable (onClick: () -> Unit) -> Unit
) {
    var isItemExposed by remember { mutableStateOf(isItemExposedDefault) }

    Column(
        modifier = Modifier
            .shadow(elevation = elevation, shape = RoundedCornerShape(20.dp))
            .background(
                color = MaterialTheme.colorScheme.background, shape = RoundedCornerShape(20.dp)
            )
            .animateContentSize()
            .then(modifier)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .clickableWithoutIndication {
                    isItemExposed = !isItemExposed
                },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if(!isItemExposed) {
                Icon(
                    painter = painter,
                    contentDescription = contentDescription,
                    tint = iconTint
                )
                Text(
                    text = text,
                    style = PoppinsRegular18.copy(
                        color = GrayNo4
                    )
                )
            } else {
                Text(
                    text = exposedText,
                    style = PoppinsRegular18.copy(
                        color = GrayNo4
                    )
                )
            }
            Icon(
                painter = painterResource(id = if (isItemExposed) R.drawable.arrow_up else R.drawable.arrow_down),
                contentDescription = stringResource(id = R.string.cont_desc_hide_expose_filter_item),
                tint = Color.Unspecified
            )
        }
        if (isItemExposed) {
            selectionItem {
                isItemExposed = false
            }
        }
    }
}
@Composable
fun FilterItemMultipleLabelsSelectable(
    modifier: Modifier = Modifier,
    elevation: Dp = 0.dp,
    painter: Painter,
    contentDescription: String? = null,
    iconTint: Color = Color.Unspecified,
    selectedItemsLabel: (@Composable () -> Unit)? = null,
    text: String,
    isItemExposedDefault: Boolean = false,
    selectionItems: List<@Composable () -> Unit>
) {
    var isItemExposed by remember { mutableStateOf(isItemExposedDefault) }

    Column(
        modifier = Modifier
            .shadow(elevation = elevation, shape = RoundedCornerShape(20.dp))
            .background(
                color = MaterialTheme.colorScheme.background, shape = RoundedCornerShape(20.dp)
            )
            .animateContentSize()
            .then(modifier)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .clickableWithoutIndication {
                    isItemExposed = !isItemExposed
                },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if(!isItemExposed) {
                selectedItemsLabel?.let {
                    it()
                }?: run {
                    Icon(
                        painter = painter,
                        contentDescription = contentDescription,
                        tint = iconTint
                    )
                }
            }
            if(isItemExposed || selectedItemsLabel == null) {
                Text(
                    text = text,
                    style = PoppinsRegular18.copy(
                        color = GrayNo4
                    )
                )
            }
            Icon(
                painter = painterResource(id = if (isItemExposed) R.drawable.arrow_up else R.drawable.arrow_down),
                contentDescription = stringResource(id = R.string.cont_desc_hide_expose_filter_item),
                tint = Color.Unspecified
            )
        }
        if (isItemExposed) {
            selectionItems.map { selectionItem ->
                selectionItem()
            }
        }
    }
}

@Composable
fun FilterItem(
    modifier: Modifier = Modifier,
    elevation: Dp = 0.dp,
    painter: Painter,
    contentDescription: String? = null,
    iconTint: Color = Color.Unspecified,
    text: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .shadow(elevation = elevation, shape = RoundedCornerShape(20.dp))
            .background(
                color = MaterialTheme.colorScheme.background, shape = RoundedCornerShape(20.dp)
            )
            .clickable { onClick() }
            .then(modifier)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painter,
                contentDescription = contentDescription,
                tint = iconTint
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                modifier = Modifier.weight(1f, fill = false),
                text = text,
                style = PoppinsRegular18.copy(
                    color = GrayNo4
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(10.dp))
            Icon(
                painter = painterResource(id = R.drawable.arrow_front),
                contentDescription = null,
                tint = Color.Unspecified
            )
        }
    }
}

@Composable
fun ClearAllFiltersButton(
    onClick: () -> Unit
) {
    RoundedCornerShapeButton(
        modifier = Modifier.fillMaxWidth(),
        elevation = Dimensions.CommonElevation,
        onClick = onClick,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White
        ),
        border = BorderStroke(width = 2.dp, brush = PrimaryGradientBrush)
    ) {
        Text(
            text = stringResource(id = R.string.clear_all_filters),
            style = PoppinsRegular18.copy(
                brush = PrimaryGradientBrush,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

@Composable
fun SaveFiltersButton(
    onClick: () -> Unit
) {
    GradientMaterialButtonV2(
        modifier = Modifier.fillMaxWidth(),
        elevation = Dimensions.CommonElevation,
        onClick = onClick
    ) {
        Text(
            text = stringResource(id = R.string.look_for_my_pet),
            style = PoppinsRegular18.copy(
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

@Composable
fun RadioSelectionItem(
    modifier: Modifier = Modifier,
    selected: Boolean,
    painter: Painter,
    iconTint: Color = Color.Unspecified,
    contentDescription: String? = null,
    text: String,
    onClick: () -> Unit,
) {
    val interactionSource = remember {
        MutableInteractionSource()
    }

    Row(
        modifier = modifier
            .padding(top = 5.dp, bottom = 5.dp)
            .fillMaxWidth()
            .clickableWithoutIndication(
                interactionSource = interactionSource
            ) {
                onClick()
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = MaterialTheme.colorScheme.onPrimary,
                unselectedColor = MaterialTheme.colorScheme.onPrimary
            ),
            interactionSource = interactionSource
        )
        Spacer(modifier = Modifier.width(21.dp))
        Icon(painter = painter, contentDescription = contentDescription, tint = iconTint)
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            style = PoppinsRegular18.copy(
                color = GrayNo4
            )
        )
    }
}

@Composable
fun BoxColorSelectionItem(
    modifier: Modifier = Modifier,
    selected: Boolean,
    petColor: PetColor,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clickableWithoutIndication {
                onClick()
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(55.dp)
                .then(
                    if (petColor == PetColor.White) {
                        Modifier.border(
                            width = 1.dp, color = Gray, shape = RoundedCornerShape(10.dp)
                        )
                    } else Modifier
                )
                .background(
                    color = petColor.colorValue, shape = RoundedCornerShape(10.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(
                    painter = painterResource(id = R.drawable.paw),
                    contentDescription = null,
                    tint = if(petColor.isOverlayWhite()) Color.White else GrayNo4
                )
            }
        }
    }
}

private fun PetColor.isOverlayWhite() : Boolean {
    val whiteForegroundColors =
        listOf(PetColor.Blue, PetColor.Orange, PetColor.Red, PetColor.Black, PetColor.Brown, PetColor.Pink)
    return whiteForegroundColors.contains(this)
}

@Composable
fun BoxSingleSelectionItem(
    modifier: Modifier = Modifier,
    painter: Painter,
    unselectedPainterTint: Color = LightStone,
    text: String,
    selectionColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .shadow(elevation = Dimensions.CommonElevation, shape = RoundedCornerShape(25.dp))
            .background(
                color = if (isSelected) selectionColor else Color.White, shape = RoundedCornerShape(25.dp)
            )
            .clip(shape = RoundedCornerShape(25.dp))
            .clickable {
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Spacer(modifier = Modifier)
            Icon(
                painter = painter,
                contentDescription = null,
                tint = if (isSelected) Color.White else unselectedPainterTint
            )
            Text(
                text = text,
                textAlign = TextAlign.Center,
                style = PoppinsRegular16.copy(
                    color = if (isSelected) Color.White else GrayNo4
                )
            )
            Spacer(modifier = Modifier)
        }
    }
}

@Preview
@Composable
fun FilterItemSelectablePreview() {
    val selectedGender: String by remember { mutableStateOf(ANY_GENDER) }
    PhonePreviewAppTheme {
        FilterItemSingleLabelSelectable(
            elevation = Dimensions.CommonElevation,
            painter = painterResource(id = when(selectedGender) {
                FEMALE -> R.drawable.venus_regular
                MALE -> R.drawable.mars_regular
                else -> R.drawable.venus_mars_regular
            }),
            text = when (selectedGender) {
                FEMALE -> stringResource(id = R.string.female)
                MALE -> stringResource(id = R.string.male)
                ANY_GENDER -> stringResource(id = R.string.any_gender)
                else -> stringResource(id = R.string.select_pets_gender)
            },
            exposedText = stringResource(id = R.string.select_pets_gender),
            selectionItem = {}
        )
    }
}

@Preview
@Composable
fun FilterItemSelectableMalePreview() {
    val selectedGender: String by remember { mutableStateOf(MALE) }
    PhonePreviewAppTheme {
        FilterItemSingleLabelSelectable(
            elevation = Dimensions.CommonElevation,
            painter = painterResource(id = when(selectedGender) {
                FEMALE -> R.drawable.venus_regular
                MALE -> R.drawable.mars_regular
                else -> R.drawable.venus_mars_regular
            }),
            text = when (selectedGender) {
                FEMALE -> stringResource(id = R.string.female)
                MALE -> stringResource(id = R.string.male)
                ANY_GENDER -> stringResource(id = R.string.any_gender)
                else -> stringResource(id = R.string.select_pets_gender)
            },
            exposedText = stringResource(id = R.string.select_pets_gender),
            selectionItem = {}
        )
    }
}

@Preview
@Composable
fun FilterItemExposedSelectablePreview() {
    val selectedGender: String by remember { mutableStateOf(ANY_GENDER) }
    PhonePreviewAppTheme {
        FilterItemSingleLabelSelectable(
            elevation = Dimensions.CommonElevation,
            painter = painterResource(id = when(selectedGender) {
                FEMALE -> R.drawable.venus_regular
                MALE -> R.drawable.mars_regular
                else -> R.drawable.venus_mars_regular
            }),
            text = when (selectedGender) {
                FEMALE -> stringResource(id = R.string.female)
                MALE -> stringResource(id = R.string.male)
                ANY_GENDER -> stringResource(id = R.string.any_gender)
                else -> stringResource(id = R.string.select_pets_gender)
            },
            exposedText = stringResource(id = R.string.select_pets_gender),
            isItemExposedDefault = true,
            selectionItem = {
                HorizontalDivider(
                    modifier = Modifier.fillMaxWidth(),
                    thickness = 1.dp,
                    color = CrushedAlmond
                )
                RadioSelectionItem(
                    selected = selectedGender == FEMALE,
                    painter = painterResource(id = R.drawable.venus_regular),
                    text = stringResource(id = R.string.female),
                    onClick = {}
                )
                HorizontalDivider(
                    modifier = Modifier.fillMaxWidth(),
                    thickness = 1.dp,
                    color = CrushedAlmond
                )
                RadioSelectionItem(
                    selected = selectedGender == MALE,
                    painter = painterResource(id = R.drawable.mars_regular),
                    text = stringResource(id = R.string.male),
                    onClick = {}
                )
                HorizontalDivider(
                    modifier = Modifier.fillMaxWidth(),
                    thickness = 1.dp,
                    color = CrushedAlmond
                )
                RadioSelectionItem(
                    selected = selectedGender == ANY_GENDER,
                    painter = painterResource(id = R.drawable.venus_mars_regular),
                    text = stringResource(id = R.string.any_gender),
                    onClick = {}
                )
            }
        )
    }
}

@Preview
@Composable
fun ColorFilterItemSelectablePreview() {
    PhonePreviewAppTheme {
        ColorFilterItemSelectable(
            selectedColors = listOf(PetColor.Blue, PetColor.Yellow, PetColor.Brown),
            onColorClick = {}
        )
    }
}

@Preview
@Composable
fun BoxSingleSelectionItemPolishPreview() {
    PhonePreviewAppTheme {
        BoxSingleSelectionItem(
            modifier = Modifier.size(100.dp),
            painter = painterResource(id = R.drawable.venus_mars_big),
            unselectedPainterTint = Color.Unspecified,
            text = "Dowolna płeć",
            selectionColor = UnknownPetColor,
            isSelected = true,
            onClick = {}
        )
    }
}

@Preview
@Composable
fun BoxSingleSelectionItemPreview() {
    PhonePreviewAppTheme {
        BoxSingleSelectionItem(
            modifier = Modifier.size(100.dp),
            painter = painterResource(id = R.drawable.venus_mars_big),
            unselectedPainterTint = Color.Unspecified,
            text = stringResource(id = R.string.any_gender),
            selectionColor = UnknownPetColor,
            isSelected = true,
            onClick = {}
        )
    }
}
