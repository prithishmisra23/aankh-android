package com.prithish.aankh.ui.camera

import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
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
import com.prithish.aankh.ui.face.FaceAnalyzer
import com.prithish.aankh.ui.face.FaceFrame
import com.prithish.aankh.ui.face.aankhFaceDetector
import java.util.concurrent.Executors

/**
 * Preview and analysis must share one aspect ratio: the face box is mapped onto
 * the view assuming the preview shows exactly the analysed frame. 4:3 is the
 * ratio nearly every front camera supports.
 */
private val FaceFrameResolution: ResolutionSelector = ResolutionSelector.Builder()
    .setAspectRatioStrategy(AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY)
    .build()

/**
 * The front camera preview, drawn by CameraX in a [PreviewView].
 * It fills whatever space [modifier] gives it.
 *
 * The preview is bound to the current lifecycle owner, so CameraX opens the
 * camera when the screen starts and closes it when the screen pauses.
 * Each frame also goes to ML Kit face detection; [onFaces] is called with the
 * faces of every analysed frame, and with null when the camera stops.
 * [onError] is called when the front camera cannot be opened (busy, no front
 * camera, permission lost); the preview stays black in that case.
 */
@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
    onError: (Throwable) -> Unit = {},
    onFaces: (FaceFrame?) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnError by rememberUpdatedState(onError)
    val currentOnFaces by rememberUpdatedState(onFaces)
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
        val mainExecutor = ContextCompat.getMainExecutor(context)
        // One background thread for analysis keeps frame work off the UI thread.
        val analysisExecutor = Executors.newSingleThreadExecutor()
        val detector = aankhFaceDetector()
        val analyzer = FaceAnalyzer(detector) { frame -> currentOnFaces(frame) }
        var cameraProvider: ProcessCameraProvider? = null

        cameraProviderFuture.addListener(
            {
                try {
                    val provider = cameraProviderFuture.get()
                    cameraProvider = provider

                    val preview = Preview.Builder()
                        .setResolutionSelector(FaceFrameResolution)
                        .build()
                        .also { preview ->
                            preview.setSurfaceProvider(previewView.surfaceProvider)
                        }

                    // KEEP_ONLY_LATEST drops a frame the detector has not reached yet,
                    // so analysis never builds up a queue behind the camera.
                    val analysis = ImageAnalysis.Builder()
                        .setResolutionSelector(FaceFrameResolution)
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                    analysis.setAnalyzer(analysisExecutor, analyzer)

                    provider.unbindAll()
                    provider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_FRONT_CAMERA,
                        preview,
                        analysis
                    )
                } catch (error: Exception) {
                    currentOnError(error)
                }
            },
            mainExecutor
        )

        // Leaving the screen (or pausing) must let go of the camera, the detector and the thread.
        onDispose {
            cameraProvider?.unbindAll()
            analysisExecutor.shutdown()
            detector.close()
            currentOnFaces(null)
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}
