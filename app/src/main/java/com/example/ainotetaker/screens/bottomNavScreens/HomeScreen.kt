package com.example.ainotetaker.screens.bottomNavScreens

import android.annotation.SuppressLint
import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.ainotetaker.R
import com.example.ainotetaker.components.GradientButton
import com.example.ainotetaker.models.FileHistory
import com.example.ainotetaker.models.GridItem
import com.example.ainotetaker.ui.theme.textColor
import com.example.ainotetaker.utils.Screen
import com.example.ainotetaker.utils.SourceType

@SuppressLint("ContextCastToActivity")
@Composable
fun HomeScreen(navController: NavController) {

    val activity = (LocalContext.current as? Activity)
    val context = LocalContext.current

    BackHandler {
        activity?.finish()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp)
        ) {
            TextWithSettingsRow(
                text = context.resources.getString(R.string.ai_note_taker),
                navController = navController
            )
//            TabScreen()
            Row(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(bottom = 4.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ai_chat_home_icon),
                        contentDescription = "Card background",
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier
                            .height(300.dp)
                            .fillMaxWidth()
                            .clickable {
                                navController.navigate(Screen.AIChat.route)
                            }
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 40.dp, start = 16.dp, end = 16.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = context.resources.getString(R.string.lets_create_note),
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            fontSize = 24.sp
                        )
                    }

                }

                Spacer(modifier = Modifier.width(4.dp))

                Column(modifier = Modifier.weight(1f)) {
                    GridCard(
                        GridItem(
                            context.resources.getString(R.string.audio_to_text),
                            context.resources.getString(R.string.record_audio_with_your_microphone),
                            R.drawable.voice_text_icon,
                            Color(0x00F5F0E7)  // Alpha=0x00 (0% opacity)
                        ), onClick = {
                            navController.navigate("record_voice/false")
                        }
                    )

                    GridCard(
                        GridItem(
                            context.resources.getString(R.string.video_to_text),
                            context.resources.getString(R.string.upload_audio_or_video_file),
                            R.drawable.media_script_icon,
                            Color(0x00F5F0E7)  // Alpha=0x00 (0% opacity)
                        ), onClick = {
                            navController.navigate(Screen.UploadAudioVideoScreen.route)
                        }
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    GridCard(
                        GridItem(
                            context.resources.getString(R.string.ai_summary),
                            context.resources.getString(R.string.upload_documents_text_file),
                            R.drawable.doc_summary_icon,
                            Color(0x00F5F0E7)  // Alpha=0x00 (0% opacity)
                        ), onClick = {
                            navController.navigate(Screen.UploadDocumentScreen.route)
                        }
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Column(modifier = Modifier.weight(1f)) {
                    GridCard(
                        GridItem(
                            context.resources.getString(R.string.minutes_of_meeting),
                            context.resources.getString(R.string.record_your_meetings),
                            R.drawable.meeting_minutes_icon,
                            Color(0x00F5F0E7)  // Alpha=0x00 (0% opacity)
                        ), onClick = {
                            navController.navigate("${Screen.RecordVoice.route}/true")
                        }
                    )
                }
            }

//            Row(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .padding(horizontal = 12.dp, vertical = 12.dp),
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                Text(
//                    text = context.resources.getString(R.string.recent_activities),
//                    modifier = Modifier.weight(1f),
//                    style = MaterialTheme.typography.titleMedium,
//                    fontSize = 16.sp,
//                    color = Color.White
//                )
//                Text(
//                    text = context.resources.getString(R.string.view_all),
//                    modifier = Modifier.wrapContentWidth(),
//                    style = MaterialTheme.typography.titleMedium,
//                    fontSize = 12.sp,
//                    color = textColor
//                )
//            }
//
//            GridCardNotes(item = FileHistory("abc", 1756952400, "", SourceType.VOICE, "", false),true)
//            GridCardNotes(item = FileHistory("abc", 1756952400, "", SourceType.VOICE, "", false),true)

            Spacer(modifier = Modifier.weight(1f))
//            BannerAdView(
//                modifier = Modifier.align(Alignment.CenterHorizontally)
//            )
        }
    }
}

