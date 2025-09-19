package com.example.ainotetaker.screens

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.ainotetaker.R
import com.example.ainotetaker.components.ToastMessage
import com.example.ainotetaker.screens.bottomNavScreens.TextWithSettingsRow
import com.example.ainotetaker.utils.SourceType
import com.example.ainotetaker.utils.UtilsClass.CustomPopup
import com.example.ainotetaker.utils.UtilsClass.LoadingDots
import com.example.ainotetaker.utils.UtilsClass.hasInternet
import com.example.ainotetaker.utils.UtilsClass.summarizeText
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.util.Locale

@Composable
fun TranscriptScreen(navController: NavController, textPassed: String?, sourceType: SourceType) {

    val context = LocalContext.current
    var summarize by remember { mutableStateOf(false) }
    var generatedText by remember { mutableStateOf("") }
    var generatedSummary by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }
    val isSaving by remember { mutableStateOf(false) }
//    var tts: TextToSpeech? by remember { mutableStateOf(null) }
//    // Initialize TTS
//    LaunchedEffect(Unit) {
//        tts = TextToSpeech(context) { status ->
//            if (status == TextToSpeech.SUCCESS) {
//                tts?.language = Locale.getDefault()
//            }
//        }
//    }

    var tts by remember { mutableStateOf<TextToSpeech?>(null) }

    var textChunks by remember { mutableStateOf(listOf<String>()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var isPaused by remember { mutableStateOf(false) }
    var isSpeaking by remember { mutableStateOf(false) } // <-- new state

    // Initialize TTS
    DisposableEffect(Unit) {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onDone(utteranceId: String?) {
                        // continue only if not paused
                        if (!isPaused) {
                            currentIndex++
                            if (currentIndex < textChunks.size) {
                                speakNext(tts, textChunks, currentIndex)
                            }
                        }
                    }

                    override fun onError(utteranceId: String?) {}
                })
            }
        }

        onDispose {
            tts?.stop()
            tts?.shutdown()
        }
    }

    fun startSpeaking() {
        textChunks = generatedText.split(". ", "?", "!")
        currentIndex = 0
        isPaused = false
        isSpeaking = true
        speakNext(tts, textChunks, currentIndex)
    }

    fun pauseSpeaking() {
        isPaused = true
        tts?.stop()
    }

    fun resumeSpeaking() {
        if (isPaused) {
            isPaused = false
            speakNext(tts, textChunks, currentIndex)
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TextWithSettingsRow(text = context.resources.getString(R.string.transcript), navController = navController, isShow = false)

            val safeInput = textPassed?.replace(Regex("%(?![0-9a-fA-F]{2})"), "%25")
            val decoded = try{
                safeInput?.let {
                    URLDecoder.decode(it, StandardCharsets.UTF_8.toString())
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            var text by remember { mutableStateOf("") }
            text = (decoded ?: context.resources.getString(R.string.no_text_received)).toString()
            generatedText = (decoded ?: context.resources.getString(R.string.no_text_received)).toString()
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(275.dp)
//                    .weight(1.5f)
                    .padding(horizontal = 12.dp, vertical = 0.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Transparent
                ),
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.linearGradient( // 👈 Gradient here
                        colors = listOf(
                            Color.White.copy(alpha = 0.5f),
                            Color.White.copy(alpha = 0.1f)
                        )
                    )
                )
            ) {
                BasicTextField(
                    value = text,
                    onValueChange = { text = it },
                    textStyle = TextStyle(color = Color.White), // 👈 change text color here
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 12.dp,
                            vertical = 24.dp
                        ) // 👈 internal padding for text
                )
            }

            AnimatedContent(
                targetState = summarize,
                label = ""
            ) { summarizeState ->
                if (!summarizeState) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = if (!isSpeaking || isPaused) R.drawable.play_sound_icon else R.drawable.pause_sound_icon),
                            contentDescription = "",
                            modifier = Modifier
                                .size(24.dp)
                                .clickable {
                                    when {
                                        !isSpeaking -> {
                                            // First time start
                                            startSpeaking()
                                            isSpeaking = true
                                            isPaused = false
                                        }

                                        isPaused -> {
                                            // Resume
                                            resumeSpeaking()
                                            isPaused = false
                                        }

                                        else -> {
                                            // Pause
                                            pauseSpeaking()
                                            isPaused = true
                                        }
                                    }
//                                    tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
                                },
                        )

                        Spacer(modifier = Modifier.weight(1f))

                        Button(
                            onClick = {
                                if (!hasInternet(context)) {
                                    // Show custom "no internet" AI message
                                    toastMessage = "No Internet Connection"
                                    isError = true
                                } else {
                                    isLoading = true
                                    summarize = !summarize
                                    summarizeText(text) {
                                        generatedSummary = it.toString()
                                        Log.d("Summary For Test:", it.toString())
                                        isLoading = false
//                                    text = it.toString()
                                    }
                                }

                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Yellow,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(25), // fully rounded
                            modifier = Modifier.wrapContentWidth()
                        ) {
                            Text(
                                "Summarize",
                                fontSize = 16.sp
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight() // 👈 important
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = if (!isSpeaking || isPaused) R.drawable.play_sound_icon else R.drawable.pause_sound_icon),
                                contentDescription = "",
                                modifier = Modifier
                                    .size(24.dp)
                                    .clickable {
//                                        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
                                        when {
                                            !isSpeaking -> {
                                                // First time start
                                                startSpeaking()
                                                isSpeaking = true
                                                isPaused = false
                                            }

                                            isPaused -> {
                                                // Resume
                                                resumeSpeaking()
                                                isPaused = false
                                            }

                                            else -> {
                                                // Pause
                                                pauseSpeaking()
                                                isPaused = true
                                            }
                                        }
                                    },
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = context.resources.getString(R.string.summary),
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.titleMedium,
                                fontSize = 20.sp,
                                color = Color.White
                            )

                            Spacer(modifier = Modifier.weight(1f))

                            Button(
                                onClick = {
                                    summarize = !summarize
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.Red,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(25), // fully rounded
                                modifier = Modifier.wrapContentWidth()
                            ) {
                                Text(
                                    context.resources.getString(R.string.clear),
                                    fontSize = 14.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
//                                .wrapContentHeight() // 👈 replaces weight
                                .padding(horizontal = 12.dp, vertical = 0.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.Transparent
                            ),
                            border = BorderStroke(
                                width = 1.dp,
                                brush = Brush.linearGradient( // 👈 Gradient here
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.5f),
                                        Color.White.copy(alpha = 0.1f)
                                    )
                                )
                            )
                        ) {
                            if (isLoading) {
                                LoadingDots()
                            } else {
                                BasicTextField(
                                    value = generatedSummary,
                                    onValueChange = { generatedSummary = it },
                                    textStyle = TextStyle(color = Color.White), // 👈 change text color here
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            horizontal = 12.dp,
                                            vertical = 24.dp
                                        ) // 👈 internal padding for text
                                )
                            }
                        }
                    }
                }
            }


            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Gray Button
                Button(
                    onClick = {
                        navController.popBackStack()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation( // 👈 here
                        defaultElevation = 8.dp,
                        pressedElevation = 12.dp,
                        focusedElevation = 8.dp,
                        hoveredElevation = 10.dp
                    ),
                    shape = RoundedCornerShape(50), // fully rounded
                    modifier = Modifier
                        .weight(1f)
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient( // 👈 Gradient here
                                colors = listOf(
                                    Color.White.copy(alpha = 0.5f),
                                    Color.White.copy(alpha = 0.1f)
                                )
                            ),
                            shape = RoundedCornerShape(50) // must match button shape
                        ),
                    enabled = !isSaving // disable while saving
                ) {
                    Text(context.resources.getString(R.string.discard), fontSize = 20.sp, modifier = Modifier.padding(vertical = 4.dp))
                }

                Spacer(modifier = Modifier.width(12.dp)) // space between buttons

                // Red Button
                Button(
                    onClick = {
                        showDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(50), // fully rounded
                    modifier = Modifier.weight(1f)
                ) {
                    Text(context.resources.getString(R.string.save), fontSize = 20.sp, modifier = Modifier.padding(vertical = 4.dp))
                }
            }
        }
    }

    if (showDialog) {
        CustomPopup(
            onDismiss = { showDialog = false },
            context,
            generatedText, generatedSummary, navController,summarize, sourceType

        )
    }

//    / Show toast if message is not null
    toastMessage?.let { msg ->
        ToastMessage(
            message = msg,
            isError = isError,
            onDismiss = { toastMessage = null }
        )
    }
}

private fun speakNext(
    tts: TextToSpeech?,
    chunks: List<String>,
    index: Int
) {
    if (tts != null && index < chunks.size) {
        val params = Bundle()
        val utteranceId = index.toString()
        tts.speak(chunks[index], TextToSpeech.QUEUE_FLUSH, params, utteranceId)
    }
}











