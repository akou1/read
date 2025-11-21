package com.sa.readid.ui.screens

import android.Manifest
import android.content.Context
import android.util.Log
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.concurrent.Executors

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ScanScreen(
    onMrzDetected: (String, String, String) -> Unit
) {
    val context = LocalContext.current
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)
    var isScanning by remember { mutableStateOf(false) }
    var scanProgress by remember { mutableStateOf(0f) }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            cameraPermissionState.status.isGranted -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 🎯 مؤشر التقدم
                    if (isScanning) {
                        LinearProgressIndicator(
                            progress = scanProgress,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "جاري البحث عن MRZ...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    CameraView(
                        context = context,
                        onMrzDetected = onMrzDetected,
                        onScanStateChange = { scanning, progress ->
                            isScanning = scanning
                            scanProgress = progress
                        }
                    )
                }
            }

            cameraPermissionState.status.shouldShowRationale -> {
                PermissionDeniedContent {
                    cameraPermissionState.launchPermissionRequest()
                }
            }

            else -> {
                LaunchedEffect(Unit) {
                    cameraPermissionState.launchPermissionRequest()
                }
            }
        }
    }
}

@Composable
fun PermissionDeniedContent(onRequestPermission: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.CameraEnhance,
            contentDescription = "Camera Permission",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(80.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "صلاحية الكاميرا مطلوبة",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "يحتاج التطبيق إلى صلاحية الكاميرا لمسح رموز MRZ في بطاقات الهوية",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onRequestPermission,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("منح صلاحية الكاميرا", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun CameraView(
    context: Context,
    onMrzDetected: (String, String, String) -> Unit,
    onScanStateChange: (Boolean, Float) -> Unit = { _, _ -> }
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    val alreadyCaptured = remember { mutableStateOf(false) }
    val executor = remember { Executors.newSingleThreadExecutor() }
    var frameCount by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        // 🎯 بدء مؤشر التقدم تلقائياً
        onScanStateChange(true, 0.3f)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 🎯 تعليمات المسح
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "💡 تعليمات المسح",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text("• وجه الكاميرا نحو الجزء السفلي من البطاقة")
                Text("• تأكد من إضاءة جيدة ووضوح النص")
                Text("• حافظ على ثبات البطاقة أثناء المسح")
            }
        }

        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx)
                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                    val recognizer = TextRecognition.getClient(TextRecognizerOptions.Builder().build())

                    val analyzer = ImageAnalysis.Builder()
                        .setTargetResolution(android.util.Size(640, 480))
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build().also { analysis ->
                            analysis.setAnalyzer(executor) { imageProxy ->
                                frameCount++

                                // 🎯 تحديث مؤشر التقدم
                                val progress = (frameCount % 100) / 100f
                                onScanStateChange(true, 0.3f + progress * 0.7f)

                                val mediaImage = imageProxy.image
                                if (mediaImage != null && !alreadyCaptured.value) {
                                    val image = InputImage.fromMediaImage(
                                        mediaImage,
                                        imageProxy.imageInfo.rotationDegrees
                                    )
                                    recognizer.process(image)
                                        .addOnSuccessListener { visionText ->
                                            val mrzLines = visionText.textBlocks
                                                .flatMap { it.lines }
                                                .map { it.text.trim().replace(" ", "").replace("\n", "") }
                                                .filter { it.length == 30 && (it.contains("<<") || it.startsWith("ID") || it.startsWith("I<")) }

                                            if (mrzLines.size >= 3) {
                                                alreadyCaptured.value = true
                                                // 🎯 اكتمال المسح
                                                onScanStateChange(false, 1.0f)

                                                try {
                                                    val documentNumber = extractDocumentNumber(mrzLines[0])
                                                    val birthDate = mrzLines[1].substring(0, 6)
                                                    val expiryDate = mrzLines[1].substring(8, 14)

                                                    Log.d("MRZDetection", "✅ تم اكتشاف MRZ: $documentNumber, $birthDate, $expiryDate")

                                                    // 🎯 إشعار ناجح
                                                    showSuccessFeedback(context)

                                                    onMrzDetected(documentNumber, birthDate, expiryDate)
                                                } catch (e: Exception) {
                                                    Log.e("MRZDetection", "❌ خطأ في استخراج البيانات: ${e.message}")
                                                    onScanStateChange(false, 0f)
                                                }
                                            }
                                        }
                                        .addOnFailureListener {
                                            Log.e("MRZDetection", "❌ فشل تحليل الصورة")
                                        }
                                        .addOnCompleteListener {
                                            imageProxy.close()
                                        }
                                } else {
                                    imageProxy.close()
                                }
                            }
                        }

                    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        analyzer
                    )
                }, ContextCompat.getMainExecutor(ctx))

                previewView
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        )
    }
}

// 🎯 دالة لإظهار反馈 ناجح
private fun showSuccessFeedback(context: Context) {
    try {
        // اهتزاز عند النجاح
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as android.os.Vibrator?
        vibrator?.vibrate(100)

        // يمكن إضافة صوت هنا لاحقاً
        android.widget.Toast.makeText(context, "✅ تم اكتشاف MRZ بنجاح!", android.widget.Toast.LENGTH_SHORT).show()
    } catch (e: Exception) {
        Log.e("Feedback", "خطأ في إظهار التأثير: ${e.message}")
    }
}

private fun extractDocumentNumber(line1: String): String {
    return try {
        val docNumberPart = line1.substring(5, 14)
        Regex("\\d+").find(docNumberPart)?.value ?: ""
    } catch (e: Exception) {
        ""
    }
}