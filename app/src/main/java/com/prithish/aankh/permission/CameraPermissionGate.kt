package com.prithish.aankh.permission

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

/**
 * Shows the rationale screen until CAMERA is granted, then draws [content].
 *
 * A fresh install explains the permission, then asks Android for CAMERA once.
 * A denial shows a clear message; a "don't ask again" denial points to Settings,
 * and the gate re-checks when the user comes back from there.
 */
@Composable
fun CameraPermissionGate(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }

    var hasPermission by remember { mutableStateOf(context.hasCameraPermission()) }
    var hasAsked by rememberSaveable { mutableStateOf(false) }
    var shouldShowRationale by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        hasAsked = true
        shouldShowRationale = !granted &&
            activity?.shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) == true
    }

    // Coming back from Settings: re-read the permission so the gate can open.
    val lifecycle = activity?.lifecycle
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasPermission = context.hasCameraPermission()
            }
        }
        lifecycle?.addObserver(observer)
        onDispose { lifecycle?.removeObserver(observer) }
    }

    val state = permissionUiState(
        hasPermission = hasPermission,
        hasAsked = hasAsked,
        shouldShowRationale = shouldShowRationale
    )

    when (state) {
        PermissionUiState.Granted -> content()
        PermissionUiState.Explain,
        PermissionUiState.Denied,
        PermissionUiState.DeniedPermanently -> PermissionRationaleScreen(
            state = state,
            onAllow = { launcher.launch(Manifest.permission.CAMERA) },
            onOpenSettings = { context.openAppSettings() },
            modifier = modifier
        )
    }
}
