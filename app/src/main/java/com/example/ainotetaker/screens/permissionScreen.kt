package com.example.ainotetaker.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.ainotetaker.R
import com.example.ainotetaker.utils.AppPreferences
import com.example.ainotetaker.utils.MyApp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun PermissionScreen(navController: NavController) {

//    SetStatusBarColor(Color.White, darkIcons = true)

    val context = LocalContext.current
    val sdkInt = Build.VERSION.SDK_INT
    // Determine permissions based on Android version
    val permissions = if (sdkInt >= Build.VERSION_CODES.TIRAMISU) {
        listOf(
            Manifest.permission.CAMERA,
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_VIDEO,
            Manifest.permission.READ_MEDIA_AUDIO
        )
    } else {
        listOf(
            Manifest.permission.CAMERA,
            Manifest.permission.READ_EXTERNAL_STORAGE
        )
    }
    val multiplePermissionsState  = rememberMultiplePermissionsState(permissions)
    val preferenceManager = remember { AppPreferences(context) }
    val showOnboarding by remember { mutableStateOf(preferenceManager.onboardingCompleted) }

    LaunchedEffect(Unit) {
        multiplePermissionsState.launchMultiplePermissionRequest()
    }

    when {
        multiplePermissionsState.allPermissionsGranted -> {
            LaunchedEffect(Unit) {
                if(!showOnboarding){
                    navController.navigate("walkthrough") {
                        popUpTo("permission") { inclusive = true }
                    }
                } else {
                    navController.navigate("main") {
                        popUpTo("permission") { inclusive = true }
                    }
                }
            }
        }

        multiplePermissionsState.shouldShowRationale -> {
            PermissionRationaleUI(context,
                rationaleText =context.resources.getString(R.string.this_app_requires_camera_and_storage_access_to_function_properly),
                onRequest = { multiplePermissionsState.launchMultiplePermissionRequest() }
            )
        }

        else -> {
            PermissionSettingsUI(context,
                onOpenSettings = {
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", context.packageName, null)
                    }
                    context.startActivity(intent)
                }
            )
        }
    }
}

@Composable
fun PermissionRationaleUI(context: Context, rationaleText: String, onRequest: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(rationaleText, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRequest) {
            Text(context.resources.getString(R.string.grant_permissions))
        }
    }
}

@Composable
fun PermissionSettingsUI(context:Context,onOpenSettings: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(context.resources.getString(R.string.permission_is_permanantly))
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onOpenSettings) {
            Text(context.resources.getString(R.string.open_settings))
        }
    }
}