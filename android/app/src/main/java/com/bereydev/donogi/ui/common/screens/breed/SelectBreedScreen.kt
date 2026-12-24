package com.bereydev.donogi.ui.common.screens.breed

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.R
import com.bereydev.donogi.data.domain.model.Breed
import com.bereydev.donogi.ui.common.components.GradientMaterialButtonV2
import com.bereydev.donogi.ui.common.components.HeaderBlurryComponent
import com.bereydev.donogi.ui.extensions.clickableWithoutIndication
import com.bereydev.donogi.ui.theme.Beige
import com.bereydev.donogi.ui.theme.Dimensions
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.LightStone
import com.bereydev.donogi.ui.theme.Percentage
import com.bereydev.donogi.ui.theme.PoppinsRegular18
import com.bereydev.donogi.ui.theme.ReadingTeaLeaves
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme

private val itemsWidthPercent = Percentage.percent_90

@Composable
fun SelectBreedScreen(
    state: SelectBreedState,
    onEvent: (SelectBreedEvent) -> Unit,
    onBackClick: () -> Unit,
    onBreedSaveClick: (Breed) -> Unit
) {
    var breedSearchValue by remember { mutableStateOf("") }

    // Get local density from composable
    val localDensity = LocalDensity.current
    // Create element height in pixel state
    var headerRowHeightDp by remember {
        mutableStateOf(0.dp)
    }

    var saveButtonHeightDp by remember {
        mutableStateOf(0.dp)
    }

    HeaderBlurryComponent(
        customHeader = { modifier ->
            Row(
                modifier = modifier
            ) {
                Button(
                    modifier = Modifier.size(headerRowHeightDp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White
                    ),
                    contentPadding = PaddingValues(0.dp),
                    elevation = ButtonDefaults.buttonElevation(Dimensions.CommonElevation),
                    onClick = onBackClick
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.arrow_back),
                        contentDescription = stringResource(id = R.string.cont_desc_go_back),
                        tint = Color.Unspecified
                    )
                }
                Spacer(modifier = Modifier.width(9.dp))
                OutlinedTextField(
                    modifier = Modifier
                        .weight(1f)
                        .shadow(
                            elevation = Dimensions.CommonElevation,
                            shape = RoundedCornerShape(100.dp)
                        )
                        .onGloballyPositioned {
                            headerRowHeightDp = with(localDensity) { it.size.height.toDp() }
                        },
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.background,
                        unfocusedContainerColor = MaterialTheme.colorScheme.background,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = ReadingTeaLeaves,
                        unfocusedTextColor = ReadingTeaLeaves,
                        cursorColor = ReadingTeaLeaves,
                        selectionColors = TextSelectionColors(
                            handleColor = GrayNo4,
                            backgroundColor = LightStone
                        )
                    ),
                    value = breedSearchValue,
                    onValueChange = {
                        breedSearchValue = it
                        onEvent(SelectBreedEvent.OnBreedSearchTextChange(it))
                    },
                    textStyle = MaterialTheme.typography.displayLarge,
                    placeholder = {
                        Text(
                            text = stringResource(id = R.string.search___),
                            style = MaterialTheme.typography.displayLarge,
                            color = ReadingTeaLeaves
                        )
                    },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.magnifying_glass_regular),
                            contentDescription = null,
                            tint = Color.Unspecified
                        )
                    }
                )
            }
        },
        bottomButton = {
            GradientMaterialButtonV2(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned {
                        saveButtonHeightDp = with(localDensity) { it.size.height.toDp() }
                    },
                elevation = Dimensions.CommonElevation,
                onClick = {
                    onBreedSaveClick(state.selectedBreed)
                }
            ) {
                Text(
                    modifier = Modifier.padding(15.dp),
                    text = stringResource(id = R.string.save),
                    style = PoppinsRegular18,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(top = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Spacer(modifier = Modifier.height(innerPadding.calculateTopPadding()))
            }
            items(state.breeds) { item ->
                BreedRadioSelectionItem(
                    modifier = Modifier.fillMaxWidth(itemsWidthPercent),
                    selected = item == state.selectedBreed,
                    breed = item,
                    onClick = {
                        onEvent(SelectBreedEvent.OnBreedSelect(item))
                    }
                )
                Spacer(modifier = Modifier.height(15.dp))
            }
            item {
                Spacer(modifier = Modifier.height(innerPadding.calculateBottomPadding()))
            }
        }
    }
}

@Composable
fun BreedRadioSelectionItem(
    modifier: Modifier = Modifier,
    selected: Boolean,
    breed: Breed,
    onClick: () -> Unit,
) {
    val interactionSource = remember {
        MutableInteractionSource()
    }
    // Using Card with Row inside breaks screen when keyboard is visible (with adjustResize)
    Box(
        modifier = modifier
            .height(156.dp)
            .padding(top = 5.dp, bottom = 5.dp)
            .shadow(
                elevation = Dimensions.CommonElevation,
                shape = RoundedCornerShape(25.dp)
            )
            .border(
                border = if (selected) BorderStroke(
                    width = 3.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                ) else BorderStroke(0.dp, MaterialTheme.colorScheme.onPrimary),
                shape = RoundedCornerShape(25.dp)
            )
            .background(shape = RoundedCornerShape(25.dp), color = Beige)
            .clickableWithoutIndication(
                interactionSource = interactionSource
            ) {
                onClick()
            },
    ) {
        Row(
            modifier = modifier
                .padding(vertical = 24.dp)
                .align(Alignment.CenterStart),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(start = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    modifier = Modifier.size(26.dp),
                    selected = selected,
                    onClick = onClick,
                    colors = RadioButtonDefaults.colors(
                        selectedColor = MaterialTheme.colorScheme.onPrimary,
                        unselectedColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    interactionSource = interactionSource
                )
                Spacer(modifier = Modifier.width(22.dp))
                Text(
                    text = stringResource(id = breed.nameResId),
                    style = PoppinsRegular18,
                    color = if (selected) MaterialTheme.colorScheme.onPrimary else GrayNo4,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                )
                Spacer(modifier = Modifier.width(22.dp))
            }
            if(breed.pictureResId != null) {
                Image(
                    modifier = Modifier
                        .fillMaxHeight(),
                    painter = painterResource(id = breed.pictureResId),
                    contentDescription = stringResource(id = breed.nameResId),
                    contentScale = ContentScale.FillHeight
                )
            }
        }
    }
}

@Composable
@Preview
fun BreedRadioSelectionItemPreview() {
    PhonePreviewAppTheme {
        BreedRadioSelectionItem(
            modifier = Modifier
                .fillMaxWidth(itemsWidthPercent),
            selected = true,
            breed = Breed.supportedDogBreeds.get(1),
            onClick = {}
        )
    }
}
