package com.prithish.aankh.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.prithish.aankh.ui.home.HomeScreen

/** Every screen Aankh can show. New screens are added here as they are built. */
enum class AankhScreen(val route: String) {
    Home("home")
}

/**
 * Navigation stub: shows the single Home screen for now.
 * A real NavHost with per-screen routes replaces this once there is more than one screen.
 */
@Composable
fun AankhNavHost(
    screen: AankhScreen = AankhScreen.Home,
    modifier: Modifier = Modifier
) {
    when (screen) {
        AankhScreen.Home -> HomeScreen(modifier = modifier)
    }
}
