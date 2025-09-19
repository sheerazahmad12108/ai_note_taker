package com.example.ainotetaker.screens.bottomNavScreens

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat.startActivity
import androidx.navigation.NavController
import com.example.ainotetaker.R
import com.example.ainotetaker.ai.ChatMessageUI
import com.example.ainotetaker.ai.GroqService.sendMessage
import com.example.ainotetaker.utils.UtilsClass.hasInternet

@Composable
fun ChatScreen(navController: NavController) {
    val context = LocalContext.current
    var messages by remember { mutableStateOf(listOf<ChatMessageUI>()) }
    var userInput by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent),
        ) {

            TextWithSettingsRow(
                text = context.resources.getString(R.string.ai_assitent),
                navController = navController,
                isShow = false
            )

            // Check if user is near bottom
            val isAtBottom by remember {
                derivedStateOf {
                    val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
                    lastVisible == messages.lastIndex
                }
            }

            // Whenever the messages list changes, scroll to the last one
            LaunchedEffect(messages.size) {
                if (messages.isNotEmpty()) {
                    listState.animateScrollToItem(messages.lastIndex)
                }
            }

//            if (messages.isEmpty()) {
//
//                Spacer(modifier = Modifier.weight(1f))
//
//                Text(
//                    "\"Hi! How can I help you?",
//                    modifier = Modifier.fillMaxWidth(),
//                    textAlign = TextAlign.Center,
//                    style = TextStyle(
//                        brush = Brush.linearGradient(
//                            colors = listOf(Color(0xFFff512f), Color(0xFFdd2476)) // gradient colors
//                        )
//                    ),
//                    fontSize = 28.sp,
//                    fontWeight = FontWeight.Bold
//                )
//
//                Spacer(modifier = Modifier.weight(1f))
//            } else {
//                LazyColumn(
//                    state = listState,
//                    modifier = Modifier
//                        .weight(1f)
//                        .padding(8.dp),
////            verticalArrangement = Arrangement.Bottom,
//                    reverseLayout = false
//                ) {
//                    items(messages) { message ->
//                        ChatBubble(message)
//                    }
//                    if (isLoading) {
//                        item {
//                            LoadingBubble()
//                        }
//                    }
//                }
//            }

            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // 🔹 Main animated area (messages or empty text)
                AnimatedContent(
                    targetState = messages.isEmpty(),
                    transitionSpec = {
                        (slideInVertically { it / 4 } + fadeIn()) togetherWith
                                (slideOutVertically { it / 4 } + fadeOut())
                    },
                    modifier = Modifier.weight(1f), // 👈 Take all space above input row
                    label = "chatAnimation"
                ) { isEmpty ->
                    if (isEmpty) {
                        // Center empty text
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "\"Hi! How can I help you?\"",
                                textAlign = TextAlign.Center,
                                style = TextStyle(
                                    brush = Brush.linearGradient(
                                        colors = listOf(Color(0xFFff512f), Color(0xFFdd2476))
                                    ),
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp),
                            reverseLayout = false
                        ) {
                            items(messages) { message ->
                                ChatBubble(message)
                            }
                            if (isLoading) {
                                item { LoadingBubble() }
                            }
                        }
                    }
                }

                // 🔹 Input row always sticks to bottom
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp, end = 16.dp, start = 16.dp)
                        .imePadding(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            painter = painterResource(id = R.drawable.back_icon),
                            modifier = Modifier.size(20.dp),
                            tint = Color.White,
                            contentDescription = context.resources.getString(R.string.back),
                        )
                    }

                    Row(
                        modifier = Modifier
                            .background(
                                Color(0x30FFFFFF),
                                RoundedCornerShape(50)
                            )
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        var isFocused by remember { mutableStateOf(false) }

                        TextField(
                            value = userInput,
                            onValueChange = { userInput = it },
                            placeholder = {
                                if (!isFocused && userInput.isEmpty()) {
                                    Text(
                                        context.resources.getString(R.string.ask_ai),
                                        color = Color.White,
                                        fontSize = 18.sp
                                    )
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .onFocusChanged { focusState -> isFocused = focusState.isFocused },
                            textStyle = TextStyle(color = Color.White, fontSize = 18.sp),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                cursorColor = Color.White
                            )
                        )

                        Image(
                            painter = painterResource(id = R.drawable.send_icon),
                            contentDescription = "Send",
                            modifier = Modifier
                                .size(36.dp)
                                .clickable {
                                    if (userInput.isEmpty()) return@clickable
                                    messages = messages + ChatMessageUI(userInput, true)

                                    if (!hasInternet(context)) {
                                        messages = messages + ChatMessageUI(
                                            context.resources.getString(R.string.no_internet_connection),
                                            false
                                        )
                                    } else {
                                        isLoading = true
                                        sendMessage(userInput) {
                                            isLoading = false
                                            messages = messages + ChatMessageUI(it.toString(), false)
                                        }
                                    }
                                    userInput = ""
                                }
                        )
                    }
                }
            }

        }
    }
}

