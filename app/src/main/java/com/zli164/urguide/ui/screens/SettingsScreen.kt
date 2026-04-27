package com.zli164.urguide.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.zli164.urguide.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController, viewModel: MainViewModel) {
    // listen to all settings
    val isLocalMode by viewModel.isLocalMode.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val language by viewModel.language.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Settings") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {

            // switch data source
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Data Source", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = if (isLocalMode) "Reading from local file" else "Fetching from live API",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Switch(
                    checked = !isLocalMode,
                    onCheckedChange = { isApiMode ->
                        viewModel.toggleDataSource(!isApiMode)
                    }
                )
            }

            Divider()

            // commenter name
            Column {
                Text("Reviewer Name", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = userName,
                    onValueChange = { viewModel.setUserName(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    singleLine = true
                )
            }

            Divider()

            // Radio Buttons
            Column {
                Text("Theme", style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = !isDarkMode,
                        onClick = { viewModel.setDarkMode(false) }
                    )
                    Text("Light Mode", modifier = Modifier.padding(end = 16.dp))

                    RadioButton(
                        selected = isDarkMode,
                        onClick = { viewModel.setDarkMode(true) }
                    )
                    Text("Dark Mode")
                }
            }

            Divider()

            var languageDropdownExpanded by remember { mutableStateOf(false) }
            val languageOptions = listOf("English", "日本語")

            Column {
                Text("Language", style = MaterialTheme.typography.titleMedium)
                ExposedDropdownMenuBox(
                    expanded = languageDropdownExpanded,
                    onExpandedChange = { languageDropdownExpanded = !languageDropdownExpanded },
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    OutlinedTextField(
                        value = language,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = languageDropdownExpanded) },
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = languageDropdownExpanded,
                        onDismissRequest = { languageDropdownExpanded = false }
                    ) {
                        languageOptions.forEach { selectionOption ->
                            DropdownMenuItem(
                                text = { Text(selectionOption) },
                                onClick = {
                                    viewModel.setLanguage(selectionOption)
                                    languageDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }
            Divider()
            Column(modifier = Modifier.fillMaxWidth()) {
                TextButton(
                    onClick = { navController.navigate("info") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("About App Info")
                }

                TextButton(
                    onClick = { navController.navigate("legal") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Legal & Attributions")
                }
            }
        }
    }
}