package com.cixiidae.heterogeneous.viewmodels

import android.app.Application
import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.util.Log
import androidx.camera.camera2.interop.Camera2Interop
import androidx.camera.camera2.interop.ExperimentalCamera2Interop
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

@OptIn(ExperimentalCamera2Interop::class)
class CameraFinderViewModel(application: Application) : AndroidViewModel(application) {

    private val _cameraCount = MutableStateFlow(0)
    val cameraCount = _cameraCount.asStateFlow()

    private val _currentCameraIndex = MutableStateFlow(0)
    val currentCameraIndex = _currentCameraIndex.asStateFlow()

    private var cameraProvider: ProcessCameraProvider? = null
    // This list will hold the unique IDs of every physical camera found.
    private var physicalCameraIds: List<String> = emptyList()
    // This map will link each physical camera to its parent logical camera.
    private val physicalToLogicalCameraMap = mutableMapOf<String, String>()

    fun initializeCamera(lifecycleOwner: LifecycleOwner, surfaceProvider: Preview.SurfaceProvider) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(getApplication())
        cameraProviderFuture.addListener({
            cameraProvider = cameraProviderFuture.get()
            fetchAllPhysicalCameras()
            if (physicalCameraIds.isNotEmpty()) {
                bindCameraPreview(lifecycleOwner, surfaceProvider)
            }
        }, ContextCompat.getMainExecutor(getApplication()))
    }

    private fun fetchAllPhysicalCameras() {
        val cameraManager = getApplication<Application>().getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val uniquePhysicalIds = mutableSetOf<String>()

        try {
            // Iterate through all logical cameras known to the system.
            for (logicalCameraId in cameraManager.cameraIdList) {
                val characteristics = cameraManager.getCameraCharacteristics(logicalCameraId)
                val capabilities = characteristics.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES)

                // Check if this logical camera is a group of physical cameras.
                if (capabilities != null && capabilities.contains(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_LOGICAL_MULTI_CAMERA)) {
                    val physicalIds = characteristics.physicalCameraIds
                    uniquePhysicalIds.addAll(physicalIds)
                    // Map each physical camera back to its logical parent.
                    for (physicalId in physicalIds) {
                        physicalToLogicalCameraMap[physicalId] = logicalCameraId
                    }
                } else {
                    // This is a standalone physical camera.
                    uniquePhysicalIds.add(logicalCameraId)
                    physicalToLogicalCameraMap[logicalCameraId] = logicalCameraId
                }
            }
        } catch (e: Exception) {
            Log.e("CameraFinderViewModel", "Error fetching physical cameras.", e)
            // Fallback to the simple list if the advanced method fails.
            physicalCameraIds = cameraManager.cameraIdList.toList()
            _cameraCount.value = physicalCameraIds.size
            return
        }

        physicalCameraIds = uniquePhysicalIds.toList().sorted()
        _cameraCount.value = physicalCameraIds.size
        Log.d("CameraFinderViewModel", "Discovered physical cameras: $physicalCameraIds")
    }

    private fun bindCameraPreview(lifecycleOwner: LifecycleOwner, surfaceProvider: Preview.SurfaceProvider) {
        if (physicalCameraIds.isEmpty()) return

        cameraProvider?.unbindAll()

        // 1. Get the specific physical camera we want to view.
        val targetPhysicalId = physicalCameraIds[_currentCameraIndex.value]
        // 2. Find the logical camera that contains our target physical camera.
        val logicalCameraId = physicalToLogicalCameraMap[targetPhysicalId]

        if (logicalCameraId == null) {
            Log.e("CameraFinderViewModel", "Could not find a logical camera for physical ID: $targetPhysicalId")
            return
        }

        // 3. Create a Preview use case and tell it to stream from our target physical lens.
        val previewBuilder = Preview.Builder()
        Camera2Interop.Extender(previewBuilder).setPhysicalCameraId(targetPhysicalId)
        val preview = previewBuilder.build().also {
            it.setSurfaceProvider(surfaceProvider)
        }

        // 4. Select the parent logical camera.
        val cameraSelector = CameraSelector.Builder()
            .addCameraFilter { cameraInfos ->
                cameraInfos.filter {
                    // Find the logical camera that CameraX knows about.
                    androidx.camera.camera2.interop.Camera2CameraInfo.from(it).cameraId == logicalCameraId
                }
            }
            .build()

        try {
            // 5. Bind the logical camera, and the preview will automatically use the physical lens we specified.
            cameraProvider?.bindToLifecycle(
                lifecycleOwner,
                cameraSelector,
                preview
            )
            Log.d("CameraFinderViewModel", "Binding logical camera '$logicalCameraId' to show physical camera '$targetPhysicalId'")
        } catch (exc: Exception) {
            Log.e("CameraFinderViewModel", "Use case binding failed", exc)
        }
    }

    fun switchCamera(lifecycleOwner: LifecycleOwner, surfaceProvider: Preview.SurfaceProvider) {
        if (_cameraCount.value > 1) {
            _currentCameraIndex.value = (_currentCameraIndex.value + 1) % _cameraCount.value
            bindCameraPreview(lifecycleOwner, surfaceProvider)
        }
    }
}
