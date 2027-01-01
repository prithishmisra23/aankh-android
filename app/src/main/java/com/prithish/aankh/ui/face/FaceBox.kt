package com.prithish.aankh.ui.face

/**
 * One detected face as a rectangle in the upright camera frame, with each edge
 * given as a fraction of the frame size: 0f is the left or top edge, 1f the right
 * or bottom edge. Fractions keep the box free of any screen size.
 *
 * Pure Kotlin on purpose: no Android imports, so it is unit tested on the JVM.
 */
data class FaceBox(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    /** Width of the face as a fraction of the frame width. */
    val width: Float get() = right - left

    /** Height of the face as a fraction of the frame height. */
    val height: Float get() = bottom - top
}

/** A face box in preview-view pixels, ready to be drawn. */
data class FaceRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
)

/** What the analyzer reports for one camera frame: its shape and the faces in it. */
data class FaceFrame(
    /** Upright frame width / height, e.g. 0.75f for a 3:4 portrait frame. */
    val frameAspect: Float,
    val faces: List<FaceBox>
)

/**
 * Map a [FaceBox] from frame fractions onto the preview view.
 *
 * The preview fills the view the FILL_CENTER way: the frame is scaled so its
 * smaller side matches the view and the extra is cropped evenly from both ends.
 * The front camera preview is a mirror image, so the box is flipped left to right.
 *
 * @param frameAspect upright frame width / height.
 * @param viewWidth preview view width in pixels.
 * @param viewHeight preview view height in pixels.
 * @param mirrored true for the front camera, whose preview is mirrored.
 */
fun faceBoxToView(
    box: FaceBox,
    frameAspect: Float,
    viewWidth: Float,
    viewHeight: Float,
    mirrored: Boolean = true
): FaceRect {
    require(frameAspect > 0f) { "frameAspect must be positive, was $frameAspect" }

    // Frame height is taken as 1; only the aspect ratio matters for the scaling.
    val frameWidth = frameAspect
    val frameHeight = 1f
    val scale = maxOf(viewWidth / frameWidth, viewHeight / frameHeight)
    val offsetX = (viewWidth - frameWidth * scale) / 2f
    val offsetY = (viewHeight - frameHeight * scale) / 2f

    // Mirroring swaps the left and right edges of the box as well as their side.
    val left = if (mirrored) 1f - box.right else box.left
    val right = if (mirrored) 1f - box.left else box.right

    return FaceRect(
        left = offsetX + left * frameWidth * scale,
        top = offsetY + box.top * frameHeight * scale,
        right = offsetX + right * frameWidth * scale,
        bottom = offsetY + box.bottom * frameHeight * scale
    )
}
