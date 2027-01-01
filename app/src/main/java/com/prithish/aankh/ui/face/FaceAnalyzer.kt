package com.prithish.aankh.ui.face

import android.graphics.Rect
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetector
import com.google.mlkit.vision.face.FaceDetectorOptions

/**
 * The on-device face detector Aankh uses: fast mode, no landmarks, no
 * classification — only the face box is needed. The model ships inside the app,
 * so detection runs offline and no frame leaves the phone.
 */
fun aankhFaceDetector(): FaceDetector =
    FaceDetection.getClient(
        FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
            .setMinFaceSize(0.15f)
            .build()
    )

/**
 * Runs [detector] on each camera frame and reports the faces it finds as
 * [FaceFrame]s in upright frame fractions.
 *
 * One frame in, one [FaceFrame] out: a frame with no face reports an empty
 * list, so a box on screen clears as soon as the face leaves. ML Kit delivers
 * its task listeners on the main thread, so [onFrame] can write Compose state.
 */
class FaceAnalyzer(
    private val detector: FaceDetector,
    private val onFrame: (FaceFrame) -> Unit
) : ImageAnalysis.Analyzer {

    override fun analyze(image: ImageProxy) {
        val mediaImage = image.image
        if (mediaImage == null) {
            image.close()
            return
        }

        val rotation = image.imageInfo.rotationDegrees
        // ML Kit reports boxes on the upright frame, so its sides swap on a quarter turn.
        val quarterTurn = rotation == 90 || rotation == 270
        val uprightWidth = if (quarterTurn) image.height else image.width
        val uprightHeight = if (quarterTurn) image.width else image.height
        val frameAspect = uprightWidth.toFloat() / uprightHeight.toFloat()

        val input = InputImage.fromMediaImage(mediaImage, rotation)

        detector.process(input)
            .addOnSuccessListener { faces ->
                onFrame(
                    FaceFrame(
                        frameAspect = frameAspect,
                        faces = faces.map { it.boundingBox.toFaceBox(uprightWidth, uprightHeight) }
                    )
                )
            }
            .addOnFailureListener {
                // A dropped frame is no reason to leave an old box on screen.
                onFrame(FaceFrame(frameAspect = frameAspect, faces = emptyList()))
            }
            .addOnCompleteListener { image.close() }
    }
}

/** Turn an ML Kit pixel box into frame fractions, kept inside the frame. */
private fun Rect.toFaceBox(frameWidth: Int, frameHeight: Int): FaceBox =
    FaceBox(
        left = (left.toFloat() / frameWidth).coerceIn(0f, 1f),
        top = (top.toFloat() / frameHeight).coerceIn(0f, 1f),
        right = (right.toFloat() / frameWidth).coerceIn(0f, 1f),
        bottom = (bottom.toFloat() / frameHeight).coerceIn(0f, 1f)
    )
