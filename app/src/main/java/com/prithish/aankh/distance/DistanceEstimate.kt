package com.prithish.aankh.distance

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
