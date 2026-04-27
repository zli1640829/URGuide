package com.zli164.urguide.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.zli164.urguide.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.title_legal)) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // TOS
            item {
                Text(
                    text = stringResource(R.string.header_tos),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                )
                Text(
                    text = stringResource(R.string.content_tos),
                    style = MaterialTheme.typography.bodyMedium
                )
                Divider(modifier = Modifier.padding(vertical = 16.dp))
            }

            // Attributions
            item {
                Text(
                    text = stringResource(R.string.header_attributions),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            item { AttributionItem("Google Places API", "Used for fetching location data, categories, and photos.") }
            item { AttributionItem("Maps SDK for Android", "Provided by Google for rendering interactive campus maps.") }
            item { AttributionItem("Coil", "Image loading library for Android, backed by Kotlin Coroutines.") }
            item { AttributionItem("FuzzyWuzzy", "Fuzzy string matching algorithm used for the smart search feature.") }
            item { AttributionItem("Retrofit & Gson", "Type-safe HTTP client and JSON serialization by Square and Google.") }
            item { AttributionItem("Gemini AI", "Assisted in architecture design, logic debugging, and Compose UI generation.") }
        }
    }
}

@Composable
fun AttributionItem(title: String, description: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Text(text = description, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
        }
    }
}