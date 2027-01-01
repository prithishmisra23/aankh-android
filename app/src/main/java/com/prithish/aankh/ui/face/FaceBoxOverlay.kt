package com.prithish.aankh.ui.face

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.prithish.aankh.R
import com.prithish.aankh.ui.theme.AankhAmber

/**
 * Draws one box per detected face over the camera preview.
 *
 * [frame] is null before the first frame is analysed; a frame with no faces
 * draws nothing, so the box disappears when the face leaves. The canvas is
 * laid out over the whole preview, so its pixel size is the preview view's.
 */
@Composable
fun FaceBoxOverlay(
    frame: FaceFrame?,
    modifier: Modifier = Modifier
) {
    val hasFace = frame?.faces?.isNotEmpty() == true
    val description = stringResource(R.string.face_detected)

    Canvas(
        modifier = if (hasFace) {
            modifier.semantics { contentDescription = description }
        } else {
            modifier
        }
    ) {
        val current = frame ?: return@Canvas
        val stroke = 3.dp.toPx()

        current.faces.forEach { box ->
            val rect = faceBoxToView(
                box = box,
                frameAspect = current.frameAspect,
                viewWidth = size.width,
                viewHeight = size.height,
                mirrored = true
            )
            drawRect(
                color = AankhAmber,
                topLeft = Offset(rect.left, rect.top),
                size = Size(rect.right - rect.left, rect.bottom - rect.top),
                style = Stroke(width = stroke)
            )
        }
    }
}
