package com.example.ainotetaker.screens

import android.app.Activity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.request.ImageRequest
import coil.size.Size
import com.example.ainotetaker.R
import com.example.ainotetaker.ui.theme.buttonColorPositive
import com.example.ainotetaker.utils.AppOpenAdManager
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController) {

    val context = LocalContext.current
    val activity = context as? Activity

    // Animation setup
    val scale = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFC8E5F8), // top color
                        Color(0xFFFFFFFF)  // bottom color
                    )
                )
            )
    ) {
        // 1- Centered Image
        Image(
            painter = painterResource(id = R.drawable.splash),
            contentDescription = "App Logo",
            modifier = Modifier
                .size(350.dp)
                .align(Alignment.Center) // 👈 Center of screen
        )

        Image(
            painter = painterResource(id = R.drawable.splash_icon), // or your logo
            contentDescription = "App Logo",
            modifier = Modifier
                .size(70.dp)
                .padding(top = 10.dp)
                .align(Alignment.Center) // 👈 Center of screen
                .graphicsLayer(scaleX = scale.value, scaleY = scale.value)
        )

        // 2- Progress bar at bottom with padding
        Row(modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = 50.dp)) {
            AnimatedDeterminateProgress {
                if (activity != null) {
                    AppOpenAdManager.showAdIfAvailable(activity) {
                        navController.navigate("permission") {
                            popUpTo("splash") { inclusive = true }
                        }
                    }
                } else {
                    navController.navigate("permission") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            }
        }
    }

}

@Composable
fun GifImage() {
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(R.drawable.splash_moving) // Can also use URL string
            .decoderFactory(GifDecoder.Factory())
            .size(Size.ORIGINAL) // Keep original size
            .build(),
        contentDescription = null,
        modifier = Modifier.fillMaxWidth()
    )
}

@Preview
@Composable
fun SplashScreenPreview() {

    SplashScreen(navController = NavController(LocalContext.current))
}

@Composable
fun AnimatedDeterminateProgress(
    onComplete: () -> Unit = {}
) {
    var progress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        while (progress < 1f) {
            progress += 0.01f
            delay(30) // Adjust speed here
        }
        onComplete() // Callback when progress reaches 100%
    }

    LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .height(8.dp),
        color = buttonColorPositive,
        trackColor = Color.LightGray.copy(alpha = 0.3f)
    )
}