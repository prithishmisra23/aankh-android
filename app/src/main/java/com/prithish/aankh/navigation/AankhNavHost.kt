package com.prithish.aankh.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.prithish.aankh.permission.CameraPermissionGate
import com.prithish.aankh.ui.home.HomeScreen

/** Every screen Aankh can show. New screens are added here as they are built. */
enum class AankhScreen(val route: String) {
    Home("home")
}

/**
 * Navigation stub: shows the single Home screen for now.
 * A real NavHost with per-screen routes replaces this once there is more than one screen.
 *
 * Everything behind the gate needs CAMERA, so the permission flow sits in front of it.
 */
@Composable
fun AankhNavHost(
    screen: AankhScreen = AankhScreen.Home,
    modifier: Modifier = Modifier
) {
    CameraPermissionGate(modifier = modifier) {
        when (screen) {
            AankhScreen.Home -> HomeScreen(modifier = modifier)
        }
    }
}
