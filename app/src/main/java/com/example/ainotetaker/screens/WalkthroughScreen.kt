package com.example.ainotetaker.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import com.example.ainotetaker.R
import com.example.ainotetaker.ui.theme.buttonColorPositive
import kotlinx.coroutines.launch

data class WalkthroughPage(
    val imageRes: Int,
    val title: String,
    val description: String
)

@Composable
fun WalkthroughScreen(
    pages: List<WalkthroughPage>,
    onFinish: () -> Unit
) {

//    SetStatusBarColor(walkthroughScreenBackground, darkIcons = true)

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFC8E5F8), // Top color
                        Color(0xFFFFFFFF)  // Bottom color
                    )
                )
            )
            .padding(16.dp)
            .statusBarsPadding() // adds safe padding if needed
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                val item = pages[page]
                Column(
                    modifier = Modifier.fillMaxSize(),
//                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Image - 60% of height
                    Image(
                        painter = painterResource(id = item.imageRes),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.6f)
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    // Title
                    Text(
                        text = item.title,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Start,
                        color = Color.Black,
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Description
                    Text(
                        text = item.description,
                        fontSize = 16.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Start,
                        modifier = Modifier
                            .padding(horizontal = 24.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Button
                    Button(
                        onClick = {
                            if (page < pages.lastIndex) {
                                scope.launch { pagerState.animateScrollToPage(page + 1) }
                            } else {
                                onFinish()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = buttonColorPositive, // from Color.kt
                            contentColor = Color.White      // text/icon color
                        ),
                        shape = RoundedCornerShape(
                            topStart = 28.dp,
                            topEnd = 28.dp,
                            bottomEnd = 28.dp,
                            bottomStart = 28.dp
                        ),
                        modifier = Modifier
                            .width(320.dp)
                            .height(55.dp)
                            .align(Alignment.CenterHorizontally)
                    ) {
                        Text(text = if (page < pages.lastIndex) "Continue" else "Get Started")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Page Indicator
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                repeat(pages.size) { index ->
                    val selected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(4.dp)
                            .size(if (selected) 10.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (selected) Color.Black else Color.Gray)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WalkthroughPreview() {
    val pages = listOf(
        WalkthroughPage(
            imageRes = R.drawable.splash_1,
            title = "Welcome to Smart Noter",
            description = "Never Take note again. Get Automated Summaries."
        ),
        WalkthroughPage(
            imageRes = android.R.drawable.ic_menu_camera,
            title = "Record & Transcriber instantly",
            description = "Accurate transcriptions with time stamps and speaker identification"
        ),
        WalkthroughPage(
            imageRes = android.R.drawable.ic_menu_compass,
            title = "AI Chat with Your Notes",
            description = "Ask anything, get instant answer from your transcripts with AI-Powered chat"
        )
    )
    WalkthroughScreen(pages = pages, onFinish = { })
}
