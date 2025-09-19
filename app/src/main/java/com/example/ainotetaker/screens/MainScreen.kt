package com.example.ainotetaker.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ainotetaker.R
import com.example.ainotetaker.screens.bottomNavScreens.ChatScreen
import com.example.ainotetaker.components.BottomNavItem
import com.example.ainotetaker.components.FancyCurvedBottomBar
import com.example.ainotetaker.models.FileHistory
import com.example.ainotetaker.screens.bottomNavScreens.HomeScreen
import com.example.ainotetaker.screens.bottomNavScreens.NotesScreen
import com.example.ainotetaker.utils.Screen
import com.example.ainotetaker.utils.SourceType
import com.google.gson.Gson
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

@Composable
fun MainScreen() {

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val context = LocalContext.current

    val hideBottomBarRoutes = listOf(
        "ai_chat",
        "record_voice",
        "transcript_screen",
        "text_viewer",
        "edit_text",
        Screen.UploadAudioVideoScreen.route,
        Screen.UploadDocumentScreen.route,
        Screen.LanguageScreen.route,
        Screen.MinutesOfMeeting.route
    )

    val items = listOf(
        BottomNavItem(
            context.resources.getString(R.string.notes),
            R.drawable.bottom_notes_icon,
            R.drawable.bottom_notes_icon,
            "notes_screen"
        ),
        BottomNavItem(context.resources.getString(R.string.home), R.drawable.bottom_home_icon, R.drawable.bottom_home_icon, "home"),
        BottomNavItem(context.resources.getString(R.string.settings), R.drawable.settings_icon, R.drawable.settings_icon, "settings")
    )

    val selectedIndex = items.indexOfFirst { it.route == currentRoute }.takeIf { it >= 0 } ?: 0

    Scaffold(
        modifier = Modifier.background(color = Color.Transparent),
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {

            Image(
                painter = painterResource(id = R.drawable.neon_green),
                contentDescription = null,
                modifier = Modifier.offset(x = 225.dp, y = (-100).dp)
            )

            // Neon blue glow (bottom left)
            Box(
                modifier = Modifier
                    .size(300.dp)
                    .offset(x = (-100).dp, y = 600.dp)
                    .graphicsLayer {
                        alpha = 0.8f
                        renderEffect = android.graphics.RenderEffect
                            .createBlurEffect(
                                250f, 350f,
                                android.graphics.Shader.TileMode.CLAMP
                            )
                            .asComposeRenderEffect() // ✅ convert to Compose RenderEffect
                    }
                    .background(Color(0x80002BFF), CircleShape)
            )
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.padding(padding)
            ) {
                composable(Screen.Home.route) { HomeScreen(navController) }
                composable(Screen.NotesScreen.route) { NotesScreen(navController) }
                composable(
                    "${Screen.RecordVoice.route}/{isMoM}", arguments = listOf(
                        navArgument("isMoM") { type = NavType.BoolType }
                    )) { backStackEntry ->
                    val isMoM = backStackEntry.arguments?.getBoolean("isMoM") ?: false
                    ContinuousSpeechScreen(navController, isMoM)
                }
                composable(Screen.SettingsScreen.route) { SettingsScreen(navController) }
                composable(Screen.AIChat.route) { ChatScreen(navController) }
                composable(Screen.UploadAudioVideoScreen.route) {
                    UploadAudioVideoScreen(
                        navController
                    )
                }
                composable(Screen.UploadDocumentScreen.route) {
                    UploadDocumentScreen(
                        navController
                    )
                }
                composable(Screen.LanguageScreen.route) {
                    LanguageScreen(
                        navController
                    )
                }
                composable(Screen.MinutesOfMeeting.route) {
                    MinutesOfMeeting(
                        navController
                    )
                }
                composable(
                    "${Screen.TranscriptScreen.route}/{text}/{sourceType}",
                    arguments = listOf(
                        navArgument("text") { type = NavType.StringType },
                        navArgument("sourceType") { type = NavType.StringType })
                ) { backStackEntry ->
                    val text = backStackEntry.arguments?.getString("text")
                    val sourceTypeString = backStackEntry.arguments?.getString("sourceType")
                    val sourceType = sourceTypeString?.let { SourceType.valueOf(it) } // convert back to enum
                    TranscriptScreen(navController, text, sourceType!!)
                }
                composable(
                    "${Screen.TextViewerScreen.route}/{filePath}",
                    arguments = listOf(navArgument("filePath") { type = NavType.StringType })
                ) { backStackEntry ->
                    val filePath = backStackEntry.arguments?.getString("filePath")
                    TextViewerScreen(navController, filePath!!)
                }
                // Setup composable
                composable(
                    "${Screen.EditTextScreen.route}/{fileHistory}",
                    arguments = listOf(
                        navArgument("fileHistory") { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    val json = backStackEntry.arguments?.getString("fileHistory")
                    val decodedJson = URLDecoder.decode(json, StandardCharsets.UTF_8.toString())
                    val fileHistory = Gson().fromJson(decodedJson, FileHistory::class.java)

                    EditTextScreen(navController, fileHistory)
                }
                composable("settings") {
                    SettingsScreen(navController)
                }
            }

            Row(
                modifier = Modifier
                    .padding(horizontal = 0.dp, vertical = 30.dp)
                    .background(Color.Transparent)
                    .align(Alignment.BottomCenter) // 👈 place at bottom
                    .padding(bottom = 20.dp),
            ) {
                val baseRoute = currentRoute?.substringBefore("/")
                if (baseRoute !in hideBottomBarRoutes) {
                    FancyCurvedBottomBar(items, selectedIndex) { index ->
                        navController.navigate(items[index].route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            }
        }

    }
}
