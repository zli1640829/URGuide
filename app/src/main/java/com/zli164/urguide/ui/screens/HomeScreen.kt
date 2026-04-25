package com.zli164.urguide.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.zli164.urguide.MainViewModel
import com.zli164.urguide.R

@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: MainViewModel
) {
    val places by viewModel.places.collectAsState()

    // initial coordinates of the University of Rochester
    val urCoordinates = LatLng(43.1284, -77.6289)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(urCoordinates, 20f)
    }

    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState
    ) {
        places.forEach { place ->
            Marker(
                state = MarkerState(position = LatLng(place.geometry.location.lat, place.geometry.location.lng)),
                title = place.name,
                snippet = "view detail >",
                onInfoWindowClick = {
                    navController.navigate("detail/${place.name}")
                }
            )
        }
    }
}