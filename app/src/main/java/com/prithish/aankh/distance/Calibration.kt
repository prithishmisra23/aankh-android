package com.prithish.aankh.distance

/**
 * What Aankh needs to turn a face width in pixels into a distance in centimetres.
 *
 * A pinhole camera draws an object of width W cm at D cm as W * focal / D pixels,
 * so the face width in pixels times the distance it was seen from is one fixed
 * number for a given camera and face. That number is [pxCm], measured in
 * pixel-centimetres, and it is the only thing a calibration has to store.
 *
 * Pure Kotlin on purpose: no Android imports, so it is unit tested on the JVM.
 */
data class Calibration(val pxCm: Float) {

    init {
        require(pxCm > 0f && pxCm.isFinite()) { "pxCm must be positive, was $pxCm" }
    }
}
