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
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController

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
                            contentDescription = stringResource(R.string.desc_back)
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

            item { AttributionItem(stringResource(R.string.attr_google_places_title), stringResource(R.string.attr_google_places_desc)) }
            item { AttributionItem(stringResource(R.string.attr_maps_sdk_title), stringResource(R.string.attr_maps_sdk_desc)) }
            item { AttributionItem(stringResource(R.string.attr_coil_title), stringResource(R.string.attr_coil_desc)) }
            item { AttributionItem(stringResource(R.string.attr_fuzzywuzzy_title), stringResource(R.string.attr_fuzzywuzzy_desc)) }
            item { AttributionItem(stringResource(R.string.attr_retrofit_title), stringResource(R.string.attr_retrofit_desc)) }
            item { AttributionItem(stringResource(R.string.attr_gemini_title), stringResource(R.string.attr_gemini_desc)) }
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

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LegalScreenPreview() {
    val navController = androidx.navigation.compose.rememberNavController()
    LegalScreen(navController = navController)
}