@Composable
fun ChatBubble(message: ChatMessageUI) {
    val clipboardManager: androidx.compose.ui.platform.ClipboardManager =
        LocalClipboardManager.current
    val context = LocalContext.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
//        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!message.isUser) {
            Image(
                painter = painterResource(R.drawable.ai_chat_bubble_icon),
                contentDescription = null,
                modifier = Modifier
                    .size(32.dp)
                    .padding(top = 4.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        brush = if (message.isUser) Brush.verticalGradient(
                            colors = listOf(
                                Color(0x20FFFFFF),  // Semi-transparent white
                                Color(0x05FFFFFF)   // More transparent white
                            )
                        ) else Brush.verticalGradient(
                            colors = listOf(
                                Color(0x00FFFFFF),  // Semi-transparent white
                                Color(0x00FFFFFF)   // More transparent white
                            )
                        ),
                    )
                    .border(
                        width = if (message.isUser) 1.dp else 0.0.dp,
                        color = if (message.isUser) Color.White.copy(alpha = 0.3f) else Color.Transparent,
                        shape = RoundedCornerShape(18.dp) // Optional rounded corners
                    )
//                .shadow(
//                    elevation = 8.dp,
//                    shape = RoundedCornerShape(16.dp),
//                    ambientColor = Color.White.copy(alpha = 0.2f),  // Soft white glow
//                    spotColor = Color.White.copy(alpha = 0.2f)
//                )
//                .graphicsLayer {
//                    shadowElevation = 8.dp.toPx()
//                    shape = RoundedCornerShape(18.dp)
//                    clip = true
//                }
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(
                    text = message.text,
                    color = if (message.isUser) Color.White else Color.White
                )
            }
            if (!message.isUser) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.copy_icon),
                        contentDescription = "copy",
                        Modifier
                            .size(24.dp)
                            .clickable {
                                clipboardManager.setText(AnnotatedString(message.text))
                            })
                    Spacer(modifier = Modifier.width(16.dp))
                    Image(
                        painter = painterResource(R.drawable.settings_share_icon),
                        contentDescription = "share",
                        Modifier
                            .size(24.dp)
                            .clickable {
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, message.text)
                                    type = "text/plain"
                                }
                                val shareIntent = Intent.createChooser(sendIntent, "Share via")
                                startActivity(context, shareIntent, null)
                            })
                }
            }
        }
    }
}

@Composable
fun LoadingBubble() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .background(Color(0xFFE0E0E0), RoundedCornerShape(16.dp))
                .padding(12.dp)
        ) {
            Text("...")
        }
    }
}

@Preview(backgroundColor = 0xFF000000, showBackground = true)
@Composable
fun PreviewChatBubble() {
    ChatBubble(message = ChatMessageUI("Hello", true))
    ChatBubble(message = ChatMessageUI("Hello", false))
}
