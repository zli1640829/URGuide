package com.zli164.urguide

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.zli164.urguide.ui.theme.URGuideTheme
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private val mainViewModel: MainViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val isDarkMode by mainViewModel.isDarkMode.collectAsState()

            URGuideTheme(darkTheme = isDarkMode) {
                URTourApp(viewModel = mainViewModel)
            }
        }
    }
}
