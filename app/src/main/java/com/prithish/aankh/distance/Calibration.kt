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

    companion object {

        /** Typical adult face width, temple to temple, in centimetres. */
        const val DEFAULT_FACE_WIDTH_CM = 14f

        /**
         * Build a calibration from a camera's focal length in pixels and the
         * width of the face it is looking at.
         *
         * Focal length in pixels is the frame width in pixels divided by twice
         * the tangent of half the horizontal field of view. Camera2 reports the
         * field of view, so the two together give the constant without measuring
         * anything: 16800 px-cm for a 1200 px focal length and a 14 cm face.
         */
        fun fromFocalLength(
            focalLengthPx: Float,
            faceWidthCm: Float = DEFAULT_FACE_WIDTH_CM
        ): Calibration {
            require(focalLengthPx > 0f && focalLengthPx.isFinite()) {
                "focalLengthPx must be positive, was $focalLengthPx"
            }
            require(faceWidthCm > 0f && faceWidthCm.isFinite()) {
                "faceWidthCm must be positive, was $faceWidthCm"
            }

            return Calibration(focalLengthPx * faceWidthCm)
        }

        /**
         * Build a calibration from a face measured at a distance the user can
         * state, as the calibration screen does: hold the phone at arm's length
         * and say how far that is. A 420 px face at 40 cm gives 16800 px-cm.
         */
        fun fromKnownDistance(faceWidthPx: Float, distanceCm: Float): Calibration {
            require(faceWidthPx > 0f && faceWidthPx.isFinite()) {
                "faceWidthPx must be positive, was $faceWidthPx"
            }
            require(distanceCm > 0f && distanceCm.isFinite()) {
                "distanceCm must be positive, was $distanceCm"
            }

            return Calibration(faceWidthPx * distanceCm)
        }
    }
}
