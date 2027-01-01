package com.prithish.aankh.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.prithish.aankh.R
import com.prithish.aankh.ui.camera.CameraPreview
import com.prithish.aankh.ui.face.FaceBoxOverlay
import com.prithish.aankh.ui.face.FaceFrame

/**
 * Home screen: the front camera preview fills the screen, with a box drawn
 * over every face the detector finds. The distance guard builds on this in later steps.
 */
@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    var cameraFailed by remember { mutableStateOf(false) }
    var attempt by remember { mutableIntStateOf(0) }
    var faceFrame by remember { mutableStateOf<FaceFrame?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        key(attempt) {
            CameraPreview(
                modifier = Modifier.fillMaxSize(),
                onError = {
                    cameraFailed = true
                    faceFrame = null
                },
                onFaces = { frame -> faceFrame = frame }
            )
        }

        // One box per face, over the preview; empty when no face is in view.
        FaceBoxOverlay(
            frame = faceFrame,
            modifier = Modifier.fillMaxSize()
        )

        // The Aankh name, over the preview.
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 24.dp)
                .background(
                    color = Color.Black.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(50)
                )
                .padding(horizontal = 16.dp, vertical = 6.dp)
        )

        if (cameraFailed) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.camera_error_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.camera_error_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = {
                        cameraFailed = false
                        attempt++
                    }
                ) {
                    Text(text = stringResource(R.string.camera_error_retry))
                }
            }
        }
    }
}
