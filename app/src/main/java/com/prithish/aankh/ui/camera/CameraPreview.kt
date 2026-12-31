package com.prithish.aankh.ui.camera

import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * The front camera preview, drawn by CameraX in a [PreviewView].
 * It fills whatever space [modifier] gives it.
 *
 * The preview is bound to the current lifecycle owner, so CameraX opens the
 * camera when the screen starts and closes it when the screen pauses.
 * [onError] is called when the front camera cannot be opened (busy, no front
 * camera, permission lost); the preview stays black in that case.
 */
@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
    onError: (Throwable) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnError by rememberUpdatedState(onError)
    val previewView = remember {
        PreviewView(context).apply {
            // Crop the middle of the frame so the preview fills the screen.
            scaleType = PreviewView.ScaleType.FILL_CENTER
            // COMPATIBLE works on every device, including emulators.
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    DisposableEffect(lifecycleOwner) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        var cameraProvider: ProcessCameraProvider? = null

        cameraProviderFuture.addListener(
            {
                try {
                    val provider = cameraProviderFuture.get()
                    cameraProvider = provider

                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                    provider.unbindAll()
                    provider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_FRONT_CAMERA,
                        preview
                    )
                } catch (error: Exception) {
                    currentOnError(error)
                }
            },
            executor
        )

        // Leaving the screen (or pausing) must let go of the camera.
        onDispose { cameraProvider?.unbindAll() }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}
