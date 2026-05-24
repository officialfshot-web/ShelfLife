package com.kevin.shelflife.ui.screens

import android.Manifest
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import com.kevin.shelflife.data.model.PantryItem
import com.kevin.shelflife.ml.ExpiryDateScanner
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ScannerScreen(
    onClose: () -> Unit,
    onItemScanned: (PantryItem) -> Unit
) {
    val context = LocalContext.current
    val cameraPermission = rememberPermissionState(Manifest.permission.CAMERA)
    var isScanning by remember { mutableStateOf(false) }
    var scanResult by remember { mutableStateOf<ExpiryDateScanner.ScanResult?>(null) }
    var flashOn by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    val scanner = remember { ExpiryDateScanner(context) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        if (!cameraPermission.status.isGranted) {
            cameraPermission.launchPermissionRequest()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            cameraPermission.status.isGranted -> {
                CameraCaptureScreen(
                    flashOn = flashOn,
                    isScanning = isScanning,
                    onCapture = { bitmap ->
                        isScanning = true
                        cameraError = null
                        scope.launch {
                            try {
                                val result = scanner.scanBitmap(bitmap)
                                scanResult = result
                            } catch (e: Exception) {
                                Log.e("ScannerScreen", "OCR failed", e)
                                cameraError = "Could not read the label. Try again."
                            } finally {
                                isScanning = false
                            }
                        }
                    },
                    onCameraError = { cameraError = it }
                )
            }
            cameraPermission.status.shouldShowRationale -> {
                PermissionRationaleScreen(
                    onRequestPermission = { cameraPermission.launchPermissionRequest() },
                    onClose = onClose
                )
            }
            else -> {
                PermissionDeniedScreen(
                    onOpenSettings = { /* Could open settings intent */ },
                    onClose = onClose
                )
            }
        }

        // Overlay UI
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
                Text(
                    text = "Scan Expiry Date",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(onClick = { flashOn = !flashOn }) {
                    Icon(
                        imageVector = if (flashOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                        contentDescription = "Flash",
                        tint = Color.White
                    )
                }
            }

            // Center area - scanning guide or error
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                if (cameraError != null) {
                    Text(
                        text = cameraError!!,
                        color = Color(0xFFFFA726),
                        fontSize = 16.sp,
                        modifier = Modifier.padding(24.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(280.dp, 120.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                    )
                }
            }

            // Bottom controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AnimatedVisibility(visible = scanResult != null, enter = fadeIn(), exit = fadeOut()) {
                    scanResult?.let { result ->
                        ScanResultOverlay(
                            result = result,
                            onConfirm = { name, date ->
                                onItemScanned(
                                    PantryItem(
                                        name = name.ifEmpty { "Unknown Item" },
                                        expiryDate = date ?: (System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000),
                                        category = guessCategory(name)
                                    )
                                )
                            },
                            onDismiss = {
                                scanResult = null
                                cameraError = null
                            }
                        )
                    }
                }

                if (isScanning) {
                    CircularProgressIndicator(color = Color.White)
                }
            }
        }
    }
}

@Composable
fun CameraCaptureScreen(
    flashOn: Boolean,
    isScanning: Boolean,
    onCapture: (Bitmap) -> Unit,
    onCameraError: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }
    val imageCapture = remember { ImageCapture.Builder().build() }
    val scope = rememberCoroutineScope()

    DisposableEffect(flashOn) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }

            imageCapture.flashMode = if (flashOn) ImageCapture.FLASH_MODE_ON else ImageCapture.FLASH_MODE_OFF

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageCapture
                )
            } catch (e: Exception) {
                Log.e("CameraCapture", "Camera binding failed", e)
                onCameraError("Camera unavailable")
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            // Camera provider handles cleanup on lifecycle destruction
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize()
        )

        // Capture button overlay
        if (!isScanning) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.BottomCenter
            ) {
                IconButton(
                    onClick = {
                        val executor = ContextCompat.getMainExecutor(context)
                        val tempFile = File(context.cacheDir, "scan_${System.currentTimeMillis()}.jpg")
                        val outputOptions = ImageCapture.OutputFileOptions.Builder(tempFile).build()
                        imageCapture.takePicture(
                            outputOptions,
                            executor,
                            object : ImageCapture.OnImageSavedCallback {
                                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                                    val bitmap = BitmapFactory.decodeFile(tempFile.absolutePath)
                                    tempFile.delete()
                                    if (bitmap != null) {
                                        onCapture(bitmap)
                                    } else {
                                        onCameraError("Failed to process image")
                                    }
                                }

                                override fun onError(exception: ImageCaptureException) {
                                    Log.e("CameraCapture", "Capture failed", exception)
                                    tempFile.delete()
                                    onCameraError("Capture failed: ${exception.message}")
                                }
                            }
                        )
                    },
                    modifier = Modifier
                        .padding(bottom = 120.dp)
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                ) {
                    Icon(
                        imageVector = Icons.Default.Camera,
                        contentDescription = "Capture",
                        tint = Color.Black,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ScanResultOverlay(
    result: ExpiryDateScanner.ScanResult,
    onConfirm: (String, Long?) -> Unit,
    onDismiss: () -> Unit
) {
    var itemName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xCC1E1E1E))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (result.detectedDate != null) "Date detected!" else "No date found",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        if (result.detectedDate != null) {
            val dateStr = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault())
                .format(java.util.Date(result.detectedDate))
            Text(
                text = "Expires: $dateStr",
                color = Color(0xFF81C784),
                fontSize = 16.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        OutlinedTextField(
            value = itemName,
            onValueChange = { itemName = it },
            label = { Text("Item name", color = Color.White.copy(alpha = 0.7f)) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.weight(1f)
            ) {
                Text("Cancel", color = Color.White)
            }
            Button(
                onClick = { onConfirm(itemName, result.detectedDate) },
                modifier = Modifier.weight(1f)
            ) {
                Text("Add to Pantry")
            }
        }
    }
}

@Composable
fun PermissionRationaleScreen(onRequestPermission: () -> Unit, onClose: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Camera Permission Needed",
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "ShelfLife uses your camera to scan expiry dates on food items. No photos are saved.",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 15.sp
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onRequestPermission) {
            Text("Grant Permission")
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = onClose) {
            Text("Go Back", color = Color.White.copy(alpha = 0.7f))
        }
    }
}

@Composable
fun PermissionDeniedScreen(onOpenSettings: () -> Unit, onClose: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Camera Access Denied",
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "You\'ve denied camera access. You can still add items manually from the Pantry screen.",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 15.sp
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onClose) {
            Text("Go to Pantry")
        }
    }
}

private fun guessCategory(name: String): String {
    val lower = name.lowercase()
    return when {
        listOf("milk", "cheese", "yogurt", "butter", "cream", "egg").any { lower.contains(it) } -> "Dairy"
        listOf("chicken", "beef", "pork", "fish", "meat", "sausage").any { lower.contains(it) } -> "Meat"
        listOf("apple", "banana", "carrot", "lettuce", "tomato", "onion", "potato", "vegetable", "fruit").any { lower.contains(it) } -> "Produce"
        listOf("bread", "bagel", "croissant", "cake", "muffin").any { lower.contains(it) } -> "Bakery"
        listOf("pizza", "ice cream", "frozen", "nuggets").any { lower.contains(it) } -> "Frozen"
        listOf("juice", "soda", "water", "coffee", "tea", "wine").any { lower.contains(it) } -> "Beverages"
        else -> "Other"
    }
}
