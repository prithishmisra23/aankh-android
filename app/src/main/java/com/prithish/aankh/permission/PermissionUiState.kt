package com.prithish.aankh.permission

/** What the camera permission gate should show right now. */
enum class PermissionUiState {
    /** CAMERA is granted; the app can go on to the Home screen. */
    Granted,

    /** First run: explain why the camera is needed before the system dialog appears. */
    Explain,

    /** Denied once: show a clear message and offer the system dialog again. */
    Denied,

    /** Denied with "don't ask again": only the app's Settings page can grant it now. */
    DeniedPermanently
}

/**
 * Pick the gate's screen from the three facts Android gives us.
 *
 * Pure Kotlin on purpose: no Android imports, so it is unit tested on the JVM.
 *
 * @param hasPermission CAMERA is currently granted.
 * @param hasAsked the system dialog has been shown at least once in this session.
 * @param shouldShowRationale Activity.shouldShowRequestPermissionRationale(CAMERA).
 */
fun permissionUiState(
    hasPermission: Boolean,
    hasAsked: Boolean,
    shouldShowRationale: Boolean
): PermissionUiState = when {
    hasPermission -> PermissionUiState.Granted
    !hasAsked -> PermissionUiState.Explain
    shouldShowRationale -> PermissionUiState.Denied
    else -> PermissionUiState.DeniedPermanently
}
