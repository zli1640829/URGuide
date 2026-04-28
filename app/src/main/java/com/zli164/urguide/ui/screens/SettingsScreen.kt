package com.zli164.urguide.ui.screens

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.navigation.NavController
import com.zli164.urguide.MainViewModel
import com.zli164.urguide.R

@Composable
fun SettingsScreen(navController: NavController, viewModel: MainViewModel) {
    val isLocalMode by viewModel.isLocalMode.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val language by viewModel.language.collectAsState()

    SettingsScreenContent(
        isLocalMode = isLocalMode,
        userName = userName,
        isDarkMode = isDarkMode,
        language = language,
        onToggleDataSource = { isLocal -> viewModel.toggleDataSource(isLocal) },
        onUserNameChange = { name -> viewModel.setUserName(name) },
        onDarkModeChange = { isDark -> viewModel.setDarkMode(isDark) },
        onLanguageSelect = { selectionOption ->
            viewModel.setLanguage(selectionOption)
            val localeCode = if (selectionOption == "中文" || selectionOption == "Chinese") "zh-CN" else "en"
            val appLocale: LocaleListCompat = LocaleListCompat.forLanguageTags(localeCode)
            AppCompatDelegate.setApplicationLocales(appLocale)
        },
        onNavigateInfo = { navController.navigate("info") },
        onNavigateLegal = { navController.navigate("legal") }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreenContent(
    isLocalMode: Boolean,
    userName: String,
    isDarkMode: Boolean,
    language: String,
    onToggleDataSource: (Boolean) -> Unit,
    onUserNameChange: (String) -> Unit,
    onDarkModeChange: (Boolean) -> Unit,
    onLanguageSelect: (String) -> Unit,
    onNavigateInfo: () -> Unit,
    onNavigateLegal: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.title_settings)) })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(stringResource(R.string.setting_data_source), style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = if (isLocalMode) stringResource(R.string.data_source_local) else stringResource(R.string.data_source_api),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Switch(
                    checked = !isLocalMode,
                    onCheckedChange = { isApiMode ->
                        onToggleDataSource(!isApiMode) // 使用回调
                    }
                )
            }

            Divider()

            Column {
                Text(stringResource(R.string.setting_reviewer_name), style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = userName,
                    onValueChange = onUserNameChange, // 使用回调
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    singleLine = true
                )
            }

            Divider()

            Column {
                Text(stringResource(R.string.setting_theme), style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = !isDarkMode,
                        onClick = { onDarkModeChange(false) } // 使用回调
                    )
                    Text(stringResource(R.string.theme_light), modifier = Modifier.padding(end = 16.dp))

                    RadioButton(
                        selected = isDarkMode,
                        onClick = { onDarkModeChange(true) } // 使用回调
                    )
                    Text(stringResource(R.string.theme_dark))
                }
            }

            Divider()

            var languageDropdownExpanded by remember { mutableStateOf(false) }
            val languageOptions = listOf(stringResource(R.string.lang_english), stringResource(R.string.lang_chinese))

            Column {
                Text(stringResource(R.string.setting_language), style = MaterialTheme.typography.titleMedium)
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
                                    onLanguageSelect(selectionOption) // 触发提升的回调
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
                    onClick = onNavigateInfo, // 使用回调
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.btn_about_app))
                }

                TextButton(
                    onClick = onNavigateLegal, // 使用回调
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.btn_legal_attributions))
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SettingsScreenPreview() {
    MaterialTheme {
        SettingsScreenContent(
            isLocalMode = true,
            userName = "Zhiheng",
            isDarkMode = false,
            language = "English",
            onToggleDataSource = {},
            onUserNameChange = {},
            onDarkModeChange = {},
            onLanguageSelect = {},
            onNavigateInfo = {},
            onNavigateLegal = {}
        )
    }
}