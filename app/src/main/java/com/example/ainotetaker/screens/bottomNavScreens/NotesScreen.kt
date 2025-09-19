package com.example.ainotetaker.screens.bottomNavScreens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.ainotetaker.R
import com.example.ainotetaker.components.SegmentedSubTab
import com.example.ainotetaker.components.SegmentedTab
import com.example.ainotetaker.components.ToastMessage
import com.example.ainotetaker.models.FileHistory
import com.example.ainotetaker.utils.Screen
import com.example.ainotetaker.utils.SourceType
import com.example.ainotetaker.utils.TabViewModel
import com.example.ainotetaker.utils.UtilsClass.deleteFile
import com.example.ainotetaker.utils.UtilsClass.formatTimestamp
import com.example.ainotetaker.utils.UtilsClass.getTranscriptHistory
import com.example.ainotetaker.utils.UtilsClass.navigateToEditText
import com.example.ainotetaker.utils.UtilsClass.shareTranscriptFile
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesScreen(navController: NavController) {

    val context = LocalContext.current
    var showSheet by remember { mutableStateOf(false) }
    var showDeleteSheet by remember { mutableStateOf(false) }
    var selectedItem by remember { mutableStateOf<FileHistory?>(null) }
    var toastMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }
    val viewModel: TabViewModel = viewModel()

    val historyList = remember { mutableStateOf<List<FileHistory>>(emptyList()) }

    LaunchedEffect(Unit) {
        historyList.value = getTranscriptHistory()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {

        Column(modifier = Modifier.fillMaxSize()) {
            TextWithSettingsRow(
                text = context.resources.getString(R.string.notes),
                navController = navController,isShow = false
            )

            // BottomSheet
            if (showSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showSheet = false },
                    containerColor = Color.Transparent // 👈 important, remove default bg
//                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
//                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(
                                RoundedCornerShape(
                                    topStart = 24.dp,
                                    topEnd = 24.dp
                                )
                            ) // 👈 rounded top corners
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(0.75f),
                                        Color.Black.copy(0.90f),
                                        Color.DarkGray.copy(0.80f),
                                    )
                                )
                            )
                            .border(
                                BorderStroke(
                                    2.dp, // border width
                                    Brush.linearGradient( // gradient border
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.5f),
                                            Color.White.copy(alpha = 0.1f)
                                        )
                                    )
                                ),
                                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                            )
                            .padding(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 20.dp,
                                            topEnd = 20.dp,
                                            bottomStart = 20.dp,
                                            bottomEnd = 20.dp
                                        )
                                    ) // 👈 rounded top corners
                                    .background(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                Color.DarkGray.copy(0.5f),
                                                Color.Black.copy(0.5f)
                                            )
                                        )
                                    )
                                    .border(
                                        BorderStroke(
                                            2.dp, // border width
                                            Brush.linearGradient( // gradient border
                                                colors = listOf(
                                                    Color.White.copy(alpha = 0.5f),
                                                    Color.White.copy(alpha = 0.1f)
                                                )
                                            )
                                        ),
                                        shape = RoundedCornerShape(
                                            topStart = 20.dp,
                                            topEnd = 20.dp,
                                            bottomStart = 20.dp,
                                            bottomEnd = 20.dp
                                        )
                                    )
                                    .padding(16.dp)
                                    .clickable {
                                        // 👉 Handle Row Click Here
                                        showSheet = false
                                        navController.navigateToEditText(selectedItem!!)
                                    },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.edit_icon),
                                    contentDescription = "Export"
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    context.resources.getString(R.string.edit),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                            }

                            Spacer(Modifier.height(12.dp))

                            Spacer(Modifier.height(12.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 20.dp,
                                            topEnd = 20.dp,
                                            bottomStart = 20.dp,
                                            bottomEnd = 20.dp
                                        )
                                    ) // 👈 rounded top corners
                                    .background(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                Color.DarkGray.copy(0.5f),
                                                Color.Black.copy(0.5f)
                                            )
                                        )
                                    )
                                    .border(
                                        BorderStroke(
                                            2.dp, // border width
                                            Brush.linearGradient( // gradient border
                                                colors = listOf(
                                                    Color.White.copy(alpha = 0.5f),
                                                    Color.White.copy(alpha = 0.1f)
                                                )
                                            )
                                        ),
                                        shape = RoundedCornerShape(
                                            topStart = 20.dp,
                                            topEnd = 20.dp,
                                            bottomStart = 20.dp,
                                            bottomEnd = 20.dp
                                        )
                                    )
                                    .padding(16.dp)
                                    .clickable {
                                        // 👉 Handle Row Click Here
                                        showSheet = false
                                        shareTranscriptFile(context, File(selectedItem!!.path))
                                    },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.settings_share_icon),
                                    contentDescription = "Export"
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    context.resources.getString(R.string.share),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                            }

                            Spacer(Modifier.height(12.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 20.dp,
                                            topEnd = 20.dp,
                                            bottomStart = 20.dp,
                                            bottomEnd = 20.dp
                                        )
                                    ) // 👈 rounded top corners
                                    .background(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                Color.DarkGray.copy(0.5f),
                                                Color.Black.copy(0.5f)
                                            )
                                        )
                                    )
                                    .border(
                                        BorderStroke(
                                            2.dp, // border width
                                            Brush.linearGradient( // gradient border
                                                colors = listOf(
                                                    Color.White.copy(alpha = 0.5f),
                                                    Color.White.copy(alpha = 0.1f)
                                                )
                                            )
                                        ),
                                        shape = RoundedCornerShape(
                                            topStart = 20.dp,
                                            topEnd = 20.dp,
                                            bottomStart = 20.dp,
                                            bottomEnd = 20.dp
                                        )
                                    )
                                    .padding(16.dp)
                                    .clickable {
                                        // 👉 Handle Row Click Here
                                        showSheet = false
                                        showDeleteSheet = true
                                    },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.delete_icon),
                                    contentDescription = "Delete"
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    context.resources.getString(R.string.delete),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.Red
                                )
                            }

                        }
                    }
                }
            }

            // Delete BottomSheet
            if (showDeleteSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showDeleteSheet = false },
                    containerColor = Color.Transparent // 👈 important, remove default bg
