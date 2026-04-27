package com.zli164.urguide.ui.animations

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp

@Composable
fun InteractiveStarRating(
    rating: Int,
    onRatingChange: (Int) -> Unit,
    maxStars: Int = 5
) {
    // which star
    var starWidth by remember { mutableStateOf(0f) }

    Row(
        modifier = Modifier
            .onGloballyPositioned { coordinates ->
                starWidth = coordinates.size.width.toFloat() / maxStars
            }
            .pointerInput(Unit) {
                // listen to drag gestures
                detectDragGestures { change, _ ->
                    change.consume() // no outside interaction
                    // which star
                    val x = change.position.x
                    val calculatedRating = ((x / starWidth) + 1).toInt()
                        .coerceIn(1, maxStars) // in range of 1-5

                    if (calculatedRating != rating) {
                        onRatingChange(calculatedRating)
                    }
                }
            }
    ) {
        for (i in 1..maxStars) {
            // enlarge the star
            val scale by animateFloatAsState(
                targetValue = if (i <= rating) 1.5f else 1.0f,
                label = "starScale"
            )

            Text(
                text = "⭐",
                modifier = Modifier
                    .padding(4.dp)
                    .clickable { onRatingChange(i) }
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    },
                color = if (i <= rating) Color.Unspecified else Color.Gray
            )
        }
    }
}