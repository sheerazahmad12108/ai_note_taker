package com.example.ainotetaker.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.navigation.NavController
import com.example.ainotetaker.R
import com.example.ainotetaker.components.IconTextListBlock
import com.example.ainotetaker.components.RoundedBorderTextView
import com.example.ainotetaker.components.TextObject
import com.example.ainotetaker.utils.Screen
import com.example.ainotetaker.utils.UtilsClass.getAppVersion
import com.example.ainotetaker.utils.UtilsClass.ratingPopUp
import com.example.ainotetaker.utils.UtilsClass.shareAppButton

@Composable
fun SettingsScreen(navController: NavController) {

    val context = LocalContext.current
    val versionName = remember { getAppVersion(context) }
    var showDialog by remember { mutableStateOf(false) }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {

        Column {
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
                        contentDescription = "Settings",
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = context.resources.getString(R.string.settings),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 20.sp,
                    color = Color.White
                )

            }
            Text(
                text = context.resources.getString(R.string.share),
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 16.dp),
                style = MaterialTheme.typography.titleMedium,
                fontSize = 20.sp
            )

            RoundedBorderTextView(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                context.resources.getString(R.string.share_smart_noter),
                R.drawable.settings_share_icon
            ) {
                shareAppButton(context)
            }

            Text(
                text = context.resources.getString(R.string.support),
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 16.dp),
                style = MaterialTheme.typography.titleMedium,
                fontSize = 20.sp
            )

            val items = listOf(
                TextObject(context.resources.getString(R.string.language), R.drawable.settings_language_icon),
                TextObject(context.resources.getString(R.string.email_support), R.drawable.settings_email_icon),
                TextObject(context.resources.getString(R.string.privacy_policy), R.drawable.settings_privacy_icon),
                TextObject(context.resources.getString(R.string.terms_of_service), R.drawable.settings_terms_icon),
                TextObject(context.resources.getString(R.string.like_us_rate_us), R.drawable.settings_rate_icon),
                TextObject(context.resources.getString(R.string.version), R.drawable.settings_version_icon)
            )
            IconTextListBlock(modifier = Modifier.padding(horizontal = 32.dp), items, versionName) {
                when (it.name) {
                    context.resources.getString(R.string.privacy_policy) -> {
                        val browserIntent = Intent(
                            Intent.ACTION_VIEW,
                            "https://sites.google.com/view/connect-apps-privacy-policy/home".toUri()
                        )
                        context.startActivity(browserIntent)
                    }

                    context.resources.getString(R.string.terms_of_service) -> {
                        val browserIntent = Intent(
                            Intent.ACTION_VIEW,
                            "https://sites.google.com/view/connect-apps-privacy-policy/home".toUri()
                        )
                        context.startActivity(browserIntent)
                    }

                    context.resources.getString(R.string.email_support) -> {
                        val sendIntent: Intent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_EMAIL, arrayOf("info@connect-techno.com"))
                            putExtra(Intent.EXTRA_SUBJECT, "Feedback")
                            type = "message/rfc822" // Mime type for email
                        }
                        context.startActivity(sendIntent)
                    }

                    context.resources.getString(R.string.language) -> {
                        navController.navigate(Screen.LanguageScreen.route)
                    }

                    context.resources.getString(R.string.like_us_rate_us) -> {
                        showDialog = true
                    }
                }
            }
        }

    }

    if (showDialog) {
        ratingPopUp(
            onDismiss = { showDialog = false },
            context,
            navController
        )
    }
}
