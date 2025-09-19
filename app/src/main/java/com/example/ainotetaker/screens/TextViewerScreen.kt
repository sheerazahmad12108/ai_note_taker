package com.example.ainotetaker.screens

import android.net.Uri
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.ainotetaker.R
import com.example.ainotetaker.utils.UtilsClass.addPunctuationMark
import com.example.ainotetaker.utils.UtilsClass.splitTextForTTS
import java.io.File
import java.util.Locale

@Composable
fun TextViewerScreen(navController: NavController, filePath: String) {
    val context = LocalContext.current
    var fileText by remember { mutableStateOf("") }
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

    LaunchedEffect(filePath) {
        val file = File(Uri.decode(filePath))
        fileText = if (file.exists()) {
            file.readText()
        } else {
            context.resources.getString(R.string.file_not_found)
        }
//        addPunctuationMark(tempText){
//            fileText = it ?: ""
//
//        }
    }

    fun startSpeaking() {
        val rawChunks = fileText.split(". ", "?", "!")
        val tempChunks = rawChunks
            .flatMap { part ->
                if (part.length <= 2000) listOf(part.trim())
                else splitTextForTTS(part)
            }
            .filter { it.isNotBlank() }

        textChunks = tempChunks.ifEmpty { listOf(fileText) }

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
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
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
                    text = context.resources.getString(R.string.text_viewer),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 20.sp,
                    color = Color.White
                )

            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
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
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 4.dp)
                        .verticalScroll(rememberScrollState()) // 👈 enables scrolling
                ){
                    Text(
                        text = fileText,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 12.dp,
                                vertical = 24.dp
                            ),
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 20.sp,
                        textAlign = TextAlign.Start,
                        color = Color.White
                        // 👈 internal padding for text
                    )
                }
            }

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
                        },
                )
            }
        }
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
