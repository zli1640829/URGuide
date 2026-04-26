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
import coil.compose.AsyncImage // Coil
import com.zli164.urguide.model.Place

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController, viewModel: MainViewModel) {
    val places by viewModel.places.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()

    // control status of expansion menu
    var expanded by remember { mutableStateOf(false) }
    // control showcase of Dialog and location
    var selectedPlaceForDialog by remember { mutableStateOf<Place?>(null) }

    val urCoordinates = LatLng(43.1284, -77.6289)
    val cameraPositionState = rememberCameraPositionState { position = CameraPosition.fromLatLngZoom(urCoordinates, 14f) }

    Box(modifier = Modifier.fillMaxSize()) {
        // map
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState
        ) {
            places.forEach { place ->
                Marker(
                    state = MarkerState(position = LatLng(place.geometry.location.lat, place.geometry.location.lng)),
                    title = place.name,
                    // intercept Marker tap，show our Dialog
                    onClick = {
                        selectedPlaceForDialog = place
                        true // no need default map animation
                    }
                )
            }
        }

        // 2. Dropdown menu
        Box(modifier = Modifier.padding(16.dp).align(Alignment.TopStart)) {
            ElevatedFilterChip(
                selected = true,
                onClick = { expanded = true },
                label = { Text("Filter: $selectedCategory") },
                trailingIcon = { Icon(Icons.Default.ArrowDropDown, "Drop Down") }
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                listOf("All", "Dining Hall", "Class Room", "Residence Hall").forEach { category ->
                    DropdownMenuItem(
                        text = { Text(category) },
                        onClick = {
                            viewModel.setCategory(category)
                            expanded = false
                        }
                    )
                }
            }
        }

        // 3. detail Dialog
        selectedPlaceForDialog?.let { place ->
            AlertDialog(
                onDismissRequest = { selectedPlaceForDialog = null },
                title = { Text(place.name) },
                text = {
                    Column {
                        // use Coil to load internet or local images
                        AsyncImage(
                            model = place.photoUrl ?: "https://via.placeholder.com/400x200.png?text=No+Image",
                            contentDescription = "Place Photo",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Rating: ${place.rating ?: "N/A"} ⭐", style = MaterialTheme.typography.bodyLarge)
                        Text(text = "Category: ${place.category}", style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "A great place on campus to visit.", style = MaterialTheme.typography.bodySmall)
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        selectedPlaceForDialog = null // close window
                        navController.navigate("detail/${place.name}") // jump to detail page
                    }) {
                        Text("View Details")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { selectedPlaceForDialog = null }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}