//                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
//                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(
                                RoundedCornerShape(
                                    topStart = 24.dp,
                                    topEnd = 24.dp
                                )
                            ) // 👈 rounded top corners
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(0.5f),
                                        Color.Black.copy(0.5f),
                                        Color.Black.copy(0.5f),
                                    )
                                )
                            )
                            .border(
                                BorderStroke(
                                    1.dp, // border width
                                    Brush.linearGradient( // gradient border
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.5f),
                                            Color.White.copy(alpha = 0.5f),
                                            Color.White.copy(alpha = 0.1f)
                                        )
                                    )
                                ),
                                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                            )
                            .padding(vertical = 16.dp)
                    ) {
                        Column {
                            Text(
                                context.resources.getString(R.string.confirm_delete),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontSize = 24.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(12.dp))
                            Divider(
                                color = Color.Gray,      // line color
                                thickness = 1.dp,        // line thickness
                            )
                            Text(
                                context.resources.getString(R.string.are_you_sure_delete),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White,
                                fontSize = 16.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                // Gray Button
                                Button(
                                    onClick = {
                                        showDeleteSheet = false
//                                        toastMessage = "Error! Something went wrong."
//                                        isError = true
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = Color.Black
                                    ),
                                    shape = RoundedCornerShape(50), // fully rounded
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        context.resources.getString(R.string.cancel),
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp)) // space between buttons

                                // Red Button
                                Button(
                                    onClick = {

                                        deleteFile(selectedItem!!.path)
                                        historyList.value =
                                            historyList.value.filterNot { it.path == selectedItem!!.path }

                                        showDeleteSheet = false
                                        toastMessage = context.resources.getString(R.string.success)
                                        isError = false

                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.Red,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(50), // fully rounded
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        context.resources.getString(R.string.delete),
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )
                                }
                            }

                        }
                    }
                }
            }

            val tabs = listOf(
                context.resources.getString(R.string.original),
                context.resources.getString(R.string.summary)
            )

            SegmentedTab(
                selectedIndex = viewModel.selectedTabIndex,
                onTabSelected = { viewModel.selectedTabIndex = it }, tabs = tabs
            )

            Spacer(modifier = Modifier.height(8.dp))

            val subTabs = listOf(
                context.resources.getString(R.string.all),
                context.resources.getString(R.string.audio_to_text),
                context.resources.getString(R.string.video_to_text),
                context.resources.getString(R.string.minutes_of_meeting),
                context.resources.getString(R.string.ai_summary)
            )

            SegmentedSubTab(
                selectedIndex = viewModel.selectedSubTabIndex,
                onTabSelected = { viewModel.selectedSubTabIndex = it },
                tabs = subTabs
            )

            Spacer(modifier = Modifier.height(8.dp))

            // ✅ Filter history based on tab
