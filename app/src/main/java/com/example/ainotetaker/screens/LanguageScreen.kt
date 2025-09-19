package com.example.ainotetaker.screens

import android.app.Activity
import android.view.MotionEvent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.ainotetaker.R
import com.example.ainotetaker.activities.MainActivity
import com.example.ainotetaker.utils.LanguageManager
import com.example.ainotetaker.utils.LanguageManager.restartApp

@Composable
fun LanguageScreen(navController: NavController) {

    val context = LocalContext.current
    val activity = context as? Activity
    var languageCode by remember { mutableStateOf("") }
    var languageCodeSelected by remember { mutableStateOf("") }
    var selectedLanguage by remember { mutableStateOf<LanguageItem?>(null) }

    val languageList = listOf(
        LanguageItem(
            flagResId = R.drawable.english,
            languageName = context.resources.getString(R.string.english),
            onClick = { /* Handle English selection */ }
        ), LanguageItem(
            flagResId = R.drawable.germany,
            languageName = context.resources.getString(R.string.german),
            onClick = { /* Handle English selection */ }
        ), LanguageItem(
            flagResId = R.drawable.saudi_arabia,
            languageName = context.resources.getString(R.string.arabic),
            onClick = { /* Handle English selection */ }
        ), LanguageItem(
            flagResId = R.drawable.pakistan,
            languageName = context.resources.getString(R.string.urdu),
            onClick = { /* Handle English selection */ }
        ), LanguageItem(
            flagResId = R.drawable.china,
            languageName = context.resources.getString(R.string.chinese),
            onClick = { /* Handle English selection */ }
        ), LanguageItem(
            flagResId = R.drawable.russia,
            languageName = context.resources.getString(R.string.russian),
            onClick = { /* Handle English selection */ }
        ), LanguageItem(
            flagResId = R.drawable.india,
            languageName = context.resources.getString(R.string.hindi),
            onClick = { /* Handle English selection */ }
        ))

    languageCode = LanguageManager.getSavedLanguage(context)

    val defaultIndex = when (languageCode) {
        "en" -> languageList.indexOfFirst { it.languageName == context.getString(R.string.english) }
        "de" -> languageList.indexOfFirst { it.languageName == context.getString(R.string.german) }
        "ar" -> languageList.indexOfFirst { it.languageName == context.getString(R.string.arabic) }
        "ur" -> languageList.indexOfFirst { it.languageName == context.getString(R.string.urdu) }
        "zh" -> languageList.indexOfFirst { it.languageName == context.getString(R.string.chinese) }
        "ru" -> languageList.indexOfFirst { it.languageName == context.getString(R.string.russian) }
        "hi" -> languageList.indexOfFirst { it.languageName == context.getString(R.string.hindi) }
        else -> 0
    }

    var selectedIndex by remember { mutableIntStateOf(defaultIndex) }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(onClick = {
                    navController.popBackStack()
                }) {
                    Icon(
                        painter = painterResource(id = R.drawable.back_icon),
                        modifier = Modifier.size(20.dp),
                        tint = Color.White,
                        contentDescription = "Settings",
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = context.resources.getString(R.string.language),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 20.sp,
                    color = Color.White
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x20FFFFFF),  // Semi-transparent white
                                    Color(0x05FFFFFF)   // More transparent white
                                )
                            ),
                        )
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(18.dp) // Optional rounded corners
                        )
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                        .clickable(
                            indication = null,
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }

                        ) {
                            (activity as MainActivity).setLocale(languageCodeSelected)
//                            setLocale(context, languageCodeSelected)
//                            restartApp(activity!!)
                            navController.popBackStack()
                        }
                ) {
                    Text(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        text = context.resources.getString(R.string.save),
                        color = Color.White
                    )
                }

            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2), // 👈 2 columns
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                contentPadding = PaddingValues(8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                items(languageList.size) { items ->
                    LanguageCard(
                        languageList[items],
//                        selected = selectedLanguage?.languageName == languageList[items].languageName,
                        selected = selectedIndex == items,
                        onClick = {
                            selectedIndex = items
                            selectedLanguage = languageList[items] // 👈 update selection
                            when (languageList[items].languageName) {
                                context.resources.getString(R.string.english) -> {
                                    languageCodeSelected = "en"
                                }

                                context.resources.getString(R.string.german) -> {
                                    languageCodeSelected = "de"
                                }

                                context.resources.getString(R.string.arabic) -> {
                                    languageCodeSelected = "ar"
                                }

                                context.resources.getString(R.string.urdu) -> {
                                    languageCodeSelected = "ur"
                                }

                                context.resources.getString(R.string.chinese) -> {
                                    languageCodeSelected = "zh"
                                }

                                context.resources.getString(R.string.russian) -> {
                                    languageCodeSelected = "ru"
                                }

                                context.resources.getString(R.string.hindi) -> {
                                    languageCodeSelected = "hi"
                                }
                            }

                        }
                    )
                }

            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun LanguageCard(
    item: LanguageItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pressed by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        label = "cardScale"
    )

    Box(
        modifier = modifier
            .padding(12.dp)
            .size(width = 140.dp, height = 180.dp)
            .graphicsLayer(
                scaleX = scale,
                scaleY = scale,
                shape = RoundedCornerShape(20.dp),
                clip = true
            )
            .background(
                brush = Brush.verticalGradient( // glass gradient
                    colors = listOf(
                        Color.White.copy(alpha = 0.25f),
                        Color.White.copy(alpha = 0.05f)
                    )
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .border(
                width = if (selected) 3.dp else 0.dp,
                color = if (selected) Color.White.copy(alpha = 0.0f) else Color.White.copy(alpha = 0.0f),
                shape = RoundedCornerShape(20.dp)
            )
            .pointerInteropFilter { motionEvent ->
                when (motionEvent.action) {
                    MotionEvent.ACTION_DOWN -> pressed = true
                    MotionEvent.ACTION_UP -> {
                        pressed = false
                        onClick()
                    }

                    MotionEvent.ACTION_CANCEL -> pressed = false
                }
                true
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = item.flagResId),
                contentDescription = item.languageName,
                modifier = Modifier
                    .size(70.dp)
                    .shadow(
                        elevation = 12.dp,
                        shape = CircleShape,
                        clip = false
                    )
                    .clip(CircleShape)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = item.languageName,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = if (selected) Color.White else Color.White
            )
        }

        // --- ✅ Animated Checkmark Overlay (no align needed) ---
        AnimatedVisibility(
            visible = selected,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut(),
            modifier = Modifier
                .matchParentSize()                 // occupy the whole card area
        ) {
            Box(
                modifier = Modifier
                    .wrapContentSize(Alignment.TopEnd) // position to top-right within that area
                    .padding(8.dp)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.verticalGradient( // glass gradient
                            colors = listOf(
                                Color.White.copy(alpha = 0.25f),
                                Color.White.copy(alpha = 0.05f)
                            )
                        ),
                        shape = RoundedCornerShape(20.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

    }
}

data class LanguageItem(
    val flagResId: Int,
    val languageName: String,
    val onClick: () -> Unit
)

