package com.bereydev.donogi.ui.common.screens.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.common.components.DoNogiGlobalStateScreenWrapper
import com.bereydev.donogi.ui.common.components.GradientMaterialButtonV2
import com.bereydev.donogi.ui.common.components.SearchDropDownTextField
import com.bereydev.donogi.ui.theme.BlueAster
import com.bereydev.donogi.ui.theme.Dimensions
import com.bereydev.donogi.ui.theme.DoNogiColor
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.Percentage
import com.bereydev.donogi.ui.theme.PoppinsRegular14
import com.bereydev.donogi.ui.theme.PoppinsRegular18
import com.bereydev.donogi.ui.theme.Shimmer
import com.bereydev.donogi.utils.maps.LocationConstants
import com.bereydev.donogi.utils.maps.hasLocationPermission
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.Circle
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Polygon
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.launch
import timber.log.Timber

private val widthPercentage = Percentage.percent_90

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun MapScreen(
    state: MapState,
    onEvent: (MapEvent) -> Unit,
    onBackButtonClick: () -> Unit
) {
    val context = LocalContext.current

    var locationSearchValue by remember { mutableStateOf("") }

    var isAddressSearchShownState by remember { mutableStateOf(false) }

    var isRationaleShownState by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(key1 = state.placesPredictions) {
        isAddressSearchShownState = state.placesPredictions.isNotEmpty()
        Timber.d("MapLogs - isAddressSearchShownState = $isAddressSearchShownState")
    }

    // Get local density from composable
    val localDensity = LocalDensity.current
    // Create element height in pixel state
    var headerRowHeightDp by remember {
        mutableStateOf(0.dp)
    }

    val permissionState = rememberMultiplePermissionsState(
        permissions = LocationConstants.locationPermissions
    )

    LaunchedEffect(!context.hasLocationPermission()) {
        permissionState.launchMultiplePermissionRequest()
    }

    val uiSettings = MapUiSettings(
        indoorLevelPickerEnabled = false,
        mapToolbarEnabled = false,
        tiltGesturesEnabled = false,
        zoomControlsEnabled = false
    )

    DoNogiGlobalStateScreenWrapper(
        showError = state.isError,
        backButtonVisible = true,
        showLoading = state.isLoading,
        onBackButtonClick = onBackButtonClick
    ) {
        Box(modifier = Modifier.fillMaxSize()) {

            when {
                permissionState.allPermissionsGranted -> {
                    LaunchedEffect(Unit) {
                        onEvent(MapEvent.PermissionsGranted)
                    }
                }
                permissionState.shouldShowRationale -> {
                    isRationaleShownState = true
                }
                !permissionState.allPermissionsGranted && !permissionState.shouldShowRationale -> {
                    isRationaleShownState = true
                }
            }

            if(isRationaleShownState) {
                RationaleAlert(onDismiss = { isRationaleShownState = false }) {
                    permissionState.launchMultiplePermissionRequest()
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                val selectedLocation = state.newSearchedLocation ?: state.newSelectedLocation ?: state.selectedLocation
                val currentLoc = state.userLocation?.let {
                    LatLng(
                        state.userLocation.latitude,
                        state.userLocation.longitude
                    )
                }
                val locationForCamera by remember { mutableStateOf(selectedLocation ?: currentLoc) }
                val cameraPositionState = rememberCameraPositionState {
                    position = locationForCamera?.let {
                        CameraPosition.fromLatLngZoom(it, LocationConstants.selectedLocationZoom)
                    } ?: CameraPosition.fromLatLngZoom(LocationConstants.defaultLatLng, LocationConstants.notSelectedLocationZoom)
                }

                LaunchedEffect(key1 = state.newSearchedLocation?.latitude, key2 = state.newSearchedLocation?.longitude) {
                    state.newSearchedLocation?.let {
                        cameraPositionState.centerOnLocation(it)
                    }
                }

                LaunchedEffect(cameraPositionState.position to cameraPositionState.isMoving) {
                    onEvent(
                        MapEvent.OnLocationChanged(cameraPositionState.position.target)
                    )
                }

                GoogleMap(
                    modifier = Modifier.matchParentSize(),
                    cameraPositionState = cameraPositionState,
                    properties = MapProperties(
                        isIndoorEnabled = true
                    ),
                    uiSettings = uiSettings
                ) {
                    if(currentLoc != null) {
                        Circle(
                            center = currentLoc,
                            radius = 3.0,
                            fillColor = Shimmer,
                            strokeColor = DoNogiColor.Blue
                        )
                    }
                    Polygon(
                        points = state.supportedArea,
                        fillColor = Shimmer.copy(alpha = .2f),
                        strokeWidth = 2f,
                        strokeColor = BlueAster
                    )
                }
                Icon(
                    modifier = Modifier.align(Alignment.Center).absoluteOffset(y = (-20).dp),
                    painter = painterResource(id = R.drawable.location_marker),
                    contentDescription = null,
                    tint = Color.Unspecified
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth(widthPercentage)
                        .padding(top = 20.dp)
                        .align(Alignment.TopCenter)
                ) {
                    Button(
                        modifier = Modifier.size(headerRowHeightDp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White
                        ),
                        contentPadding = PaddingValues(0.dp),
                        elevation = ButtonDefaults.buttonElevation(Dimensions.CommonElevation),
                        onClick = onBackButtonClick
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.arrow_back),
                            contentDescription = stringResource(id = R.string.cont_desc_go_back),
                            tint = Color.Unspecified
                        )
                    }
                    Spacer(modifier = Modifier.width(9.dp))
                    SearchDropDownTextField(
                        modifier = Modifier
                            .weight(1f)
                            .shadow(elevation = Dimensions.CommonElevation, shape = RoundedCornerShape(100.dp))
                            .clip(shape = RoundedCornerShape(100.dp))
                            .onGloballyPositioned {
                                headerRowHeightDp = with(localDensity) { it.size.height.toDp() }
                            },
                        label = stringResource(id = R.string.search___),
                        textFilter = state.chosenSearchedPlace?.placeName ?: locationSearchValue,
                        readOnly = state.chosenSearchedPlace != null,
                        onTextFilterChanged = {
                            locationSearchValue = it
                            onEvent(MapEvent.OnPlaceSearchTextChange(it))
                        },
                        isSearching = state.isAddressSearching,
                        searchResults = state.placesPredictions,
                        isSearchShownState = isAddressSearchShownState,
                        leadingIcon = {
                            Icon(
                                painter = painterResource(id = R.drawable.magnifying_glass_regular),
                                contentDescription = null,
                                tint = Color.Unspecified
                            )
                        },
                        clearIconShow = state.chosenSearchedPlace?.placeName?.isNotEmpty()
                            ?: locationSearchValue.isNotEmpty(),
                        onItemClick = {
                            onEvent(MapEvent.OnPlaceSearchClick(it))
                        },
                        onSelectionClearClick = {
                            onEvent(MapEvent.OnPlaceSearchClick(null))
                        },
                        onExpandedChange = {
                            if(!isAddressSearchShownState) {
                                if(state.placesPredictions.isNotEmpty())
                                    isAddressSearchShownState = true
                            } else {
                                isAddressSearchShownState = false
                            }

                        },
                        hideDropDownMenu = {
                            isAddressSearchShownState = false
                        }
                    )
                    if(currentLoc != null) {
                        Spacer(modifier = Modifier.width(9.dp))
                        Button(
                            modifier = Modifier.size(headerRowHeightDp),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White
                            ),
                            contentPadding = PaddingValues(0.dp),
                            elevation = ButtonDefaults.buttonElevation(Dimensions.CommonElevation),
                            onClick = {
                                coroutineScope.launch {
                                    cameraPositionState.centerOnLocation(currentLoc)
                                }
                            }
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.my_location),
                                contentDescription = null,
                                tint = Color.Unspecified
                            )
                        }
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth(widthPercentage)
                        .padding(bottom = 20.dp)
                        .align(Alignment.BottomCenter),
                ) {
                    Spacer(modifier = Modifier.height(10.dp))
                    GradientMaterialButtonV2(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(55.dp),
                        enabled = state.isLocationInRange,
                        elevation = Dimensions.CommonElevation,
                        onClick = {
                            state.newSelectedLocation?.let {
                                onEvent(MapEvent.OnLocationSaveClick(it))
                            }
                        }
                    ) {
                        Text(
                            text = stringResource(
                                id = if(state.isLocationInRange) R.string.save else R.string.area_not_covered
                            ),
                            style = if(state.isLocationInRange) PoppinsRegular18 else PoppinsRegular14,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RationaleAlert(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties()
    ) {
        Surface(
            modifier = Modifier
                .wrapContentWidth()
                .wrapContentHeight(),
            shape = MaterialTheme.shapes.large,
            tonalElevation = AlertDialogDefaults.TonalElevation
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(id = R.string.permission_request_info),
                    color = GrayNo4
                )
                Spacer(modifier = Modifier.height(24.dp))
                TextButton(
                    onClick = {
                        onConfirm()
                        onDismiss()
                    },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(
                        text = stringResource(id = R.string.ok),
                        color = GrayNo4
                    )
                }
            }
        }
    }
}

private suspend fun CameraPositionState.centerOnLocation(
    location: LatLng
) = animate(
    update = CameraUpdateFactory.newLatLngZoom(
        location,
        15f
    ),
    durationMs = 1500
)
