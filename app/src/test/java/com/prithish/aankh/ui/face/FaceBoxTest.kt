package com.prithish.aankh.ui.face

import org.junit.Assert.assertEquals
import org.junit.Test

class FaceBoxTest {

    @Test
    fun `tall view crops the frame sides and keeps the face centred`() {
        // 3:4 portrait frame on a 1080 x 2400 view: scale 2400, frame drawn 1800 wide.
        val rect = faceBoxToView(
            box = FaceBox(left = 0.4f, top = 0.3f, right = 0.6f, bottom = 0.5f),
            frameAspect = 0.75f,
            viewWidth = 1080f,
            viewHeight = 2400f,
            mirrored = false
        )

        assertEquals(360f, rect.left, 0.01f)
        assertEquals(720f, rect.right, 0.01f)
        assertEquals(720f, rect.top, 0.01f)
        assertEquals(1200f, rect.bottom, 0.01f)
    }

    @Test
    fun `wide view crops the frame top and bottom`() {
        // Same frame on a 2400 x 1080 view: scale 3200, frame drawn 3200 tall, cropped to 1080.
        val rect = faceBoxToView(
            box = FaceBox(left = 0f, top = 0f, right = 1f, bottom = 1f),
            frameAspect = 0.75f,
            viewWidth = 2400f,
            viewHeight = 1080f,
            mirrored = false
        )

        assertEquals(0f, rect.left, 0.01f)
        assertEquals(2400f, rect.right, 0.01f)
        assertEquals(-1060f, rect.top, 0.01f)
        assertEquals(2140f, rect.bottom, 0.01f)
    }

    @Test
    fun `front camera preview flips the box left to right`() {
        val box = FaceBox(left = 0.1f, top = 0.2f, right = 0.3f, bottom = 0.4f)

        val mirrored = faceBoxToView(
            box = box,
            frameAspect = 1f,
            viewWidth = 100f,
            viewHeight = 100f,
            mirrored = true
        )
        assertEquals(70f, mirrored.left, 0.01f)
        assertEquals(90f, mirrored.right, 0.01f)
        assertEquals(20f, mirrored.top, 0.01f)
        assertEquals(40f, mirrored.bottom, 0.01f)

        val plain = faceBoxToView(
            box = box,
            frameAspect = 1f,
            viewWidth = 100f,
            viewHeight = 100f,
            mirrored = false
        )
        assertEquals(10f, plain.left, 0.01f)
        assertEquals(30f, plain.right, 0.01f)
        assertEquals(20f, plain.top, 0.01f)
        assertEquals(40f, plain.bottom, 0.01f)
    }

    @Test
    fun `a face at the frame edge lands on the view edge`() {
        val rect = faceBoxToView(
            box = FaceBox(left = 0f, top = 0f, right = 1f, bottom = 1f),
            frameAspect = 1f,
            viewWidth = 100f,
            viewHeight = 100f,
            mirrored = false
        )

        assertEquals(0f, rect.left, 0.01f)
        assertEquals(0f, rect.top, 0.01f)
        assertEquals(100f, rect.right, 0.01f)
        assertEquals(100f, rect.bottom, 0.01f)
    }

    @Test
    fun `a mirrored full-frame box still covers the whole view`() {
        val rect = faceBoxToView(
            box = FaceBox(left = 0f, top = 0f, right = 1f, bottom = 1f),
            frameAspect = 0.75f,
            viewWidth = 1080f,
            viewHeight = 2400f,
            mirrored = true
        )

        assertEquals(-360f, rect.left, 0.01f)
        assertEquals(1440f, rect.right, 0.01f)
        assertEquals(0f, rect.top, 0.01f)
        assertEquals(2400f, rect.bottom, 0.01f)
    }

    @Test
    fun `a frame with no faces reports no faces`() {
        val frame = FaceFrame(frameAspect = 0.75f, faces = emptyList())

        assertEquals(0, frame.faces.size)
    }
}
