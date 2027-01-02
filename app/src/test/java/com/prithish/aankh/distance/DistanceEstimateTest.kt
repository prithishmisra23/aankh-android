package com.prithish.aankh.distance

import com.prithish.aankh.ui.face.FaceBox
import org.junit.Assert.assertEquals
import org.junit.Test

class DistanceEstimateTest {

    // A face 14 cm wide seen through a camera with a 1200 px focal length:
    // 14 * 1200 = 16800 px-cm.
    private val calibration = Calibration(16800f)

    @Test
    fun `a 420 px wide face is 40 cm away`() {
        assertEquals(40f, distanceCm(420f, calibration), 0.01f)
    }

    @Test
    fun `the default 35 cm limit shows a 480 px wide face`() {
        assertEquals(35f, distanceCm(480f, calibration), 0.01f)
    }

    @Test
    fun `a face twice as wide is half as far`() {
        val near = distanceCm(840f, calibration)
        val far = distanceCm(420f, calibration)

        assertEquals(far / 2f, near, 0.01f)
    }

    @Test
    fun `a small face far from the camera is far away`() {
        assertEquals(80f, distanceCm(210f, calibration), 0.01f)
    }

    @Test
    fun `a zero width face reads as no distance, not as zero centimetres`() {
        // A collapsed box is a detector miss, not a face pressed against the screen.
        assertEquals(Float.POSITIVE_INFINITY, distanceCm(0f, calibration), 0f)
    }

    @Test
    fun `a negative or unset width reads as no distance`() {
        assertEquals(Float.POSITIVE_INFINITY, distanceCm(-12f, calibration), 0f)
        assertEquals(Float.POSITIVE_INFINITY, distanceCm(Float.NaN, calibration), 0f)
    }

    @Test
    fun `an infinite width reads as no distance`() {
        assertEquals(Float.POSITIVE_INFINITY, distanceCm(Float.POSITIVE_INFINITY, calibration), 0f)
    }

    @Test
    fun `a half width face box on a 720 px frame is 46 cm away`() {
        // Box 0.25 to 0.75 of the frame: 0.5 * 720 = 360 px, and 16800 / 360 = 46.7 cm.
        val face = FaceBox(left = 0.25f, top = 0.2f, right = 0.75f, bottom = 0.8f)

        assertEquals(46.67f, distanceCm(face, frameWidthPx = 720f, calibration = calibration), 0.01f)
    }

    @Test
    fun `the face box overload agrees with the pixel width function`() {
        val face = FaceBox(left = 0.1f, top = 0.2f, right = 0.4f, bottom = 0.6f)

        assertEquals(
            distanceCm(0.3f * 1080f, calibration),
            distanceCm(face, frameWidthPx = 1080f, calibration = calibration),
            0.001f
        )
    }

    @Test
    fun `a box with no width or an unknown frame width reads as no distance`() {
        val empty = FaceBox(left = 0.5f, top = 0.2f, right = 0.5f, bottom = 0.8f)
        val face = FaceBox(left = 0.25f, top = 0.2f, right = 0.75f, bottom = 0.8f)

        assertEquals(Float.POSITIVE_INFINITY, distanceCm(empty, 720f, calibration), 0f)
        assertEquals(Float.POSITIVE_INFINITY, distanceCm(face, 0f, calibration), 0f)
    }
}
