package com.bereydev.donogi.ui.sheets

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.R
import com.bereydev.donogi.data.domain.model.Gender
import com.bereydev.donogi.data.domain.model.PetColor
import com.bereydev.donogi.data.domain.model.PetSize
import com.bereydev.donogi.data.domain.model.PetType
import com.bereydev.donogi.ui.common.components.Calendar
import com.bereydev.donogi.ui.common.components.GradientMaterialButtonV2
import com.bereydev.donogi.ui.theme.CrushedAlmond
import com.bereydev.donogi.ui.theme.Dimensions
import com.bereydev.donogi.ui.theme.FemalePetColor
import com.bereydev.donogi.ui.theme.FrailFuchsia
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.GreenishBeige
import com.bereydev.donogi.ui.theme.MalePetColor
import com.bereydev.donogi.ui.theme.PoppinsRegular16
import com.bereydev.donogi.ui.theme.PoppinsRegular18
import com.bereydev.donogi.ui.theme.PoppinsRegular20
import com.bereydev.donogi.ui.theme.Shimmer
import com.bereydev.donogi.ui.theme.Sunrise
import com.bereydev.donogi.ui.theme.UnknownPetColor
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme
import com.bereydev.donogi.utils.formatToString
import kotlinx.coroutines.launch
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetTypeBottomSheet(
    onDismissRequest: () -> Unit,
    sheetState: SheetState,
    selectedTypeDefault: PetType,
    selectedGenderDefault: Gender,
    onPetSaveClick: (PetType, Gender) -> Unit
) {
    val scope = rememberCoroutineScope()

    var selectedType by remember {
        mutableStateOf(selectedTypeDefault)
    }

    var selectedGender by remember {
        mutableStateOf(selectedGenderDefault)
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .padding(
                    bottom = 24.dp,
                    start = 24.dp,
                    end = 24.dp
                )
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(id = R.string.choose_type_of_pet),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(24.dp))
            Column {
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
                        onClick = { selectedType = PetType.Dog }
                    )
                    BoxSingleSelectionItem(
                        modifier = Modifier
                            .width(160.dp)
                            .height(128.dp),
                        painter = painterResource(id = R.drawable.cat_regular),
                        text = stringResource(id = R.string.cat),
                        selectionColor = Sunrise,
                        isSelected = selectedType == PetType.Cat,
                        onClick = { selectedType = PetType.Cat }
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
                        onClick = { selectedType = PetType.Parrot }
                    )
                    BoxSingleSelectionItem(
                        modifier = Modifier
                            .width(160.dp)
                            .height(128.dp),
                        painter = painterResource(id = R.drawable.other_animal),
                        text = stringResource(id = R.string.other),
                        selectionColor = FrailFuchsia,
                        isSelected = selectedType == PetType.Other,
                        onClick = { selectedType = PetType.Other }
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = stringResource(id = R.string.choose_gender_of_pet),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BoxSingleSelectionItem(
                    modifier = Modifier.size(110.dp),
                    painter = painterResource(id = R.drawable.venus_mars_big),
                    unselectedPainterTint = Color.Unspecified,
                    text = stringResource(id = R.string.any_gender),
                    selectionColor = UnknownPetColor,
                    isSelected = selectedGender == Gender.Unknown,
                    onClick = { selectedGender = Gender.Unknown }
                )
                BoxSingleSelectionItem(
                    modifier = Modifier
                        .size(110.dp),
                    painter = painterResource(id = R.drawable.venus_big),
                    unselectedPainterTint = Color.Unspecified,
                    text = stringResource(id = R.string.female),
                    selectionColor = FemalePetColor,
                    isSelected = selectedGender == Gender.Female,
                    onClick = { selectedGender = Gender.Female }
                )
                BoxSingleSelectionItem(
                    modifier = Modifier
                        .size(110.dp),
                    painter = painterResource(id = R.drawable.mars_big),
                    unselectedPainterTint = Color.Unspecified,
                    text = stringResource(id = R.string.male),
                    selectionColor = MalePetColor,
                    isSelected = selectedGender == Gender.Male,
                    onClick = { selectedGender = Gender.Male }
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            GradientMaterialButtonV2(
                modifier = Modifier.fillMaxWidth(),
                elevation = Dimensions.CommonElevation,
                onClick = {
                    onPetSaveClick(selectedType, selectedGender)
                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                        if (!sheetState.isVisible) {
                            onDismissRequest()
                        }
                    }
                }) {
                Text(
                    modifier = Modifier.padding(15.dp),
                    text = stringResource(id = R.string.save),
                    style = PoppinsRegular18,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetColorBottomSheet(
    onDismissRequest: () -> Unit,
    sheetState: SheetState,
    selectedColorsDefault: List<PetColor>,
    onColorSaveClick: (List<PetColor>) -> Unit
) {
    val scope = rememberCoroutineScope()

    var selectedColors by remember {
        mutableStateOf(selectedColorsDefault)
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .padding(
                    bottom = 24.dp,
                    start = 24.dp,
                    end = 24.dp
                )
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(id = R.string.choose_pets_color),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(id = R.string.choose_pets_color_info),
                style = MaterialTheme.typography.displayLarge,
                color = GrayNo4
            )
            Spacer(modifier = Modifier.height(12.dp))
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
                        onClick = {
                            selectedColors = if(selectedColors.contains(PetColor.White)) {
                                selectedColors.toMutableList().apply {
                                    remove(PetColor.White)
                                }
                            } else {
                                selectedColors.toMutableList().apply {
                                    add(PetColor.White)
                                }
                            }
                        }
                    )
                    BoxColorSelectionItem(
                        modifier = Modifier.weight(1f),
                        selected = selectedColors.contains(PetColor.Gray),
                        petColor = PetColor.Gray,
                        onClick = {
                            selectedColors = if(selectedColors.contains(PetColor.Gray)) {
                                selectedColors.toMutableList().apply {
                                    remove(PetColor.Gray)
                                }
                            } else {
                                selectedColors.toMutableList().apply {
                                    add(PetColor.Gray)
                                }
                            }
                        }
                    )
                    BoxColorSelectionItem(
                        modifier = Modifier.weight(1f),
                        selected = selectedColors.contains(PetColor.Black),
                        petColor = PetColor.Black,
                        onClick = {
                            selectedColors = if(selectedColors.contains(PetColor.Black)) {
                                selectedColors.toMutableList().apply {
                                    remove(PetColor.Black)
                                }
                            } else {
                                selectedColors.toMutableList().apply {
                                    add(PetColor.Black)
                                }
                            }
                        }
                    )
                    BoxColorSelectionItem(
                        modifier = Modifier.weight(1f),
                        selected = selectedColors.contains(PetColor.Brown),
                        petColor = PetColor.Brown,
                        onClick = {
                            selectedColors = if(selectedColors.contains(PetColor.Brown)) {
                                selectedColors.toMutableList().apply {
                                    remove(PetColor.Brown)
                                }
                            } else {
                                selectedColors.toMutableList().apply {
                                    add(PetColor.Brown)
                                }
                            }
                        }
                    )
                    BoxColorSelectionItem(
                        modifier = Modifier.weight(1f),
                        selected = selectedColors.contains(PetColor.Pink),
                        petColor = PetColor.Pink,
                        onClick = {
                            selectedColors = if(selectedColors.contains(PetColor.Pink)) {
                                selectedColors.toMutableList().apply {
                                    remove(PetColor.Pink)
                                }
                            } else {
                                selectedColors.toMutableList().apply {
                                    add(PetColor.Pink)
                                }
                            }
                        }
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
                        onClick = {
                            selectedColors = if(selectedColors.contains(PetColor.Blue)) {
                                selectedColors.toMutableList().apply {
                                    remove(PetColor.Blue)
                                }
                            } else {
                                selectedColors.toMutableList().apply {
                                    add(PetColor.Blue)
                                }
                            }
                        }
                    )
                    BoxColorSelectionItem(
                        modifier = Modifier.weight(1f),
                        selected = selectedColors.contains(PetColor.Green),
                        petColor = PetColor.Green,
                        onClick = {
                            selectedColors = if(selectedColors.contains(PetColor.Green)) {
                                selectedColors.toMutableList().apply {
                                    remove(PetColor.Green)
                                }
                            } else {
                                selectedColors.toMutableList().apply {
                                    add(PetColor.Green)
                                }
                            }
                        }
                    )
                    BoxColorSelectionItem(
                        modifier = Modifier.weight(1f),
                        selected = selectedColors.contains(PetColor.Yellow),
                        petColor = PetColor.Yellow,
                        onClick = {
                            selectedColors = if(selectedColors.contains(PetColor.Yellow)) {
                                selectedColors.toMutableList().apply {
                                    remove(PetColor.Yellow)
                                }
                            } else {
                                selectedColors.toMutableList().apply {
                                    add(PetColor.Yellow)
                                }
                            }
                        }
                    )
                    BoxColorSelectionItem(
                        modifier = Modifier.weight(1f),
                        selected = selectedColors.contains(PetColor.Orange),
                        petColor =  PetColor.Orange,
                        onClick = {
                            selectedColors = if(selectedColors.contains(PetColor.Orange)) {
                                selectedColors.toMutableList().apply {
                                    remove(PetColor.Orange)
                                }
                            } else {
                                selectedColors.toMutableList().apply {
                                    add(PetColor.Orange)
                                }
                            }
                        }
                    )
                    BoxColorSelectionItem(
                        modifier = Modifier.weight(1f),
                        selected = selectedColors.contains(PetColor.Red),
                        petColor = PetColor.Red,
                        onClick = {
                            selectedColors = if(selectedColors.contains(PetColor.Red)) {
                                selectedColors.toMutableList().apply {
                                    remove(PetColor.Red)
                                }
                            } else {
                                selectedColors.toMutableList().apply {
                                    add(PetColor.Red)
                                }
                            }
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            GradientMaterialButtonV2(
                modifier = Modifier.fillMaxWidth(),
                elevation = Dimensions.CommonElevation,
                onClick = {
                    onColorSaveClick(selectedColors)
                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                        if (!sheetState.isVisible) {
                            onDismissRequest()
                        }
                    }
                }) {
                Text(
                    modifier = Modifier.padding(15.dp),
                    text = stringResource(id = R.string.save),
                    style = PoppinsRegular18,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetSizeBottomSheet(
    onDismissRequest: () -> Unit,
    sheetState: SheetState,
    selectedPetSizeDefault: PetSize?,
    onPetSizeClick: (PetSize?) -> Unit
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
                    bottom = 24.dp,
                    start = 24.dp,
                    end = 24.dp
                )
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(id = R.string.choose_pets_size),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(24.dp))
            PetSize.entries.forEachIndexed { index, petSize ->
                SizeButton(
                    modifier = Modifier.fillMaxWidth(),
                    petSize = petSize,
                    selectedPetSize = selectedPetSizeDefault,
                    onClick = {
                        onPetSizeClick(it)
                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                            if (!sheetState.isVisible) {
                                onDismissRequest()
                            }
                        }
                    }
                )
                if (index < PetSize.entries.toTypedArray().lastIndex) {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun SizeButton(
    modifier: Modifier = Modifier,
    petSize: PetSize,
    selectedPetSize: PetSize?,
    onClick: (PetSize) -> Unit
) {
    Button(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if(selectedPetSize == petSize) CrushedAlmond else Color.White
        ),
        elevation = ButtonDefaults.buttonElevation(Dimensions.CommonElevation),
        onClick = {
            onClick(petSize)
        }
    ) {
        Text(
            modifier = Modifier.padding(vertical = 15.dp),
            text = stringResource(id = petSize.stringResId),
            style = PoppinsRegular20,
            color = GrayNo4
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarBottomSheet(
    onDismissRequest: () -> Unit,
    sheetState: SheetState,
    date: LocalDate?,
    onDateSaveClick: (LocalDate) -> Unit
) {
    val scope = rememberCoroutineScope()

    var selectedDate by remember {
        mutableStateOf(date)
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .padding(
                    bottom = 24.dp,
                    start = 24.dp,
                    end = 24.dp
                )
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(id = R.string.choose_pets_size),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(24.dp))
            OutlinedTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(elevation = Dimensions.CommonElevation, shape = RoundedCornerShape(100.dp)),
                enabled = false,
                shape = RoundedCornerShape(100.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = GrayNo4,
                    disabledContainerColor = MaterialTheme.colorScheme.background,
                    disabledBorderColor = Color.Transparent,
                    disabledLeadingIconColor = Color.Unspecified
                ),
                value = selectedDate?.formatToString() ?: "",
                onValueChange = {},
                readOnly = true,
                leadingIcon = {
                    Spacer(modifier = Modifier.width(5.dp))
                    Icon(
                        painter = painterResource(id = R.drawable.calendar),
                        contentDescription = null,
                        tint = Color.Unspecified
                    )
                }
            )
            Spacer(modifier = Modifier.height(30.dp))
            Calendar(
                selectedDateDefault = date,
                onDateClick = {
                    selectedDate = it
                }
            )
            Spacer(modifier = Modifier.height(24.dp))
            GradientMaterialButtonV2(
                modifier = Modifier.fillMaxWidth(),
                elevation = Dimensions.CommonElevation,
                onClick = {
                    selectedDate?.let {
                        onDateSaveClick(it)
                    }
                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                        if (!sheetState.isVisible) {
                            onDismissRequest()
                        }
                    }
                }) {
                Text(
                    modifier = Modifier.padding(15.dp),
                    text = stringResource(id = R.string.save),
                    style = PoppinsRegular18,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdSubmittedBottomSheet(
    onConfirmButtonClick: () -> Unit,
    sheetState: SheetState
) {
    ModalBottomSheet(
        onDismissRequest = {},
        sheetState = sheetState,
        containerColor = Color.White,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .padding(
                    bottom = 24.dp,
                    start = 24.dp,
                    end = 24.dp
                )
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = stringResource(id = R.string.your_ad_is_submitted),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = stringResource(id = R.string.submitted_ad_sheet_info),
                style = PoppinsRegular16,
                color = GrayNo4
            )
            Spacer(modifier = Modifier.height(24.dp))
            Image(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .height(266.dp),
                painter = painterResource(id = R.drawable.illustration_placeholder),
                contentScale = ContentScale.FillHeight,
                contentDescription = null
            )
            Spacer(modifier = Modifier.height(24.dp))
            GradientMaterialButtonV2(
                modifier = Modifier.fillMaxWidth(),
                elevation = Dimensions.CommonElevation,
                onClick = {
                    onConfirmButtonClick()
                }) {
                Text(
                    modifier = Modifier.padding(15.dp),
                    text = stringResource(id = R.string.got_it),
                    style = PoppinsRegular18,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
fun AdSubmittedBottomSheetPreview() {
    val adSubmittedBottomSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = false,
        confirmValueChange = { false }
    )

    PhonePreviewAppTheme {
        AdSubmittedBottomSheet(
            onConfirmButtonClick = {},
            sheetState = adSubmittedBottomSheetState
        )
    }
}
