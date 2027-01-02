package com.prithish.aankh.distance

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
}
