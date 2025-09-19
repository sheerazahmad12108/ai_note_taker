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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.ainotetaker.R
import com.example.ainotetaker.components.ToastMessage
import com.example.ainotetaker.utils.SourceType
import com.example.ainotetaker.utils.UtilsClass.LoadingOverlay
import com.example.ainotetaker.utils.UtilsClass.extractTextFromUri
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@Composable
fun UploadDocumentScreen(navController: NavController) {

    val context = LocalContext.current
    var extractedText by remember { mutableStateOf("") }
    var isConverting by remember { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    val pickDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            isConverting = true
            extractedText = ""
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    extractedText = try {
                        extractTextFromUri(context, it)
                    } catch (e: Exception) {
                        "Error extracting text: ${e.message}"
                    }
//                    withContext(Dispatchers.Main) { extractedText = text }
                    Log.d("UploadDocumentScreen", "Extracted text: $extractedText")
                } catch (e: Exception) {
                    e.printStackTrace()
                    withContext(Dispatchers.Main) { extractedText = "Error: ${e.message}" }
                } finally {
                    withContext(Dispatchers.Main) {
                        isConverting = false
                        if (extractedText.isNotBlank()) {
                            val encoded = URLEncoder.encode(
                                extractedText,
                                StandardCharsets.UTF_8.toString()
                            )
                            navController.navigate("transcript_screen/$encoded/${SourceType.DOCUMENT.name}")
                        } else {
                            toastMessage = context.resources.getString(R.string.no_text_received)
                            isError = true
                        }
                    }
                }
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
                    text = context.resources.getString(R.string.upload_document),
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
                            text = context.resources.getString(R.string.upload_document),
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = {
                                pickDocLauncher.launch("*/*")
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