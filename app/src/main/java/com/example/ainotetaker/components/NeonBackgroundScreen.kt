package com.example.ainotetaker.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import com.example.ainotetaker.R
import com.example.ainotetaker.utils.AppPreferences

@Composable
fun NeonBackgroundScreen(navController: NavController) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {

        val context = LocalContext.current
        val preferenceManager = remember { AppPreferences(context) }

        // Neon green glow (top right)
//        Box(
//            modifier = Modifier
//                .size(250.dp)
//                .offset(x = 335.dp, y = 0.dp)
//                .graphicsLayer {
//                    alpha = 0.8f
//                    renderEffect = android.graphics.RenderEffect
//                        .createBlurEffect(
//                            100f, 300f,
//                            android.graphics.Shader.TileMode.CLAMP
//                        )
//                        .asComposeRenderEffect() // ✅ convert to Compose RenderEffect
//                }
//                .background(Color(0xFF00BBFF), CircleShape)
//        )

        Image(
            painter = painterResource(id = R.drawable.neon_green),
            contentDescription = null,
            modifier = Modifier.offset(x = 225.dp, y = (-100).dp)
        )

        // Neon blue glow (bottom left)
        Box(
            modifier = Modifier
                .size(300.dp)
                .offset(x = (-100).dp, y = 600.dp)
                .graphicsLayer {
                    alpha = 0.8f
                    renderEffect = android.graphics.RenderEffect
                        .createBlurEffect(
                            250f, 350f,
                            android.graphics.Shader.TileMode.CLAMP
                        )
                        .asComposeRenderEffect() // ✅ convert to Compose RenderEffect
                }
                .background(Color(0x80002BFF), CircleShape)
        )

        val fullText = "Get started with AI Note Taker.\n" + "Create your first note\n" +
                "explore a seamless \n" +
                "note-taking experience."
        var displayedText by remember { mutableStateOf("") }
        var typingFinished by remember { mutableStateOf(false) }

        // Typing animation
        LaunchedEffect(Unit) {
            displayedText = ""
            for (char in fullText) {
                displayedText += char
                delay(50)
            }
            typingFinished = true
        }

        // Wait 2 seconds after typing, then navigate
        LaunchedEffect(typingFinished) {
            if (typingFinished) {
                preferenceManager.onboardingCompleted = true
                delay(1000L)
                navController.navigate("main") {
                    popUpTo("typingTextScreen") { inclusive = true }
                }
            }
        }

        Column(
            modifier = Modifier
                .padding(16.dp)
                .align(Alignment.Center)
        ) {
            Text(text = displayedText, fontSize = 28.sp, color = Color.White)
        }
    }
}

