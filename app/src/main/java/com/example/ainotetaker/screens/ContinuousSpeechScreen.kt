package com.example.ainotetaker.screens

import android.Manifest
import android.content.pm.PackageManager
import android.speech.SpeechRecognizer
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.ainotetaker.R
import com.example.ainotetaker.components.SoundWaveButton
import com.example.ainotetaker.components.SoundWaveButtonStop
import com.example.ainotetaker.components.ToastMessage
import com.example.ainotetaker.speech.startContinuousListening
import com.example.ainotetaker.utils.SourceType
import com.example.ainotetaker.utils.UtilsClass.LoadingOverlay
import com.example.ainotetaker.utils.UtilsClass.formatTime
import com.example.ainotetaker.utils.UtilsClass.generateMoM
import com.example.ainotetaker.utils.UtilsClass.hasInternet
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@Composable
fun ContinuousSpeechScreen(navController: NavController, isMoM: Boolean) {
    val context = LocalContext.current
    var textTyped by remember { mutableStateOf("") } // 👈 state to hold text
    var finalText by remember { mutableStateOf("") }
    var partialText by remember { mutableStateOf("") }
    var listening by remember { mutableStateOf(false) }
    var paused by remember { mutableStateOf(false) }
    var stopped by remember { mutableStateOf(false) }
    var speechRecognizer: SpeechRecognizer? by remember { mutableStateOf(null) }
    var timerJob by remember { mutableStateOf<Job?>(null) }
    var timerValue by remember { mutableIntStateOf(0) }
    var isTimerRunning by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    var toastMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }
    var hasFinalResult by remember { mutableStateOf(false) }
    var isConverting by remember { mutableStateOf(false) }

    fun toggleTimer() {
        isTimerRunning = !isTimerRunning

        if (isTimerRunning) {
            timerJob = coroutineScope.launch {
                while (isActive) {  // Check coroutine's active state
                    delay(1000L)
                    if (!isTimerRunning) break // Immediate check
                    timerValue++
                }
            }
        } else {
            timerJob?.cancel() // Cancel immediately
        }
    }

    // Permission launcher
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            if (granted) {
//                recordedUri = recorder.startRecording()
//                isRecording = true

                speechRecognizer = startContinuousListening(
                    context,
                    onResult = {
                        finalText += " $it"
                        CoroutineScope(Dispatchers.Main).launch {
                            hasFinalResult = true  // 👈 now safely updates Compose state
                        }

                    },
                    onPartial = {
                        partialText = it
                        CoroutineScope(Dispatchers.Main).launch {
                            hasFinalResult = true  // 👈 now safely updates Compose state
                        }
                    }
                )
            }
        }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {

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
                text = context.resources.getString(R.string.speech_to_text),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                fontSize = 20.sp,
                color = Color.White
            )

        }

        // Show transcript (final + partial)
        Column(modifier = Modifier
            .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center) {
            textTyped = buildString {
                append(finalText)
                if (partialText.isNotBlank()) append(" $partialText")
            }

//        Text(
//            text = buildString {
//                append(finalText)
//                if (partialText.isNotBlank()) append(" $partialText")
//            },
//            style = MaterialTheme.typography.bodyLarge,
//            color = Color.White
//        )

//        Button(
//            onClick = {
//                if (!listening) {
//                    speechRecognizer = startContinuousListening(
//                        context,
//                        onResult = { result ->
//                            // append last partial properly
//                            finalText += " $result"
//                            partialText = "" // reset partial after saving
//                        },
//                        onPartial = { partial ->
//                            partialText = partial
//                        }
//                    )
//                } else {
//                    speechRecognizer?.destroy()
//                    speechRecognizer = null
//                }
//                listening = !listening
//            }
//        ) {
//            Text(if (listening) "🛑 Stop Listening" else "🎤 Start Listening")
//        }

            if (!listening) {
                Image(
                    painter = painterResource(id = R.drawable.voice_record_icon),
                    contentDescription = "",
                    alignment = Alignment.Center,
                    modifier = Modifier
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) {
                            listening = true
                            toggleTimer()
                            if (ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                            ) {
                                speechRecognizer = startContinuousListening(
                                    context,
                                    onResult = { result ->
                                        // append last partial properly
                                        finalText += " $result"
                                        partialText = "" // reset partial after saving
                                        CoroutineScope(Dispatchers.Main).launch {
                                            hasFinalResult =
                                                true  // 👈 now safely updates Compose state
                                        }
                                    },
                                    onPartial = { partial ->
                                        partialText = partial
                                    }
                                )
                            } else {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        })

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text =context.resources.getString(R.string.tap_to_start_voice_recording),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.LightGray,
                    fontSize = 20.sp
                )
            } else {

                // Timer display
                Text(
//                            text = "Timer: ${timerValue}s",
                    text = formatTime(timerValue),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (paused || stopped) {
                    SoundWaveButtonStop()
                } else {
                    SoundWaveButton()
                }

                Spacer(modifier = Modifier.height(24.dp))

                AnimatedContent(
                    targetState = stopped,
                    label = ""
                ) { stoppedState ->
                    if (!stoppedState) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {

                            Image(
                                painter = painterResource(id = R.drawable.restart_sound_icon),
                                contentDescription = "",
                                modifier = Modifier.clickable {
                                    finalText = ""
                                    partialText = ""
                                    timerValue = 0
                                    isTimerRunning = false
                                    stopped = false
                                    listening = false
                                    speechRecognizer?.destroy()
                                    speechRecognizer = null
                                }
                            )

                            Image(
                                painter = painterResource(id = if (paused) R.drawable.play_sound_icon else R.drawable.pause_sound_icon),
                                contentDescription = "",
                                modifier = Modifier.clickable {
                                    toggleTimer()
                                    if (!paused) {
                                        speechRecognizer?.destroy()
                                        speechRecognizer = null
                                    } else {
                                        speechRecognizer = startContinuousListening(
                                            context,
                                            onResult = { result ->
                                                // append last partial properly
                                                finalText += " $result"
                                                partialText = "" // reset partial after saving
                                                CoroutineScope(Dispatchers.Main).launch {
                                                    hasFinalResult =
                                                        true  // 👈 now safely updates Compose state
                                                }
                                            },
                                            onPartial = { partial ->
                                                partialText = partial
                                            }
                                        )
                                    }
                                    paused = !paused
                                }
                            )

                            Image(
                                painter = painterResource(id = R.drawable.stop_sound_icon),
                                contentDescription = "",
                                modifier = Modifier
                                    .graphicsLayer(alpha = if (hasFinalResult) 1f else 0.5f) // dim if disabled,
                                    .clickable(
                                        enabled = hasFinalResult, // 👈 only clickable if final result exists
                                    ) {

                                        hasFinalResult = false // reset for next session
                                        stopped = true
                                        isTimerRunning = false
                                        speechRecognizer?.destroy()
                                        speechRecognizer = null
                                        Log.d("SpeechToText: ", "$finalText $partialText")
                                        Log.d("SpeechToTextFinal: ", finalText)
                                        Log.d("SpeechToTextPartial: ", partialText)
//                                listening = false

                                    }

                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.height(10.dp))

//                                 Gray Button
                        Button(
                            onClick = {
                                if (textTyped.isNotBlank()) {
                                    if (isMoM) {
                                        if(!hasInternet(context)){
                                            toastMessage = context.resources.getString(R.string.no_internet_connection)
                                            isError = true
                                        } else {
                                            isConverting = true
                                            generateMoM(textTyped) {
                                                isConverting = false
                                                CoroutineScope(Dispatchers.Main).launch {
                                                    val encoded = URLEncoder.encode(
//                                "The rapid advancement of artificial intelligence has transformed various industries, from healthcare to finance. Machine learning algorithms can now diagnose diseases with remarkable accuracy, while natural language processing enables seamless communication between humans and computers. However, ethical concerns regarding data privacy and job displacement continue to be important discussion points among policymakers and technologists.",
                                                        it.toString(),
                                                        StandardCharsets.UTF_8.toString()
                                                    )
                                                    navController.navigate("transcript_screen/$encoded/${SourceType.MOM.name}")
                                                }
                                            }
                                        }
                                    } else {
                                        val encoded = URLEncoder.encode(
////                                "The rapid advancement of artificial intelligence has transformed various industries, from healthcare to finance. Machine learning algorithms can now diagnose diseases with remarkable accuracy, while natural language processing enables seamless communication between humans and computers. However, ethical concerns regarding data privacy and job displacement continue to be important discussion points among policymakers and technologists.",
                                            textTyped,
                                            StandardCharsets.UTF_8.toString()
                                        )
                                        navController.navigate("transcript_screen/$encoded/${SourceType.VOICE.name}")
                                    }
//
                                } else {
                                    toastMessage = context.resources.getString(R.string.no_text_found)
                                    isError = true
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(50), // fully rounded
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .padding(horizontal = 16.dp)
                        ) {
                            Text(context.resources.getString(R.string.convert), modifier = Modifier.padding(vertical = 4.dp))
                        }
                    }
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            speechRecognizer?.destroy()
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

    LoadingOverlay(context,isConverting)

}

