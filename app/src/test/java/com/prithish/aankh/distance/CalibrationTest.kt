package com.prithish.aankh.distance

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CalibrationTest {

    @Test
    fun `focal length times face width gives the constant`() {
        // 1200 px focal length and the default 14 cm face: 1200 * 14 = 16800 px-cm.
        val calibration = Calibration.fromFocalLength(1200f)

        assertEquals(16800f, calibration.pxCm, 0.01f)
        assertEquals(Calibration.DEFAULT_FACE_WIDTH_CM, 14f, 0f)
    }

    @Test
    fun `a narrower face gives a smaller constant`() {
        assertEquals(14400f, Calibration.fromFocalLength(1200f, 12f).pxCm, 0.01f)
    }

    @Test
    fun `a face measured at arm's length gives the same constant`() {
        // A 420 px wide face at 40 cm: 420 * 40 = 16800 px-cm, as from the focal length.
        val measured = Calibration.fromKnownDistance(faceWidthPx = 420f, distanceCm = 40f)

        assertEquals(16800f, measured.pxCm, 0.01f)
        assertEquals(Calibration.fromFocalLength(1200f).pxCm, measured.pxCm, 0.01f)
    }

    @Test
    fun `the calibrated constant reads the measured distance back`() {
        val calibration = Calibration.fromKnownDistance(faceWidthPx = 420f, distanceCm = 40f)

        assertEquals(40f, distanceCm(420f, calibration), 0.01f)
    }

    @Test
    fun `a constant that is zero, negative or not a number is rejected`() {
        assertThrows(IllegalArgumentException::class.java) { Calibration(0f) }
        assertThrows(IllegalArgumentException::class.java) { Calibration(-16800f) }
        assertThrows(IllegalArgumentException::class.java) { Calibration(Float.NaN) }
        assertThrows(IllegalArgumentException::class.java) { Calibration(Float.POSITIVE_INFINITY) }
    }

    @Test
    fun `a calibration from a bad focal length or face width is rejected`() {
        assertThrows(IllegalArgumentException::class.java) { Calibration.fromFocalLength(0f) }
        assertThrows(IllegalArgumentException::class.java) { Calibration.fromFocalLength(1200f, 0f) }
        assertThrows(IllegalArgumentException::class.java) {
            Calibration.fromKnownDistance(faceWidthPx = 0f, distanceCm = 40f)
        }
        assertThrows(IllegalArgumentException::class.java) {
            Calibration.fromKnownDistance(faceWidthPx = 420f, distanceCm = 0f)
        }
    }
}
