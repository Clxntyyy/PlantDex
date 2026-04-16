package com.example.plantdex.ui.screens

import android.Manifest
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import com.example.plantdex.navigation.Screen
import com.example.plantdex.ui.components.PlantDexButton
import com.example.plantdex.ui.theme.ForestGreen
import com.example.plantdex.viewmodel.ScanViewModel
import com.google.mlkit.vision.common.InputImage
import java.nio.ByteBuffer
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanScreen(
    navController: NavController,
    viewModel: ScanViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val cameraExecutor: ExecutorService = remember { Executors.newSingleThreadExecutor() }
    val isIdentifying by viewModel.isIdentifying.collectAsState()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var imageCapture: ImageCapture? by remember { mutableStateOf(null) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            hasCameraPermission = granted
        }
    )

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        if (hasCameraPermission) {
            CameraPreview(
                modifier = Modifier.fillMaxSize(),
                onImageCaptureCreated = { imageCapture = it }
            )

            // Scanning Overlay
            ScanningOverlay(isIdentifying = isIdentifying)

            // Top Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.3f), CircleShape)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }

                Text(
                    text = "Scan Plant",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                )

                IconButton(
                    onClick = { /* Toggle Flash */ },
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.3f), CircleShape)
                ) {
                    Icon(Icons.Default.FlashOn, contentDescription = "Flash", tint = Color.White)
                }
            }

            // Bottom Controls
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isIdentifying) "Identifying plant..." else "Center the plant in the frame",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { navController.navigate(Screen.Library.route) },
                        modifier = Modifier
                            .size(56.dp)
                            .background(Color.White.copy(alpha = 0.2f), CircleShape)
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = "Gallery", tint = Color.White)
                    }

                    // Capture Button
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.3f))
                            .padding(6.dp)
                    ) {
                        Surface(
                            onClick = {
                                if (!isIdentifying) {
                                    val capture = imageCapture ?: return@Surface
                                    capture.takePicture(
                                        cameraExecutor,
                                        object : ImageCapture.OnImageCapturedCallback() {
                                            @ExperimentalGetImage
                                            override fun onCaptureSuccess(image: ImageProxy) {
                                                val mediaImage = image.image
                                                if (mediaImage != null) {
                                                    val inputImage = InputImage.fromMediaImage(
                                                        mediaImage,
                                                        image.imageInfo.rotationDegrees
                                                    )
                                                    viewModel.classifyImage(inputImage) { plantName ->
                                                        if (plantName != null) {
                                                            navController.navigate(Screen.PlantDetail.createRoute(plantName))
                                                        } else {
                                                            val bitmap = imageProxyToBitmap(image)
                                                            if (bitmap != null) {
                                                                viewModel.identifyWithFallback(bitmap) { fallbackName ->
                                                                    if (fallbackName != null) {
                                                                        navController.navigate(Screen.PlantDetail.createRoute(fallbackName))
                                                                    } else {
                                                                        Log.d("ScanScreen", "Identification failed.")
                                                                    }
                                                                }
                                                            }
                                                        }
                                                        image.close()
                                                    }
                                                } else {
                                                    image.close()
                                                }
                                            }

                                            override fun onError(exception: ImageCaptureException) {
                                                Log.e("ScanScreen", "Capture failed", exception)
                                            }
                                        }
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxSize(),
                            shape = CircleShape,
                            color = Color.White,
                            enabled = !isIdentifying
                        ) {
                            if (isIdentifying) {
                                CircularProgressIndicator(
                                    modifier = Modifier.padding(16.dp),
                                    color = ForestGreen,
                                    strokeWidth = 3.dp
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = { /* Switch Camera */ },
                        modifier = Modifier
                            .size(56.dp)
                            .background(Color.White.copy(alpha = 0.2f), CircleShape)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.LibraryBooks, contentDescription = "Library", tint = Color.White)
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "Camera permission is required to identify plants",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                PlantDexButton(
                    text = "Grant Permission",
                    onClick = { launcher.launch(Manifest.permission.CAMERA) }
                )
            }
        }
    }
}

@Composable
fun ScanningOverlay(isIdentifying: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "scanning")
    val scanLineY by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanLine"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawWithContent {
                drawContent()
                // Semi-transparent overlay with a clear hole in the middle
                val boxSize = size.minDimension * 0.75f
                val left = (size.width - boxSize) / 2
                val top = (size.height - boxSize) / 2
                
                // Dim everything else
                drawRect(Color.Black.copy(alpha = 0.5f))
                
                // Clear the middle box
                clipRect(
                    left = left,
                    top = top,
                    right = left + boxSize,
                    bottom = top + boxSize,
                    clipOp = androidx.compose.ui.graphics.ClipOp.Difference
                ) {
                    drawRect(Color.Transparent, blendMode = BlendMode.Clear)
                }
            }
    ) {
        // Frame corners
        Box(
            modifier = Modifier
                .size(size = (LocalContext.current.resources.displayMetrics.widthPixels / LocalContext.current.resources.displayMetrics.density * 0.75).dp)
                .align(Alignment.Center)
                .border(2.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
        )

        // Animated scan line
        if (isIdentifying) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(2.dp)
                    .align(Alignment.Center)
                    .offset(y = ((-0.5f + scanLineY) * (LocalContext.current.resources.displayMetrics.widthPixels / LocalContext.current.resources.displayMetrics.density * 0.75)).dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, ForestGreen, Color.Transparent)
                        )
                    )
            )
        }
    }
}


private fun imageProxyToBitmap(image: ImageProxy): Bitmap? {
    val buffer: ByteBuffer = image.planes[0].buffer
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)
    return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
}

@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
    scaleType: PreviewView.ScaleType = PreviewView.ScaleType.FILL_CENTER,
    onImageCaptureCreated: (ImageCapture) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply {
                this.scaleType = scaleType
            }
            
            val preview = Preview.Builder().build().also {
                it.surfaceProvider = previewView.surfaceProvider
            }
            
            val imageCapture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()
            
            onImageCaptureCreated(imageCapture)
            
            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
            
            try {
                cameraProviderFuture.get().unbindAll()
                cameraProviderFuture.get().bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    preview,
                    imageCapture
                )
            } catch (e: Exception) {
                Log.e("CameraPreview", "Use case binding failed", e)
            }
            
            previewView
        }
    )
}