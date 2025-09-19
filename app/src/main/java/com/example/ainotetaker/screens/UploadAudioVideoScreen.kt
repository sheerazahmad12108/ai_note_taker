package com.example.ainotetaker.screens

import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.ainotetaker.R
import com.example.ainotetaker.components.ToastMessage
import com.example.ainotetaker.utils.UtilsClass.LoadingOverlay
import com.example.ainotetaker.utils.UtilsClass.extractTextsFromMultipleJson
import com.example.ainotetaker.utils.UtilsClass.getFileType
import com.example.ainotetaker.utils.PcmData
import com.example.ainotetaker.utils.SourceType
import com.example.ainotetaker.utils.UtilsClass.addPunctuationMark
import com.example.ainotetaker.utils.UtilsClass.hasInternet
import com.example.ainotetaker.utils.convertPCMToWav
import com.example.ainotetaker.utils.copyUriToFile
import com.example.ainotetaker.utils.decodeAudioFromVideo
import com.example.ainotetaker.utils.decodeAudioToPCMComplete
import com.example.ainotetaker.utils.transcribeWithVosk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import kotlin.coroutines.resume

@Composable
fun UploadAudioVideoScreen(navController: NavController) {

    val context = LocalContext.current
    var text by remember { mutableStateOf("Pick audio/video…") }
    var isConverting by remember { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope() // in Compose

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            // Process in background

            val fileType = getFileType(context, uri)

            isConverting = true
            if(hasInternet(context)){
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val inputFile = copyUriToFile(context, uri)
                        val pcmFile = File(context.cacheDir, "decoded.pcm")
                        val pcmData: PcmData?
                        when (fileType) {
                            "audio" -> {
                                pcmData = decodeAudioToPCMComplete(context, inputFile, pcmFile)
                            }

                            "video" -> {
                                pcmData = decodeAudioFromVideo(context, inputFile, pcmFile)
                            }

                            else -> {
                                toastMessage = context.resources.getString(R.string.unsupported_file_type)
                                isError = true
                                return@launch
                            }
                        }

                        val wavFile = File(context.cacheDir, "decoded.wav")
                        convertPCMToWav(pcmData, wavFile)

                        val result = transcribeWithVosk(context, wavFile)
                        Log.d("SpeechToTextResult: ", result)
                        var finalResult = extractTextsFromMultipleJson(result)
                        Log.d("SpeechToTextFinalResult: ", finalResult)
                        val newResult = addPunctuationMarkSuspending(result)
                        Log.d("SpeechToTextNewResult:", newResult)
                        withContext(Dispatchers.Main) {
                            text = newResult
                        }

                    } catch (e: Exception) {
                        e.printStackTrace()
                        withContext(Dispatchers.Main) {
                            text = "Error: ${e.message}"
                        }
                    } finally {
                        withContext(Dispatchers.Main) {
                            isConverting = false // ✅ hide dialog
                            Log.d("SpeechToText: ", text)
//                        val cleanResult = extractTextsFromMultipleJson(text)
                            val cleanResult = text
                            if (cleanResult.isNotBlank()) {
                                val encoded = URLEncoder.encode(
                                    cleanResult,
                                    StandardCharsets.UTF_8.toString()
                                )
                                navController.navigate("transcript_screen/$encoded/${SourceType.AUDIO_VIDEO.name}")
                            } else {
                                toastMessage = context.resources.getString(R.string.no_text_received)
                                isError = true
                            }
                        }
                    }
                }
            } else {
                toastMessage = context.resources.getString(R.string.no_internet_connection)
                isError = true
            }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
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
                    text = context.resources.getString(R.string.upload_audio_or_video_file),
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
                    .padding(horizontal = 32.dp, vertical = 24.dp),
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
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Spacer(modifier = Modifier.height(48.dp))
                        Image(
                            painter = painterResource(id = R.drawable.upload_file_icon),
                            contentDescription = "",
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = context.resources.getString(R.string.upload_audio_or_video_file),
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = {
                                // Launch file picker for audio/video
//                                launcher.launch("audio/*")   // 🎵 for audio
                                // launcher.launch("video/*")   // 🎬 for video
                                launcher.launch(
                                    arrayOf(
                                        "audio/*",
                                        "video/*"
                                    )
                                )       // 📂 for all files
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(25), // fully rounded
                            modifier = Modifier
                                .wrapContentWidth()
                                .wrapContentHeight()
                        ) {
                            Text(
                                context.resources.getString(R.string.brows),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 0.dp)
                            )
                        }

                    }
                }
            }
        }
    }

    LoadingOverlay(context,isConverting)
    // Show toast if message is not null
    toastMessage?.let { msg ->
        ToastMessage(
            message = msg,
            isError = isError,
            onDismiss = { toastMessage = null }
        )
    }
}

@Preview
@Composable
fun UploadAudioVideoScreenPreview() {
    UploadAudioVideoScreen(navController = NavController(LocalContext.current))
}

suspend fun addPunctuationMarkSuspending(input: String): String =
    suspendCancellableCoroutine { cont ->
        addPunctuationMark(input) { result ->
            cont.resume(result ?: "")
        }
        // Optionally handle cancellation:
        cont.invokeOnCancellation {
            // cleanup if needed
        }
    }

