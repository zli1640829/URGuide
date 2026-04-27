package com.zli164.urguide.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.zli164.urguide.R

@Composable
fun translateCategory(category: String): String {
    return when (category) {
        "All" -> stringResource(R.string.category_all)
        "Dining Hall" -> stringResource(R.string.category_dining_hall)
        "Class Room" -> stringResource(R.string.category_class_room)
        "Residence Hall" -> stringResource(R.string.category_residence_hall)
        else -> category
    }
}