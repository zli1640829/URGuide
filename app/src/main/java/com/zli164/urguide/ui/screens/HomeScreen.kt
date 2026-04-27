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
import coil.compose.AsyncImage // Coil
import com.zli164.urguide.R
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
    val cameraPositionState = rememberCameraPositionState { position = CameraPosition.fromLatLngZoom(urCoordinates, 15f) }

    val categoryAll = stringResource(R.string.category_all)
    val categoryDining = stringResource(R.string.category_dining_hall)
    val categoryClass = stringResource(R.string.category_class_room)
    val categoryRes = stringResource(R.string.category_residence_hall)
    val categories = listOf(categoryAll, categoryDining, categoryClass, categoryRes)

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
        Box(modifier = Modifier.padding(17.dp).align(Alignment.TopStart)) {
            ElevatedFilterChip(
                selected = true,
                onClick = { expanded = true },
                label = { Text(stringResource(R.string.filter_label, selectedCategory)) },
                trailingIcon = { Icon(Icons.Default.ArrowDropDown, stringResource(R.string.desc_drop_down)) }
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                categories.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(translateCategory(category))},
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
                            contentDescription = stringResource(R.string.desc_place_photo),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = stringResource(R.string.rating_format, place.rating ?: "N/A"), style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = stringResource(R.string.category_format, place.category ?: stringResource(R.string.unknown_category)),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        selectedPlaceForDialog = null // close window
                        navController.navigate("detail/${place.name}") // jump to detail page
                    }) {
                        Text(stringResource(R.string.btn_view_details))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { selectedPlaceForDialog = null }) {
                        Text(stringResource(R.string.btn_cancel))
                    }
                }
            )
        }
    }
}

