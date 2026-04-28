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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.zli164.urguide.MainViewModel

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import coil.compose.AsyncImage // Coil
import com.zli164.urguide.R
import com.zli164.urguide.model.Place
import com.zli164.urguide.model.Geometry
import com.zli164.urguide.model.Location

@Composable
fun HomeScreen(navController: NavController, viewModel: MainViewModel) {
    val places by viewModel.places.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()

    HomeScreenContent(
        places = places,
        selectedCategory = selectedCategory,
        onCategorySelect = { viewModel.setCategory(it) },
        onPlaceClick = { place -> navController.navigate("detail/${place.name}") }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenContent(
    places: List<Place>,
    selectedCategory: String,
    onCategorySelect: (String) -> Unit,
    onPlaceClick: (Place) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var selectedPlaceForDialog by remember { mutableStateOf<Place?>(null) }
    val categories = listOf("All", "Dining Hall", "Class Room", "Residence Hall")

    val urCoordinates = LatLng(43.1284, -77.6289)
    val cameraPositionState = rememberCameraPositionState { position = CameraPosition.fromLatLngZoom(urCoordinates, 15f) }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState
        ) {
            places.forEach { place ->
                Marker(
                    state = MarkerState(position = LatLng(place.geometry.location.lat, place.geometry.location.lng)),
                    title = place.name,
                    onClick = {
                        selectedPlaceForDialog = place
                        true
                    }
                )
            }
        }

        Box(modifier = Modifier.padding(17.dp).align(Alignment.TopStart)) {
            ElevatedFilterChip(
                selected = true,
                onClick = { expanded = true },
                label = { Text(stringResource(R.string.filter_label, translateCategory(selectedCategory)) ) },
                trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) }
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                categories.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(translateCategory(category)) },
                        onClick = {
                            onCategorySelect(category)
                            expanded = false
                        }
                    )
                }
            }
        }

        selectedPlaceForDialog?.let { place ->
            AlertDialog(
                onDismissRequest = { selectedPlaceForDialog = null },
                title = { Text(place.name) },
                text = {  },
                confirmButton = {
                    Button(onClick = {
                        selectedPlaceForDialog = null
                        onPlaceClick(place)
                    }) { Text("View Details") }
                },
                dismissButton = {
                    TextButton(onClick = { selectedPlaceForDialog = null }) { Text("Cancel") }
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    val dummyPlaces = listOf(Place("Rush Rhees", 4.8, "Class Room", null,
        Geometry(Location(43.1284, -77.6289))
    ))
    MaterialTheme {
        HomeScreenContent(
            places = dummyPlaces,
            selectedCategory = "All",
            onCategorySelect = {},
            onPlaceClick = {}
        )
    }
}