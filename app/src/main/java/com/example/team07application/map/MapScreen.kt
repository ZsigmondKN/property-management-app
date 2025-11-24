package com.example.team07application.map


import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.example.team07application.properties.data.Property
import com.example.team07application.location.LocationViewModel
import com.google.android.gms.maps.CameraUpdateFactory


@Composable
fun MapScreen(
    properties: List<Property>,
    locationViewModel: LocationViewModel
) {
    val userLat = locationViewModel.latitude
    val userLon = locationViewModel.longitude

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            if (userLat != null && userLon != null)
                LatLng(userLat, userLon)
            else
                LatLng(54.5, -3.0),
            8f
        )
    }

    val userMarkerState = remember {
        MarkerState(position = LatLng(54.5, -3.0))
    }


    LaunchedEffect(userLat, userLon) {
        if (userLat != null && userLon != null) {
            userMarkerState.position = LatLng(userLat, userLon)
        }
    }


    GoogleMap(cameraPositionState = cameraPositionState) {


        Marker(
            state = userMarkerState,
            title = "Your Location"
        )

        properties.forEach { property ->
            if (property.latitude != null && property.longitude != null) {
                Marker(
                    state = MarkerState(LatLng(property.latitude, property.longitude)),
                    title = property.address
                )
            }
        }
    }
}