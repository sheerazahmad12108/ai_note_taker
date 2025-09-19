package com.example.ainotetaker.activities

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.core.os.LocaleListCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ainotetaker.R
import com.example.ainotetaker.components.NeonBackgroundScreen
import com.example.ainotetaker.screens.MainScreen
import com.example.ainotetaker.screens.PermissionScreen
import com.example.ainotetaker.screens.SplashScreen
import com.example.ainotetaker.screens.WalkthroughPage
import com.example.ainotetaker.screens.WalkthroughScreen
import com.example.ainotetaker.utils.AppOpenAdManager
import com.example.ainotetaker.utils.LanguageManager
import com.google.accompanist.navigation.animation.AnimatedNavHost
import java.util.Locale

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        val lang = LanguageManager.getSavedLanguage(newBase)
        val wrapped = LanguageManager.wrapContextWithLocale(newBase, lang)
        super.attachBaseContext(wrapped)
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val skipSplash = intent?.getBooleanExtra("skipSplash", false) ?: false

        val context = this

//        val appPreferences = (application as MyApp).appPreferences

//        // Load ad early
        AppOpenAdManager.loadAd(
            context = this,
            adUnitId = "ca-app-pub-3940256099942544/9257395921" // replace with your real ID
        )

        // 1️⃣ Allow drawing behind status & nav bars
        WindowCompat.setDecorFitsSystemWindows(window, false)

        // 2️⃣ Make status bar transparent
        window.statusBarColor = android.graphics.Color.TRANSPARENT

        // 3️⃣ Optional: Set light/dark icons
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = false
        // false = white icons, true = dark icons

        setContent {
            SplashWithPermissionApp(context,skipSplash)
        }
    }

    fun setLocale(languageCode: String) {
        LanguageManager.saveLanguage(this, languageCode)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // ✅ Android 13+ per-app locale
            val localeList = LocaleListCompat.forLanguageTags(languageCode)
            AppCompatDelegate.setApplicationLocales(localeList)

            recreate()
        } else {
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
                putExtra("skipSplash", true) // 👈 add this flag
            }
            startActivity(intent)
            finish()
        }
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@OptIn(ExperimentalAnimationApi::class)
@Composable
fun SplashWithPermissionApp(context: Context, skipSplash: Boolean) {
    val navController = rememberNavController()

    AnimatedNavHost(
        navController = navController,
        startDestination = if (skipSplash) "main" else "splash" // 👈 condition here
    ) {
        composable(
            "splash",
            exitTransition = {
                // Slide out left when navigating away from splash
                slideOutHorizontally(
                    targetOffsetX = { -300 },
                    animationSpec = tween(500)
                )
            }
        ) {
            SplashScreen(navController)
        }

        composable(
            "permission",
            enterTransition = {
                // Slide in from right when entering permission screen
                slideInHorizontally(
                    initialOffsetX = { 300 },
                    animationSpec = tween(500)
                )
            }
        ) {
            PermissionScreen(navController)
        }

        composable(
            "walkthrough",
            enterTransition = {
                slideInHorizontally(
                    initialOffsetX = { 300 },
                    animationSpec = tween(500)
                )
            },
            exitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { -300 },
                    animationSpec = tween(500)
                )
            }
        ) {
            val pages = listOf(
                WalkthroughPage(
                    imageRes = R.drawable.splash_1,
                    title = context.resources.getString(R.string.walkthrough_title_one),
                    description = context.resources.getString(R.string.walkthrough_desc_one)
                ),
                WalkthroughPage(
                    imageRes = R.drawable.splash_2,
                    title = context.resources.getString(R.string.walkthrough_title_two),
                    description = context.resources.getString(R.string.walkthrough_desc_two)
                ),
                WalkthroughPage(
                    imageRes = R.drawable.splash_3,
                    title = context.resources.getString(R.string.walkthrough_title_three),
                    description = context.resources.getString(R.string.walkthrough_desc_three)
                )
            )
            WalkthroughScreen(pages = pages){
//                LaunchedEffect(Unit) {
                    navController.navigate("typingTextScreen") {
                        popUpTo("walkthrough") { inclusive = true }
                    }
//                }
            }
        }

        composable(
            "typingTextScreen",
            enterTransition = {
                slideInHorizontally(
                    initialOffsetX = { 300 },
                    animationSpec = tween(500)
                )
            },
            exitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { -300 },
                    animationSpec = tween(500)
                )
            }
        ) {
//            TypingTextScreen(navController)
            NeonBackgroundScreen(navController)
        }

        composable(
            "main",
            enterTransition = {
                slideInHorizontally(
                    initialOffsetX = { 300 },
                    animationSpec = tween(500)
                )
            },
            exitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { -300 },
                    animationSpec = tween(500)
                )
            }
        ) {
            MainScreen()
        }
    }
}