@Composable
fun TextWithSettingsRow(
    modifier: Modifier = Modifier,
    text: String,
    navController: NavController,
    isShow: Boolean = true,
    settingsClick: () -> Unit = {
//        navController.navigate("settings")
    },
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            modifier = Modifier.width(150.dp),
            style = MaterialTheme.typography.titleMedium,
            fontSize = 20.sp,
            color = Color.White
        )

        Spacer(modifier = Modifier.weight(1f))

//        GradientButton(
//            text = "PRO",
//            gradientColors = listOf(Color(0xFF1425FF), Color(0xFF121755)),
//            roundedCorners = 18,
//            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
//        ) {
//            Log.d("Clicked", "Button Clicked")
//            Toast.makeText(context, "Button clicked", Toast.LENGTH_SHORT).show()
//            // Handle button click
//
//        }

        if (isShow) {
//            Image(painter = painterResource(R.drawable.pro_icon_new),
//                contentDescription = "", contentScale = ContentScale.Fit,
//                modifier = Modifier.size(48.dp))
            GradientButton(
                "Pro",
                R.drawable.crown_icon,
                modifier = Modifier.height(40.dp).width(100.dp),
                onClick = settingsClick
            )
        } else {
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun CreateNoteScreen(
    onRecordAudioClick: () -> Unit = {},
    onUploadAudioClick: () -> Unit = {},
    onUploadDocumentClick: () -> Unit = {},
    onTypeTextClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 16.dp, start = 16.dp, end = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Create your first note",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Light,
            fontSize = 20.sp,
            modifier = Modifier
                .padding(bottom = 32.dp)
                .align(Alignment.Start)
        )

        OptionCard(
            icon = R.drawable.mic_icon, // Replace with your icon
            title = "Record Audio",
            description = "Record with your microphone",
            onClick = onRecordAudioClick
        )

        Spacer(modifier = Modifier.height(16.dp))

        OptionCard(
            icon = R.drawable.upload_icon, // Replace with your icon
            title = "Upload Audio File",
            description = "Upload audio or video file",
            onClick = onUploadAudioClick
        )

        Spacer(modifier = Modifier.height(16.dp))

        OptionCard(
            icon = R.drawable.upload_document_icon, // Replace with your icon
            title = "Upload Document",
            description = "Upload PDFs & other file types",
            onClick = onUploadDocumentClick
        )

        Spacer(modifier = Modifier.height(16.dp))

        OptionCard(
            icon = R.drawable.type_text_icon, // Replace with your icon
            title = "Type or Paste Text",
            description = "Manually enter or paste text",
            onClick = onTypeTextClick
        )
    }
}

@Composable
fun OptionCard(
    icon: Int,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = colorResource(id = R.color.card_bg_color)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = icon),
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                painter = painterResource(id = R.drawable.next_arrow_icon),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.primary
            )

        }
    }
}

@Preview(backgroundColor = 0x00000000, showBackground = true)
@Composable
fun HomeScreenPreview() {
    val navController = rememberNavController()
    HomeScreen(navController = navController)
}

@Composable
fun GridCard(
    item: GridItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {

    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 100.dp, max = 150.dp)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = item.color
        ),
        border = BorderStroke(
            width = 2.dp,
            brush = Brush.linearGradient( // 👈 Gradient here
//                colors = listOf(Color.Magenta, Color.Cyan)
                colors = listOf(Color.White.copy(alpha = 0.5f), Color.White.copy(alpha = 0.1f))
            )
        )
//        border = CardDefaults.outlinedCardBorder()
//        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 10.dp, bottom = 10.dp, start = 12.dp, end = 12.dp)
        ) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = item.icon),
                    contentDescription = item.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .width(50.dp) // Sets only width
                        .height(50.dp) // Sets only height
                    // No tint applied by default
                )
                Text(
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .weight(1f),
                    text = item.title,
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Left,
                    fontSize = 16.sp
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    modifier = Modifier.weight(1f),
                    text = item.subtitle,
                    color = Color.LightGray,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                )
                Spacer(modifier = Modifier.width(8.dp))
//                Image(
//                    painter = painterResource(id = R.drawable.next_icon),
//                    contentDescription = item.title,
//                    contentScale = ContentScale.Fit,
//                    modifier = Modifier
//                        .width(12.dp) // Sets only width
//                        .height(12.dp) // Sets only height
//                    // No tint applied by default
//                )
            }
        }
    }
}
