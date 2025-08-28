package com.cixiidae.heterogeneous.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cixiidae.heterogeneous.viewmodels.CameraFinderViewModel

@Composable
fun CameraFinderScreen(viewModel: CameraFinderViewModel = viewModel()) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            hasCameraPermission = isGranted
        }
    )

    // Request permission once when the composable enters the composition
    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val cameraCount by viewModel.cameraCount.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    // Remember the PreviewView instance to ensure it's stable across recompositions
    val previewView = remember {
        PreviewView(context).apply {
            // This ensures the preview is scaled to fit the view, not stretched or cropped.
            scaleType = PreviewView.ScaleType.FIT_CENTER
        }
    }

    if (hasCameraPermission) {
        // Initialize the camera as soon as permission is granted and the view is ready
        LaunchedEffect(Unit) {
            viewModel.initializeCamera(lifecycleOwner, previewView.surfaceProvider)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp) // Add padding around the preview
        ) {
            AndroidView(
                factory = { previewView },
                modifier = Modifier.fillMaxSize()
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "Cameras Found: $cameraCount")
                Button(onClick = {
                    viewModel.switchCamera(lifecycleOwner, previewView.surfaceProvider)
                }) {
                    Text("Switch Camera")
                }
            }
        }
    } else {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Camera permission is required.")
                Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                    Text("Grant Permission")
                }
            }
        }
    }
}
