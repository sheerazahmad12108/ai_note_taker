package com.example.ainotetaker.utils

import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Environment
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import com.example.ainotetaker.R
import com.example.ainotetaker.ai.GroqService.sendMessage
import com.example.ainotetaker.models.FileHistory
import com.google.gson.Gson
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.apache.poi.xwpf.usermodel.XWPFDocument
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object UtilsClass {
    fun formatTimestamp(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    fun formatTime(totalSeconds: Int): String {
        return if (totalSeconds < 60) {
            "00:${totalSeconds}"
        } else {
            val minutes = totalSeconds / 60
            val remainingSeconds = totalSeconds % 60
            if (minutes < 10) {
                "0${minutes}:${remainingSeconds}"
            } else {
                "${minutes}:${remainingSeconds}"
            }
        }
    }

    fun getTranscriptHistory(): List<FileHistory> {
        val docsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
        val parentFolder = File(docsDir, "MyTranscriptNotes")

        val historyList = mutableListOf<FileHistory>()

        // Check both categories: original + summary
        listOf("original", "summary").forEach { category ->
            val categoryFolder = File(parentFolder, category)
            if (categoryFolder.exists() && categoryFolder.isDirectory) {
                categoryFolder.listFiles()?.forEach { subFolder ->
                    if (subFolder.isDirectory) {
                        val sourceType = when (subFolder.name) {
                            "Voice" -> SourceType.VOICE
                            "AudioVideo" -> SourceType.AUDIO_VIDEO
                            "Document" -> SourceType.DOCUMENT
                            "MoM" -> SourceType.MOM
                            else -> SourceType.VOICE // fallback
                        }

                        subFolder.listFiles()?.forEach { file ->
                            if (file.isFile && file.extension == "txt") {
                                val content = file.readText()
                                historyList.add(
                                    FileHistory(
                                        name = file.nameWithoutExtension,
                                        dateCreated = file.lastModified(),
                                        path = file.absolutePath,
                                        content = content,
                                        sourceType = sourceType,
                                        isSummary = (category == "summary") // ✅ mark correctly
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        return historyList
    }

    fun shareTranscriptFile(context: Context, file: File) {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider", // 👈 authority must match manifest
            file
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(shareIntent, "Share Transcript"))
    }

    fun deleteFile(path: String) {
        try {
            val file = File(path)
            if (file.exists()) {
                file.delete()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @Composable
    fun LoadingDots() {
        var dotCount by remember { mutableIntStateOf(0) }

        // Animate dot count every 500ms
        LaunchedEffect(Unit) {
            while (true) {
                dotCount = (dotCount + 1) % 4
                delay(500)
            }
        }

        Text(
            text = "Thinking" + ".".repeat(dotCount),
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 12.dp,
                    vertical = 24.dp
                ) // 👈 internal padding for text
        )
    }

    fun summarizeText(text: String, callback: (String?) -> Unit) {
//    Please provide a clear and concise summary of the following text:

        val prompt = """
        Please provide a clear and concise summary of the following text in 2-3 lines:
        
        $text
    """.trimIndent()

        sendMessage(prompt, callback)
    }

    fun generateMoM(text: String, callback: (String?) -> Unit) {
//    Please provide a clear and concise summary of the following text:

        val prompt = """
        You are an assistant that converts meeting transcripts into structured Minutes of Meeting and also add today's date and time as header and suitable heading as agenda of meeting according to text provided:
        
        $text
    """.trimIndent()

        sendMessage(prompt, callback)
    }

    fun addPunctuationMark(text: String, callback: (String?) -> Unit) {
//    Please provide a clear and concise summary of the following text:

        val prompt = """
        Please add proper punctuation mark in text provided according to your own intelligence and please don't add your header line:
        
        $text
    """.trimIndent()

        sendMessage(prompt, callback)
    }

    fun splitTextForTTS(text: String, maxLength: Int = 4000): List<String> {
        if (text.length <= maxLength) return listOf(text)
        val chunks = mutableListOf<String>()
        var start = 0
        while (start < text.length) {
            // Determine end index for this chunk
            var end = (start + maxLength).coerceAtMost(text.length)
            // Try to break at the last whitespace to avoid cutting words
            if (end < text.length) {
                val lastSpace = text.lastIndexOf(' ', end)
                if (lastSpace > start) {
                    end = lastSpace
                }
            }
            chunks.add(text.substring(start, end).trim())
            start = end
        }
        return chunks
    }

    fun saveTextToTranscriptFile(
        fileName: String,
        content: String,
        sourceType: SourceType,
        isSummary: Boolean
    ): File {
        val docsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
        val parentFolder = File(docsDir, "MyTranscriptNotes")

        // ✅ First level: original or summary
        val mainFolderName = if (isSummary) "summary" else "original"
        val mainFolder = File(parentFolder, mainFolderName)

        // 👇 create subfolder based on source type
        val subFolderName = when (sourceType) {
            SourceType.VOICE -> "Voice"
            SourceType.AUDIO_VIDEO -> "AudioVideo"
            SourceType.DOCUMENT -> "Document"
            SourceType.MOM -> "MoM"
        }

        val targetFolder = File(mainFolder, subFolderName)

        if (!targetFolder.exists()) {
            targetFolder.mkdirs()
        }

//        val file : File = if(isSummary){
//            File(targetFolder, fileName +"_summary.txt")
//        } else {
//            File(targetFolder, "$fileName.txt")
//        }

        val file = File(targetFolder, "$fileName.txt")
        file.writeText(content)

        return file
    }

    @Composable
    fun CustomPopup(
        onDismiss: () -> Unit,
        context: Context,
        generatedText: String,
        summarizedText: String = "",
        navController: NavController,
        summaryEnable: Boolean,
        source: SourceType
    ) {
        var text by remember { mutableStateOf("") }
        var error by remember { mutableStateOf(false) } // track error state
        var isSaving by remember { mutableStateOf(false) }

        Dialog(
            onDismissRequest = { onDismiss() }, properties = DialogProperties(
                usePlatformDefaultWidth = false // allows full width
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp) // 16dp space on both sides
            ) {
                Card(
                    shape = RoundedCornerShape(16.dp), // rounded corners
                    colors = CardDefaults.cardColors(containerColor = Color.White), // white bg
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .padding(start = 16.dp, end = 16.dp, top = 24.dp)
                    ) {
                        // Heading aligned to right
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Text(
                                context.resources.getString(R.string.file_name),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Outline TextField
                        OutlinedTextField(
                            value = text,
                            onValueChange = {
                                text = it
                                error = false
                            },
                            placeholder = { Text(context.resources.getString(R.string.enter_text)) },
                            shape = RoundedCornerShape(12.dp), // rounded corners
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = Color.LightGray,
                                focusedBorderColor = if (error) Color.Red else MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            isError = error
                        )

                        if (error) {
                            Text(
                                text = context.resources.getString(R.string.text_can_not_be_empty),
                                color = Color.Red,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 24.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            // Gray Button
                            Button(
                                onClick = {
                                    onDismiss()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color.LightGray
                                ),
                                shape = RoundedCornerShape(50), // fully rounded
                                modifier = Modifier
                                    .weight(1f)
                            ) {
                                Text(
                                    context.resources.getString(R.string.cancel),
                                    fontSize = 20.sp,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp)) // space between buttons

                            // Red Button
                            Button(
                                onClick = {
                                    if (text.isNotBlank()) {
//                                    onSave(text) // ✅ Only save if not blank
                                        onDismiss()
                                        isSaving = true
                                        CoroutineScope(Dispatchers.IO).launch {
                                            if (summaryEnable) {
                                                saveTextToTranscriptFile(
                                                    text,
                                                    generatedText,
                                                    source, false
                                                )
                                                saveTextToTranscriptFile(
                                                    text,
                                                    summarizedText,
                                                    source, true
                                                )
                                            } else {
                                                saveTextToTranscriptFile(
                                                    text,
                                                    generatedText,
                                                    source, false
                                                )
                                            }
                                            withContext(Dispatchers.Main) {
                                                isSaving = false
                                                Toast.makeText(
                                                    context,
                                                    context.resources.getString(R.string.saved),
                                                    Toast.LENGTH_SHORT
                                                )
                                                    .show()
                                                delay(1200)
                                                navController.navigate(Screen.Home.route)
                                            }

                                        }
                                    } else {
                                        error = true  // show error
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF021443),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(50), // fully rounded
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    context.resources.getString(R.string.save),
                                    fontSize = 20.sp,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                // Loader dialog overlay
                if (isSaving) {
                    Dialog(onDismissRequest = { }) {
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
            }
        }
    }

    // Navigate with FileHistory
    fun NavController.navigateToEditText(fileHistory: FileHistory) {
        val json = Gson().toJson(fileHistory)
        val encodedJson = URLEncoder.encode(json, StandardCharsets.UTF_8.toString())
        this.navigate("${Screen.EditTextScreen.route}/$encodedJson")
    }

    fun hasInternet(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun extractTextsFromMultipleJson(input: String): String {
        // Split the input by closing brace '}' to get each JSON block
        val jsonObjects = input.split("}")
            .map { it.trim() }
            .filter { it.isNotEmpty() } // remove empty strings

        val texts = mutableListOf<String>()

        for (obj in jsonObjects) {
            // Add back the closing brace to make it valid JSON
            val jsonStr = "$obj}"
            try {
                val text = JSONObject(jsonStr).optString("text")
                if (text.isNotEmpty()) {
                    texts.add(text)
                }
            } catch (e: Exception) {
                // ignore malformed JSON
                e.printStackTrace()
            }
        }

        // Combine all texts into a single string
        return texts.joinToString(" ")
    }

    fun getFileType(context: Context, uri: Uri): String? {
        val contentResolver = context.contentResolver
        val type = contentResolver.getType(uri)

        return when {
            type == null -> null
            type.startsWith("audio") -> "audio"
            type.startsWith("video") -> "video"
            else -> "other"
        }
    }

    private fun queryName(resolver: ContentResolver, uri: Uri): String {
        var name = "tempfile"
        val returnCursor = resolver.query(uri, null, null, null, null)
        returnCursor?.use {
            val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (it.moveToFirst()) {
                name = it.getString(nameIndex)
            }
        }
        return name
    }

    private fun copyUriToFile(context: Context, uri: Uri, fileName: String): File {
        val inputStream = context.contentResolver.openInputStream(uri)
            ?: throw IllegalArgumentException("Cannot open URI")
        val outputFile = File(context.cacheDir, fileName)
        inputStream.use { input ->
            FileOutputStream(outputFile).use { output ->
                input.copyTo(output)
            }
        }
        return outputFile
    }

    private fun extractPdf(file: File): String {
        val document = PDDocument.load(file)
        val stripper = PDFTextStripper()
        val text = stripper.getText(document)
        document.close()
        return text
    }

    private fun extractDocx(file: File): String {
        val docx = XWPFDocument(file.inputStream())
        val text = docx.paragraphs.joinToString("\n") { it.text }
        docx.close()
        return text
    }

    fun extractTextFromUri(context: Context, uri: Uri): String {
        val name = queryName(context.contentResolver, uri)
        val file = copyUriToFile(context, uri, name)

        return when {
            name.endsWith(".pdf", true) -> extractPdf(file)
            name.endsWith(".docx", true) -> extractDocx(file)
            else -> "Unsupported file type: $name"
        }
    }

    @Composable
    fun LoadingOverlay(
        context: Context,
        isLoading: Boolean,
    ) {
        if (isLoading) {
            Dialog(onDismissRequest = { /* Prevent dismiss */ }) {
                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .background(Color.White, shape = RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(context.resources.getString(R.string.converting), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }

    fun shareAppButton(context: Context) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Check out my app: https://play.google.com/store/apps/details?id=${context.packageName}"
            )
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share via"))
    }

    fun getAppVersion(context: Context): String {
        val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        return packageInfo.versionName ?: "1.0"
    }

    @Composable
    fun ratingPopUp(
        onDismiss: () -> Unit,
        context: Context,
        navController: NavController
    ) {
        var rating by remember { mutableIntStateOf(3) } // default rating
        var feedbackText by remember { mutableStateOf("") }

        Dialog(
            onDismissRequest = { onDismiss() }, properties = DialogProperties(
                usePlatformDefaultWidth = false // allows full width
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp) // 16dp space on both sides
            ) {
                Card(
                    shape = RoundedCornerShape(16.dp), // rounded corners
                    colors = CardDefaults.cardColors(containerColor = Color.White), // white bg
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            context.resources.getString(R.string.we_love_to_hear_from_you),
                            color = Color.Black,
                            fontSize = 17.sp,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            context.resources.getString(R.string.how_is_your_experience),
                            color = Color.Black,
                            fontSize = 17.sp,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        // ✅ Pass state correctly
                        StarRating(
                            rating = rating,
                            onRatingChanged = { newRating ->
                                rating = newRating
                            }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        FeedbackMessageBox(context) { typedText ->
                            feedbackText = typedText
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF021443),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(50), // fully rounded
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                        ) {
                            Text(
                                context.resources.getString(R.string.send_feedback),
                                fontSize = 20.sp,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFD5D5D5),
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(50), // fully rounded
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                        ) {
                            Text(
                                context.resources.getString(R.string.later),
                                fontSize = 20.sp,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                }

            }
        }
    }

    @Composable
    fun StarRating(
        rating: Int,
        onRatingChanged: (Int) -> Unit
    ) {
        val interactionSource = remember { MutableInteractionSource() }
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.wrapContentWidth(),
        ) {
            for (i in 1..5) {
                var pressed by remember { mutableStateOf(false) }
                val scale by animateFloatAsState(
                    targetValue = if (pressed) 1.3f else 1f, // grows when pressed
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy, // 🔥 bounce effect
                        stiffness = Spring.StiffnessLow
                    ),
                    label = "starScale"
                )
                Image(
                    painter = painterResource(id = if (i <= rating) R.drawable.star_filled else R.drawable.star_blank),
                    contentDescription = "Star", modifier = Modifier
                        .size(32.dp)
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale
                        )
                        .pointerInteropFilter { motionEvent ->
                            when (motionEvent.action) {
                                android.view.MotionEvent.ACTION_DOWN -> pressed = true
                                android.view.MotionEvent.ACTION_UP -> {
                                    pressed = false
                                    onRatingChanged(i) // update rating
                                }

                                android.view.MotionEvent.ACTION_CANCEL -> pressed = false
                            }
                            true
                        }
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
                        ) {
                            onRatingChanged(i)
                        }
                )
            }
        }
    }

    @Composable
    fun FeedbackMessageBox(
        context:Context,
        onTextChanged: (String) -> Unit // 👈 callback to get text outside
    ) {
        var text by remember { mutableStateOf("") }

        OutlinedTextField(
            value = text,
            onValueChange = {
                text = it
                onTextChanged(it) // 👈 pass new value outside
            },
            placeholder = { Text(context.resources.getString(R.string.how_is_your_experience)) },
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp) // adjust as needed
                .clip(RoundedCornerShape(12.dp)), // rounded corners
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color.LightGray,
                focusedContainerColor = Color.LightGray,
                disabledContainerColor = Color.LightGray,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
            ),
            textStyle = TextStyle(color = Color.Black), // typing text color
            singleLine = false,
            maxLines = 5,
        )
    }


}