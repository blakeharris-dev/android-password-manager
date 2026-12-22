package dev.blakeharris.permissions

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.blakeharris.designsystem.preview.PreviewContent
import dev.blakeharris.designsystem.theme.AppTheme
import dev.blakeharris.permissions.analytics.AnalyticsConsentContent
import dev.blakeharris.permissions.component.PermissionsScaffold

@Composable
internal fun PermissionsScreen(
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PermissionsViewModel = hiltViewModel()
) {}

@Composable
internal fun PermissionsScreenContent(modifier: Modifier = Modifier, onCloseClick: () -> Unit = {}) {
    PermissionsScaffold(
        onCloseClick = onCloseClick,
        modifier = modifier
    ) { innerPadding ->
        AnalyticsConsentContent(
            modifier = Modifier.padding(innerPadding),
            onAllowClick = {},
            onDenyClick = {},
            onPrivacyPolicyClick = {}
        )
    }
}

@Composable
@PreviewContent
internal fun PermissionsContentPreview() {
    AppTheme {
        Surface {
            PermissionsScreenContent(modifier = Modifier.fillMaxSize())
        }
    }
}
