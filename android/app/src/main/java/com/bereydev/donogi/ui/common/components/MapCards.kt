package com.bereydev.donogi.ui.common.components

import android.content.pm.PackageManager
import android.location.Address
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.bereydev.donogi.data.domain.model.Coordinates
import com.bereydev.donogi.ui.extensions.clickableWithoutIndication
import com.bereydev.donogi.ui.theme.CrushedAlmond
import com.bereydev.donogi.ui.theme.Dimensions
import com.bereydev.donogi.ui.theme.DoombullBrown
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.PoppinsRegular20
import com.bereydev.donogi.utils.maps.LocationConstants
import com.bereydev.donogi.utils.maps.hasLocationPermission
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun InteractiveMapCard(
    modifier: Modifier = Modifier,
    selectedAddress: Address?,
    currentLocation: LatLng?,
    isAddressLoading: Boolean = false,
    mapUiSettings: MapUiSettings = MapUiSettings(
        compassEnabled = false,
        indoorLevelPickerEnabled = false,
        mapToolbarEnabled = false,
        myLocationButtonEnabled = false,
        rotationGesturesEnabled = false,
        scrollGesturesEnabled = false,
        scrollGesturesEnabledDuringRotateOrZoom = false,
        tiltGesturesEnabled = false,
        zoomControlsEnabled = false,
        zoomGesturesEnabled = false
    ),
    onClick: () -> Unit,
    headerContentBackgroundColor: Color,
    onLocationPermissionsGranted: () -> Unit,
    headerContent: @Composable RowScope.() -> Unit
) {
    val requiredPermissions = LocationConstants.locationPermissions
    val context = LocalContext.current
    val notGranted = requiredPermissions.filter {
        ContextCompat.checkSelfPermission(context.applicationContext, it) != PackageManager.PERMISSION_GRANTED
    }

    val permissionState = rememberMultiplePermissionsState(
        permissions = LocationConstants.locationPermissions
    )

    LaunchedEffect(!context.hasLocationPermission()) {
        permissionState.launchMultiplePermissionRequest()
    }

    when {
        permissionState.allPermissionsGranted -> {
            LaunchedEffect(Unit) {
                onLocationPermissionsGranted.invoke()
            }
        }
    }

    Card(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(Dimensions.CommonElevation)
    ) {
        Box(modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
        ) {
            if (isAddressLoading) {
                Box(modifier = Modifier.matchParentSize()) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center), color = DoombullBrown
                    )
                }
            } else {
                val latLng = selectedAddress?.let { LatLng(it.latitude, it.longitude) }
                val cameraPositionState = CameraPositionState().apply {
                    position = latLng?.let {
                        CameraPosition.fromLatLngZoom(it, LocationConstants.selectedLocationZoom)
                    } ?: currentLocation?.let {
                        CameraPosition.fromLatLngZoom(it, LocationConstants.selectedLocationZoom)
                    } ?: CameraPosition.fromLatLngZoom(
                        LocationConstants.defaultLatLng,
                        LocationConstants.notSelectedLocationZoom
                    )
                }

                GoogleMap(
                    modifier = Modifier.matchParentSize(),
                    onMapClick = {
                        onClick()
                    },
                    cameraPositionState = cameraPositionState,
                    properties = MapProperties(isMyLocationEnabled = notGranted.isEmpty()),
                    uiSettings = mapUiSettings
                ) {
                    latLng?.let {
                        Marker(
                            state = MarkerState(position = it)
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(color = headerContentBackgroundColor)
                        .align(Alignment.TopCenter)
                        .clickableWithoutIndication {
                            onClick()
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    headerContent()
                }
            }
        }
    }
}

@Composable
fun MapCard(
    modifier: Modifier = Modifier,
    address: String?,
    coordinates: Coordinates?,
    mapUiSettings: MapUiSettings = MapUiSettings(
        compassEnabled = false,
        indoorLevelPickerEnabled = false,
        mapToolbarEnabled = false,
        myLocationButtonEnabled = false,
        rotationGesturesEnabled = false,
        scrollGesturesEnabled = false,
        scrollGesturesEnabledDuringRotateOrZoom = false,
        tiltGesturesEnabled = false,
        zoomControlsEnabled = false,
        zoomGesturesEnabled = false
    ),
    headerContentBackgroundColor: Color,
    headerContent: @Composable RowScope.() -> Unit,
) {
    val requiredPermissions = LocationConstants.locationPermissions
    val context = LocalContext.current
    val notGranted = requiredPermissions.filter {
        ContextCompat.checkSelfPermission(context.applicationContext, it) != PackageManager.PERMISSION_GRANTED
    }

    Card(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(Dimensions.CommonElevation),
        border = BorderStroke(width = 1.dp, color = CrushedAlmond)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (coordinates == null || address == null) {
                Box(modifier = Modifier.matchParentSize()) {
                    Text(
                        modifier = Modifier.align(Alignment.Center),
                        text = "Map loading error",
                        style = PoppinsRegular20,
                        color = GrayNo4
                    )
                }
            } else {
                val latLng = LatLng(coordinates.lat, coordinates.lng)
                val cameraPositionState = rememberCameraPositionState {
                    position = CameraPosition.fromLatLngZoom(latLng, LocationConstants.selectedLocationZoom)
                }

                GoogleMap(
                    modifier = Modifier.matchParentSize(),
                    cameraPositionState = cameraPositionState,
                    properties = MapProperties(isMyLocationEnabled = notGranted.isEmpty()),
                    uiSettings = mapUiSettings
                ) {
                    Marker(
                        state = MarkerState(position = latLng)
                    )
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(color = headerContentBackgroundColor),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        headerContent()
                    }
                    HorizontalDivider(
                        modifier = Modifier
                            .height(1.dp)
                            .fillMaxWidth(),
                        color = CrushedAlmond
                    )
                }
            }
        }
    }
}