package dev.blakeharris.credential.view

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.blakeharris.credential.R
import dev.blakeharris.credential.component.CredentialContent
import dev.blakeharris.credential.component.CredentialFormState
import dev.blakeharris.credential.component.CredentialScaffold
import dev.blakeharris.designsystem.component.heading.ContentHeading
import dev.blakeharris.designsystem.component.state.ErrorContent
import dev.blakeharris.designsystem.component.state.LoadingContent
import dev.blakeharris.designsystem.preview.PreviewContent
import dev.blakeharris.designsystem.theme.AppTheme

@Composable
internal fun ViewCredentialScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ViewCredentialViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.onScreenViewed()
    }

    ViewCredentialContent(
        state = state,
        modifier = modifier,
        onBackClick = onBackClick
    )
}

@Composable
internal fun ViewCredentialContent(
    state: ViewCredentialUiState,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {}
) {
    CredentialScaffold(
        onNavIconClick = onBackClick,
        onFabClick = {},
        fabEnabled = false,
        fabVisible = false,
        modifier = modifier
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when (state) {
            is ViewCredentialUiState.Error -> ErrorContent(
                text = state.message ?: "Unable to retrieve credential."
            )

            ViewCredentialUiState.Loading -> LoadingContent(contentModifier)

            is ViewCredentialUiState.Success -> CredentialContent(
                state = state.formState,
                onStateChange = {},
                heading = { ViewCredentialContentHeading() },
                modifier = contentModifier,
                readOnly = true
            )
        }
    }
}

@Composable
private fun ViewCredentialContentHeading() {
    ContentHeading(
        title = stringResource(R.string.view_credential),
        subtitle = stringResource(R.string.here_is_your_requested_credential),
        modifier = Modifier.padding(16.dp)
    )
}

@Composable
@PreviewContent
internal fun ViewCredentialPreview(
    @PreviewParameter(ViewCredentialUiStateProvider::class) state: ViewCredentialUiState
) {
    AppTheme {
        Surface {
            ViewCredentialContent(
                state = state,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

internal class ViewCredentialUiStateProvider : PreviewParameterProvider<ViewCredentialUiState> {
    private val sampleCredential = CredentialFormState(
        name = "Example account",
        username = "jane.doe",
        emailAddress = "jane@example.com",
        password = "example-password",
        servicePin = "1234",
        twoFactorEnabled = true,
        notes = "Example notes"
    )

    override val values: Sequence<ViewCredentialUiState>
        get() = sequenceOf(
            ViewCredentialUiState.Loading,
            ViewCredentialUiState.Success(sampleCredential),
            ViewCredentialUiState.Error(message = "Unable to retrieve credential.")
        )
}
