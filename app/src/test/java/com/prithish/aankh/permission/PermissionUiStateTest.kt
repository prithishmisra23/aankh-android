package com.prithish.aankh.permission

import org.junit.Assert.assertEquals
import org.junit.Test

class PermissionUiStateTest {

    @Test
    fun `fresh install explains before asking`() {
        assertEquals(
            PermissionUiState.Explain,
            permissionUiState(hasPermission = false, hasAsked = false, shouldShowRationale = false)
        )
    }

    @Test
    fun `granted wins over every other fact`() {
        assertEquals(
            PermissionUiState.Granted,
            permissionUiState(hasPermission = true, hasAsked = true, shouldShowRationale = false)
        )
        assertEquals(
            PermissionUiState.Granted,
            permissionUiState(hasPermission = true, hasAsked = false, shouldShowRationale = true)
        )
    }

    @Test
    fun `denied once shows the message and allows asking again`() {
        assertEquals(
            PermissionUiState.Denied,
            permissionUiState(hasPermission = false, hasAsked = true, shouldShowRationale = true)
        )
    }

    @Test
    fun `denied with dont ask again points to settings`() {
        assertEquals(
            PermissionUiState.DeniedPermanently,
            permissionUiState(hasPermission = false, hasAsked = true, shouldShowRationale = false)
        )
    }
}