//            val filteredList = when (viewModel.selectedTabIndex) {
//                0 -> historyList.value.filter { !it.isSummary } // Original
//                1 -> historyList.value.filter { it.isSummary }  // Summary
//                else -> emptyList()
//            }

            val filteredList = historyList.value.filter { item ->
                val tabMatch = when (viewModel.selectedTabIndex) {
                    0 -> !item.isSummary
                    1 -> item.isSummary
                    else -> true
                }

                val subTabMatch = when (viewModel.selectedSubTabIndex) {
                    0 -> true
                    1 -> item.sourceType == SourceType.VOICE
                    2 -> item.sourceType == SourceType.AUDIO_VIDEO
                    3 -> item.sourceType == SourceType.MOM
                    4 -> item.sourceType == SourceType.DOCUMENT
                    else -> true
                }

                tabMatch && subTabMatch
            }


            LazyColumn(
//                columns = GridCells.Fixed(2), // 👈 2 columns
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                contentPadding = PaddingValues(8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
//                horizontalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                items(filteredList.size) { index ->
                    GridCardNotes(item = filteredList[index], onOptionClick = {
                        selectedItem = filteredList[index]
                        showSheet = true
                    }, onClick = {
                        selectedItem = filteredList[index]
                        navController.navigate(
                            "${Screen.TextViewerScreen.route}/${Uri.encode(selectedItem!!.path)}"
                        )
//                        toastMessage = "Error! Something went wrong."
//                        isError = true
                    })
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

@Preview
@Composable
fun NotesScreenPreview() {
    val navController = rememberNavController()
//    NotesScreen(navController)
    GridCardNotes(item = FileHistory("abc", 1756952400, "", SourceType.VOICE, "", false))
}

@Composable
fun GridCardNotes(
    item: FileHistory,
    isRecent: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    onOptionClick: () -> Unit = {}
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
//            .heightIn(min = 100.dp, max = 150.dp)
            .wrapContentHeight()
            .padding(horizontal = 2.dp, vertical = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0x00F5F0E7)
        ),
        border = BorderStroke(
            width = 2.dp,
            brush = Brush.linearGradient( // 👈 Gradient here
                colors = listOf(Color.White.copy(alpha = 0.5f), Color.White.copy(alpha = 0.1f))
            )
        )
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            Image(
                painter = painterResource(
                    id = when (item.sourceType) {
                        SourceType.VOICE -> R.drawable.voice_text_icon
                        SourceType.AUDIO_VIDEO -> R.drawable.media_script_icon
                        SourceType.DOCUMENT -> R.drawable.doc_summary_icon
                        SourceType.MOM -> R.drawable.meeting_minutes_icon
                    }
                ),

                contentDescription = item.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .width(55.dp) // Sets only width
                    .height(60.dp) // Sets only height
                // No tint applied by default
            )
            Column(modifier = Modifier
                .weight(1f)
                .wrapContentHeight()
                .padding(horizontal = 12.dp)) {
                Text(
                    modifier = Modifier.wrapContentWidth(),
                    text = item.name,
                    color = Color.LightGray,
                    fontWeight = FontWeight.Normal,
                    fontSize = 18.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis, // This adds the 3 dots
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    modifier = Modifier
                        .wrapContentWidth()
                        .offset(y = (-2).dp),
                    text = formatTimestamp(item.dateCreated),
                    color = Color.LightGray,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    style = TextStyle(
                        lineHeight = 10.sp,
                        platformStyle = PlatformTextStyle(
                            includeFontPadding = false  // This removes intrinsic padding
                        )
                    )
                )
            }
            Image(
                painter = painterResource(id = if (isRecent) R.drawable.next_icon else R.drawable.three_dots_icon),
                contentDescription = item.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .width(16.dp) // Sets only width
                    .height(16.dp) // Sets only height
                    // No tint applied by default
                    .clickable {
                        onOptionClick()
                    }
            )
        }
//        Spacer(modifier = Modifier.height(12.dp))
//        Row(verticalAlignment = Alignment.CenterVertically) {
//
//            Spacer(modifier = Modifier.width(8.dp))
//            Image(
//                painter = painterResource(id = R.drawable.next_icon),
//                contentDescription = item.name,
//                contentScale = ContentScale.Fit,
//                modifier = Modifier
//                    .width(12.dp) // Sets only width
//                    .height(12.dp) // Sets only height
//                // No tint applied by default
//            )
//        }
    }
}










