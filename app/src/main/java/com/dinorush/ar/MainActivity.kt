package com.dinorush.ar

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

enum class StartMode { POSTER, FLOOR }

sealed interface Screen {
    data object Welcome : Screen
    data class Ar(val mode: StartMode) : Screen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { DinoApp() }
    }
}

@Composable
fun DinoApp() {
    val context = LocalContext.current
    var screen by remember { mutableStateOf<Screen>(Screen.Welcome) }
    var pendingMode by remember { mutableStateOf(StartMode.POSTER) }

    val cameraPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) screen = Screen.Ar(pendingMode)
        else Toast.makeText(context, "Camera access is needed to show the dinosaur.", Toast.LENGTH_LONG).show()
    }

    fun startAr(mode: StartMode) {
        pendingMode = mode
        val has = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (has) screen = Screen.Ar(mode) else cameraPermission.launch(Manifest.permission.CAMERA)
    }

    var sharedPhoto by remember { mutableStateOf<Uri?>(null) }

    when (val s = screen) {
        Screen.Welcome -> WelcomeScreen(onStart = ::startAr)
        is Screen.Ar -> Box(Modifier.fillMaxSize()) {
            // The AR session keeps running underneath the share sheet, so "Take another"
            // returns to the same dinosaur instead of starting over.
            BackHandler { if (sharedPhoto != null) sharedPhoto = null else screen = Screen.Welcome }
            ArScreen(
                startMode = s.mode,
                onClose = { screen = Screen.Welcome },
                onPhoto = { uri -> sharedPhoto = uri }
            )
            sharedPhoto?.let { uri -> ShareScreen(photo = uri, onBack = { sharedPhoto = null }) }
        }
    }
}
