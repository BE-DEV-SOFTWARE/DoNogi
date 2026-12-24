package com.bereydev.donogi.ui.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.theme.DoombullBrown
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.LightStone
import com.bereydev.donogi.ui.theme.PoppinsRegular16
import com.bereydev.donogi.ui.theme.ReadingTeaLeaves
import timber.log.Timber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> SearchDropDownTextField(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    label: String,
    textFilter: String,
    onTextFilterChanged: (String) -> Unit,
    isSearching: Boolean,
    searchResults: List<T>,
    isSearchShownState: Boolean,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    clearIconShow: Boolean = false,
    onItemClick: (T) -> Unit,
    onSelectionClearClick: () -> Unit = {},
    onExpandedChange: () -> Unit,
    hideDropDownMenu: () -> Unit,
    textFieldColors: TextFieldColors = OutlinedTextFieldDefaults.colors(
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
    )
) {

    //initial height set at 0.dp
    var componentWidth by remember { mutableStateOf(0.dp) }
    // get local density from composable
    val density = LocalDensity.current

    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        ExposedDropdownMenuBox(
            modifier = Modifier
                .weight(1f)
                .background(Color.White, RoundedCornerShape(5.dp)),
            expanded = isSearchShownState,
            onExpandedChange = { onExpandedChange() }
        ) {
            OutlinedTextField(
                value = textFilter,
                enabled = enabled,
                textStyle = PoppinsRegular16,
                placeholder = {
                    Text(
                        text = label,
                        style = PoppinsRegular16,
                        color = ReadingTeaLeaves
                    )
                },
                leadingIcon = {
                    if (leadingIcon != null) leadingIcon()
                },
                trailingIcon = {
                    if (isSearching) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = DoombullBrown,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (trailingIcon != null) trailingIcon()
                            if (clearIconShow || textFilter.isNotBlank()) {
                                Spacer(modifier = Modifier.width(10.dp))
                                Icon(
                                    modifier = Modifier.clickable {
                                        onTextFilterChanged("")
                                        onSelectionClearClick()
                                    },
                                    painter = painterResource(R.drawable.close),
                                    tint = Color.Unspecified,
                                    contentDescription = null
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                    }
                },
                onValueChange = {
                    onTextFilterChanged(it)
                },
                readOnly = readOnly,
                colors = textFieldColors,
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth(),
                singleLine = true
            )
            DropdownMenu(
                modifier = Modifier
                    .background(Color.White)
                    .exposedDropdownSize(true)
                    .onGloballyPositioned {
                        componentWidth = with(density) {
                            it.size.width.toDp()
                        }
                    },
                properties = PopupProperties(
                    focusable = false,
                    clippingEnabled = false
                ),
                expanded = isSearchShownState,
                offset = DpOffset(0.dp, 1.dp),
                onDismissRequest = { hideDropDownMenu() }
            ) {
                if (searchResults.size > 10) {
                    Box(modifier = Modifier.size(width = componentWidth, height = 300.dp)) {
                        LazyColumn {
                            items(searchResults) { item ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = item.toString(),
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                    },
                                    onClick = {
                                        onTextFilterChanged("")
                                        onItemClick(item)
                                        hideDropDownMenu()
                                    },
                                )
                            }
                        }
                    }
                } else {
                    Timber.d("MapLogs - searchResults = $searchResults")
                    searchResults.forEachIndexed { index, item ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = item.toString(),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            },
                            onClick = {
                                onTextFilterChanged("")
                                onItemClick(item)
                                hideDropDownMenu()
                            }
                        )
                        if(index < searchResults.size-1) {
                            Divider(
                                modifier = Modifier.fillMaxWidth(),
                                thickness = 1.dp,
                                color = GrayNo4
                            )
                        }
                    }
                }
            }
        }
    }
}