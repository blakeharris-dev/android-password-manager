package dev.blakeharris.credential.add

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
import dev.blakeharris.designsystem.component.state.LoadingContent
import dev.blakeharris.designsystem.component.state.SuccessContent
import dev.blakeharris.designsystem.preview.PreviewContent
import dev.blakeharris.designsystem.theme.AppTheme
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay

@Composable
internal fun AddCredentialScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AddCredentialViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.onScreenViewed()
    }

    LaunchedEffect(state) {
        if (state is AddCredentialUiState.Saved) {
            delay(1_200.milliseconds)
            onBackClick()
        }
    }

    AddCredentialContent(
        state = state,
        modifier = modifier,
        onStateChange = viewModel::onUpdateForm,
        onBackClick = {
            viewModel.onBackClicked()
            onBackClick()
        },
        onConfirmClick = {
            viewModel.onConfirmClick()
            viewModel.onSubmitForm()
        }
    )
}

@Composable
internal fun AddCredentialContent(
    state: AddCredentialUiState,
    modifier: Modifier = Modifier,
    onStateChange: (CredentialFormState) -> Unit = {},
    onBackClick: () -> Unit = {},
    onConfirmClick: () -> Unit = {}
) {
    CredentialScaffold(
        onNavIconClick = onBackClick,
        onFabClick = onConfirmClick,
        fabEnabled = state is AddCredentialUiState.Editing,
        fabVisible = state !is AddCredentialUiState.Saved,
        modifier = modifier
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when (state) {
            is AddCredentialUiState.Editing -> CredentialContent(
                state = state.formState,
                onStateChange = onStateChange,
                heading = { AddCredentialContentHeading() },
                modifier = contentModifier,
                error = state.error
            )

            is AddCredentialUiState.Saving -> LoadingContent(contentModifier)

            AddCredentialUiState.Saved -> SuccessContent(
                text = stringResource(R.string.credential_saved),
                modifier = contentModifier
            )
        }
    }
}

@Composable
private fun AddCredentialContentHeading() {
    ContentHeading(
        title = stringResource(R.string.add_credential),
        subtitle = stringResource(R.string.add_a_new_credential_to_your_vault),
        modifier = Modifier.padding(16.dp)
    )
}

@Composable
@PreviewContent
internal fun AddCredentialPreview(@PreviewParameter(AddCredentialUiStateProvider::class) state: AddCredentialUiState) {
    AppTheme {
        Surface {
            AddCredentialContent(
                state = state,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

internal class AddCredentialUiStateProvider : PreviewParameterProvider<AddCredentialUiState> {
    override val values: Sequence<AddCredentialUiState>
        get() = sequenceOf(
            AddCredentialUiState.Saved,
            AddCredentialUiState.Editing(),
            AddCredentialUiState.Editing(error = "Password missing"),
            AddCredentialUiState.Saving(CredentialFormState())
        )
}
