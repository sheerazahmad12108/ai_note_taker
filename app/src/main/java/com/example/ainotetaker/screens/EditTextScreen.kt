package com.example.ainotetaker.screens

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.ainotetaker.models.FileHistory
import com.example.ainotetaker.utils.UtilsClass.deleteFile
import com.example.ainotetaker.utils.UtilsClass.saveTextToTranscriptFile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

@Composable
fun EditTextScreen(navController: NavController, fileHistory: FileHistory) {
    val context = LocalContext.current
    var fileText by remember { mutableStateOf("") }
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }

    var textChunks by remember { mutableStateOf(listOf<String>()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var isPaused by remember { mutableStateOf(false) }
    var isSpeaking by remember { mutableStateOf(false) } // <-- new state
    var toastMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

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

    fileText = fileHistory.content


    fun startSpeaking() {
        textChunks = fileText.split(". ", "?", "!")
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
                        contentDescription = "Back",
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = context.resources.getString(R.string.text_edit),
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
                BasicTextField(
                    value = fileText,
                    onValueChange = { fileText = it },
                    textStyle = TextStyle(color = Color.White), // 👈 change text color here
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 12.dp,
                            vertical = 24.dp
                        ) // 👈 internal padding for text
                )
            }

            if (fileHistory.isSummary) {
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
            } else {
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
                        )
                ) {
                    Text(context.resources.getString(R.string.discard), fontSize = 20.sp, modifier = Modifier.padding(vertical = 4.dp))
                }

                Spacer(modifier = Modifier.width(12.dp)) // space between buttons

                // Red Button
                Button(
                    onClick = {
                        CoroutineScope(Dispatchers.IO).launch {
                            deleteFile(fileHistory.path)
                            saveTextToTranscriptFile(
                                fileHistory.name,
                                fileText,
                                fileHistory.sourceType,
                                fileHistory.isSummary
                            )
                            withContext(Dispatchers.Main) {
                                toastMessage = context.resources.getString(R.string.updating_successfully)
                                isError = false
                                delay(1200)
                                navController.popBackStack()
                            }

                        }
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

        // Show toast if message is not null
        toastMessage?.let { msg ->
            ToastMessage(
                message = msg,
                isError = isError,
                onDismiss = { toastMessage = null }
            )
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