package com.zli164.urguide.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.zli164.urguide.model.Place

import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.zli164.urguide.MainViewModel
import com.zli164.urguide.R
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import com.zli164.urguide.model.Geometry
import com.zli164.urguide.model.Location
import com.zli164.urguide.ui.animations.InteractiveStarRating
import com.zli164.urguide.ui.animations.ThumbUpAnimationOverlay
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun DetailScreen(navController: NavController, viewModel: MainViewModel, placeName: String?) {
    val places by viewModel.places.collectAsState()
    val place = places.find { it.name == placeName }
    val currentUserName by viewModel.userName.collectAsState()

    DetailScreenContent(
        place = place,
        currentUserName = currentUserName,
        onBackClick = { navController.popBackStack() },
        onSubmitReview = { rating, comment ->
            place?.let { viewModel.submitReview(it.name, rating, comment) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreenContent(
    place: Place?,
    currentUserName: String,
    onBackClick: () -> Unit,
    onSubmitReview: (Int, String) -> Unit
) {
    val context = LocalContext.current
    var showSuccessAnimation by remember { mutableStateOf(false) }
    val customDescription = remember(place?.name) {
        place?.name?.let { name ->
            val resName = name.replace(" ", "_")
                .filter { it.isLetterOrDigit() || it == '_' }

            val resId = context.resources.getIdentifier(resName, "string", context.packageName)

            if (resId != 0) context.getString(resId) else null
        }
    }
    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(place?.name ?: stringResource(R.string.title_detail_fallback)) },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { padding ->
            if (place == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    Text(stringResource(R.string.place_not_found))
                }
            } else {
                Column(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    AsyncImage(
                        model = place.photoUrl
                            ?: "https://via.placeholder.com/800x400.png?text=No+Image",
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp),
                        contentScale = ContentScale.Crop
                    )

                    val category: String = place.category ?: "None"

                    Column(modifier = Modifier.padding(16.dp)) {

                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            Text(
                                text = "${stringResource(R.string.label_category)} ${translateCategory(category)}",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Text(
                                text = "${stringResource(R.string.label_rating)} ${place.rating ?: "N/A"}",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            repeat(5) { index ->
                                val color = if (index < (place.rating ?: 0.0).toInt())
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.outlineVariant
                                Text("⭐", color = androidx.compose.ui.graphics.Color.Unspecified)
                            }
                        }

                        Divider(modifier = Modifier.padding(vertical = 16.dp))

                        Text(
                            text = stringResource(R.string.title_about),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = customDescription
                                ?: stringResource(R.string.description_placeholder),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 8.dp),

                            color = if (place.name.contains("Douglass")) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(32.dp))

                        Divider(modifier = Modifier.padding(vertical = 16.dp))
                        Text(
                            stringResource(R.string.title_reviews),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        // 1. existed comments
                        val safeReviews = place.reviews.orEmpty()
                        if (safeReviews.isEmpty()) {
                            Text(
                                stringResource(R.string.no_reviews),
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        } else {
                            safeReviews.forEach { review ->
                                Card(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(review.author, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(stringResource(R.string.rating_star_format, review.rating))
                                        }
                                        Text(review.text, modifier = Modifier.padding(top = 4.dp))
                                    }
                                }
                            }
                        }

                        // 2. new comment
                        var reviewText by remember { mutableStateOf("") }
                        var reviewRating by remember { mutableStateOf(5) }

                        OutlinedTextField(
                            value = reviewText,
                            onValueChange = { reviewText = it },
                            label = { Text(stringResource(R.string.write_review)) },
                            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                        )
                        Text(
                            text = stringResource(R.string.posting_as, currentUserName),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 4.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            InteractiveStarRating(
                                rating = reviewRating,
                                onRatingChange = { newRating -> reviewRating = newRating }
                            )

                            Button(onClick = {
                                if (reviewText.isNotBlank()) {
                                    onSubmitReview(reviewRating, reviewText)
                                    reviewText = ""
                                    showSuccessAnimation = true
                                }
                            }) {
                                Text(stringResource(R.string.btn_submit))
                            }
                        }
                    }
                }
            }
        }
        ThumbUpAnimationOverlay(
            show = showSuccessAnimation,
            onAnimationComplete = { showSuccessAnimation = false }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DetailScreenPreview() {
    val dummyPlace = Place(
        name = "Rush Rhees Library",
        rating = 4.8,
        category = "Class Room",
        photoUrl = null,
        geometry = Geometry(Location(43.128, -77.62)),
    )
    MaterialTheme {
        DetailScreenContent(
            place = dummyPlace,
            currentUserName = "Zhiheng",
            onBackClick = {},
            onSubmitReview = { _, _ -> }
        )
    }
}