package com.zli164.urguide.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.zli164.urguide.MainViewModel
import com.zli164.urguide.R
import com.zli164.urguide.model.Geometry
import com.zli164.urguide.model.Location
import com.zli164.urguide.model.Place

@Composable
fun ListScreen(navController: NavController, viewModel: MainViewModel) {
    val places by viewModel.places.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    ListScreenContent(
        places = places,
        selectedCategory = selectedCategory,
        searchQuery = searchQuery,
        onSearchQueryChange = { viewModel.updateSearchQuery(it) },
        onCategorySelect = { viewModel.setCategory(it) },
        onPlaceClick = { place -> navController.navigate("detail/${place.name}") }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreenContent(
    places: List<Place>,
    selectedCategory: String,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelect: (String) -> Unit,
    onPlaceClick: (Place) -> Unit
) {
    val categories = listOf("All", "Dining Hall", "Class Room", "Residence Hall")

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.title_list)) }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {

            ScrollableTabRow(
                selectedTabIndex = categories.indexOf(selectedCategory).takeIf { it >= 0 } ?: 0,
                edgePadding = 16.dp,
                divider = {},
                containerColor = androidx.compose.ui.graphics.Color.Transparent
            ) {
                categories.forEach { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { onCategorySelect(category) }, // state hoisting
                        label = { Text(translateCategory(category)) },
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }

            if (places.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.no_results))
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(places) { place ->
                        PlaceListItem(place = place, onClick = { onPlaceClick(place) })
                    }
                }
            }
        }
    }
}


@Composable
fun PlaceListItem(place: Place, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = place.photoUrl ?: "https://via.placeholder.com/100.png?text=No+Img",
                contentDescription = null,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = place.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = translateCategory(place.category ?: stringResource(R.string.unknown_category)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.rating_star_format, place.rating ?: "N/A"),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ListScreenPreview() {
    val dummyPlaces = listOf(
        Place("Rush Rhees Library", 4.8, "Class Room", null, Geometry(Location(0.0, 0.0))),
        Place("Douglass Dining", 3.2, "Dining Hall", null, Geometry(Location(0.0, 0.0)))
    )
    MaterialTheme {
        ListScreenContent(
            places = dummyPlaces,
            selectedCategory = "All",
            searchQuery = "",
            onSearchQueryChange = {},
            onCategorySelect = {},
            onPlaceClick = {}
        )
    }
}