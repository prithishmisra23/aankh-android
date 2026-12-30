package com.prithish.aankh.permission

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prithish.aankh.R
import com.prithish.aankh.ui.theme.AankhTheme

/**
 * Explains why Aankh needs the camera before the system dialog, and shows a clear
 * message once the user has denied it.
 *
 * @param state one of Explain, Denied or DeniedPermanently.
 * @param onAllow asks Android for CAMERA again (Explain and Denied).
 * @param onOpenSettings opens Aankh's page in system Settings (DeniedPermanently).
 */
@Composable
fun PermissionRationaleScreen(
    state: PermissionUiState,
    onAllow: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val permanentlyDenied = state == PermissionUiState.DeniedPermanently
    val title = when (state) {
        PermissionUiState.Denied, PermissionUiState.DeniedPermanently ->
            stringResource(R.string.permission_denied_title)
        else -> stringResource(R.string.permission_title)
    }
    val body = when (state) {
        PermissionUiState.Denied -> stringResource(R.string.permission_denied_body)
        PermissionUiState.DeniedPermanently -> stringResource(R.string.permission_denied_settings_body)
        else -> stringResource(R.string.permission_body)
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = if (permanentlyDenied) onOpenSettings else onAllow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(
                        if (permanentlyDenied) R.string.permission_open_settings
                        else R.string.permission_allow
                    )
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PermissionRationaleScreenPreview() {
    AankhTheme {
        PermissionRationaleScreen(
            state = PermissionUiState.Explain,
            onAllow = {},
            onOpenSettings = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PermissionDeniedPreview() {
    AankhTheme {
        PermissionRationaleScreen(
            state = PermissionUiState.DeniedPermanently,
            onAllow = {},
            onOpenSettings = {}
        )
    }
}
