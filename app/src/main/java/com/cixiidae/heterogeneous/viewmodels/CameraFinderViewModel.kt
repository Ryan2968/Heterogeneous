package com.cixiidae.heterogeneous.viewmodels

import android.app.Application
import android.util.Rational
import androidx.camera.core.AspectRatio
import androidx.camera.core.CameraInfo
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.Executor

class CameraFinderViewModel(application: Application) : AndroidViewModel(application) {

    private val _cameraCount = MutableStateFlow(0)
    val cameraCount = _cameraCount.asStateFlow()

    private val _currentCameraIndex = MutableStateFlow(0)
    val currentCameraIndex = _currentCameraIndex.asStateFlow()

    private var cameraProvider: ProcessCameraProvider? = null
    private var availableCameras: List<CameraInfo> = emptyList()

    fun initializeCamera(lifecycleOwner: LifecycleOwner, surfaceProvider: Preview.SurfaceProvider) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(getApplication())
        cameraProviderFuture.addListener({
            cameraProvider = cameraProviderFuture.get()
            fetchAvailableCameras()
            if (availableCameras.isNotEmpty()) {
                bindCameraPreview(lifecycleOwner, surfaceProvider)
            }
        }, ContextCompat.getMainExecutor(getApplication()))
    }

    private fun fetchAvailableCameras() {
        cameraProvider?.let {
            // Use the official CameraX API to get available camera information
            availableCameras = it.availableCameraInfos
            _cameraCount.value = availableCameras.size
        }
    }

    private fun bindCameraPreview(lifecycleOwner: LifecycleOwner, surfaceProvider: Preview.SurfaceProvider) {
        if (availableCameras.isEmpty()) return

        cameraProvider?.unbindAll()

        val preview = Preview.Builder()
            // Set the target aspect ratio to maintain consistency
            .setTargetAspectRatio(AspectRatio.RATIO_16_9)
            .build()
            .also {
                it.setSurfaceProvider(surfaceProvider)
            }

        // Select the camera based on the current index
        val cameraSelector = CameraSelector.Builder()
            .addCameraFilter { cameras ->
                // Filter the list to select the specific camera by its index
                val selectedCamera = arrayListOf<CameraInfo>()
                if (cameras.size > _currentCameraIndex.value) {
                    selectedCamera.add(cameras[_currentCameraIndex.value])
                }
                selectedCamera
            }
            .build()

        try {
            cameraProvider?.bindToLifecycle(
                lifecycleOwner,
                cameraSelector,
                preview
            )
        } catch (exc: Exception) {
            // Handle exceptions, e.g., camera in use
        }
    }

    fun switchCamera(lifecycleOwner: LifecycleOwner, surfaceProvider: Preview.SurfaceProvider) {
        if (_cameraCount.value > 1) {
            // Cycle through the available cameras
            _currentCameraIndex.value = (_currentCameraIndex.value + 1) % _cameraCount.value
            bindCameraPreview(lifecycleOwner, surfaceProvider)
        }
    }
}
