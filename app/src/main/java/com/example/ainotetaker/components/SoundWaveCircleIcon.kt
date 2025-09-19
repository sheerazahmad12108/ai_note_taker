package com.example.ainotetaker.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex

@Composable
fun SoundWaveButton() {
    val infiniteTransition = rememberInfiniteTransition()

    val animatedHeights = List(9) { index ->
        infiniteTransition.animateFloat(
            initialValue = 12f,
            targetValue = 72f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 800,
                    delayMillis = index * 100,
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Reverse
            )
        )
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(190.dp)
            .background(Color(0xFF090C19), shape = CircleShape)
            .clickable { /* Handle click */ }) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(160.dp)
                .zIndex(1f)
                .background(Color(0xFF072A53), shape = CircleShape)
                .clickable { /* Handle click */ }
        ) {
            Canvas(modifier = Modifier.size(130.dp)) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                val centerX = canvasWidth / 2
                val centerY = canvasHeight / 2

                // Draw dark circle background
                drawCircle(
                    color = Color(0xFFFFFFFF), // Dark blue like image
                    radius = size.minDimension / 2
                )

                val barCount = animatedHeights.size
                val barWidth = 4.dp.toPx()
                val spacing = 8.dp.toPx()

                val startX = centerX - (barCount / 2f) * spacing + spacing / 2

                // Draw sound wave bars
                for (i in 0 until barCount) {
                    val height = animatedHeights[i].value
                    val x = startX + i * spacing

                    drawLine(
                        color = Color.Black,
                        start = Offset(x, centerY - height / 2),
                        end = Offset(x, centerY + height / 2),
                        strokeWidth = barWidth,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

@Composable
fun SoundWaveButtonStop() {
    val infiniteTransition = rememberInfiniteTransition()

    val animatedHeights = List(9) { index ->
        infiniteTransition.animateFloat(
            initialValue = 12f,
            targetValue = 12f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 800,
                    delayMillis = index * 100,
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Reverse
            )
        )
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(190.dp)
            .background(Color(0xFF090C19), shape = CircleShape)
            .clickable { /* Handle click */ }) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(160.dp)
                .zIndex(1f)
                .background(Color(0xFF072A53), shape = CircleShape)
                .clickable { /* Handle click */ }
        ) {
            Canvas(modifier = Modifier.size(130.dp)) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                val centerX = canvasWidth / 2
                val centerY = canvasHeight / 2

                // Draw dark circle background
                drawCircle(
                    color = Color(0xFFFFFFFF), // Dark blue like image
                    radius = size.minDimension / 2
                )

                val barCount = animatedHeights.size
                val barWidth = 4.dp.toPx()
                val spacing = 8.dp.toPx()

                val startX = centerX - (barCount / 2f) * spacing + spacing / 2

                // Draw sound wave bars
                for (i in 0 until barCount) {
                    val height = animatedHeights[i].value
                    val x = startX + i * spacing

                    drawLine(
                        color = Color.Black,
                        start = Offset(x, centerY - height / 2),
                        end = Offset(x, centerY + height / 2),
                        strokeWidth = barWidth,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}


