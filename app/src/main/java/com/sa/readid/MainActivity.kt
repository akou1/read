package com.sa.readid

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import android.widget.Toast
import com.sa.readid.ui.screens.ResultScreen
import com.sa.readid.ui.screens.ScanScreen
import com.sa.readid.ui.screens.StartScreen
import com.sa.readid.ui.theme.ReadIDTheme

class MainActivity : ComponentActivity() {

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startApp()
        } else {
            Toast.makeText(this, "❌ يجب منح صلاحية الكاميرا", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
    }

    private fun startApp() {
        setContent {
            ReadIDTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    var currentScreen by remember { mutableStateOf("start") }
    var docNumber by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }

    when (currentScreen) {
        "start" -> StartScreen(
            onStartScanClicked = {
                currentScreen = "scan"
            }
        )
        "scan" -> ScanScreen(
            onMrzDetected = { doc, birth, expiry ->
                docNumber = doc
                birthDate = birth
                expiryDate = expiry
                currentScreen = "result"
            }
        )
        "result" -> ResultScreen(
            docNum = docNumber,
            dob = birthDate,
            expDate = expiryDate,
            onFinishClicked = {
                currentScreen = "start"
            }
        )
    }
}