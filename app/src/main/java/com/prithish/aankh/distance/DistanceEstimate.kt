package com.prithish.aankh.distance

import com.prithish.aankh.ui.face.FaceBox

/**
 * Estimate how far the face is from the screen, in centimetres.
 *
 * A pinhole camera draws a face of width W cm at D cm as W * focal / D pixels,
 * so the distance is the calibration constant divided by the face width in pixels:
 * a wider face means a closer face, and the same face twice as wide is half as far.
 *
 * @param faceWidthPx width of the face box in pixels of the analysed frame.
 * @param calibration the camera's pixel-centimetre constant, see [Calibration].
 * @return the distance in centimetres, or [Float.POSITIVE_INFINITY] when there is
 *   no face width to measure from, which reads as "as far as we can tell".
 *
 * Pure Kotlin on purpose: no Android imports, so it is unit tested on the JVM.
 */
fun distanceCm(faceWidthPx: Float, calibration: Calibration): Float {
    // A frame with no face, or a box of zero width, says nothing about distance.
    // Infinity keeps the guard quiet instead of raising a false warning.
    if (!(faceWidthPx > 0f) || !faceWidthPx.isFinite()) return Float.POSITIVE_INFINITY

    return calibration.pxCm / faceWidthPx
}

/**
 * Estimate the distance of a detected face, measured straight from its box.
 *
 * A [FaceBox] width is a fraction of the frame width, so it is turned back into
 * pixels with the width of the upright analysed frame first. On a 720 px wide
 * frame a box 0.5 wide is a 360 px face.
 *
 * @param face the face box in frame fractions, as ML Kit reports it.
 * @param frameWidthPx width of the upright analysed frame in pixels.
 * @param calibration the camera's pixel-centimetre constant, see [Calibration].
 * @return the distance in centimetres, or [Float.POSITIVE_INFINITY] when the box
 *   has no width or the frame width is unknown.
 */
fun distanceCm(face: FaceBox, frameWidthPx: Float, calibration: Calibration): Float {
    if (!(frameWidthPx > 0f) || !frameWidthPx.isFinite()) return Float.POSITIVE_INFINITY

    return distanceCm(face.width * frameWidthPx, calibration)
}
