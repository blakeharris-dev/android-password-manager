package dev.blakeharris.credential.edit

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
import dev.blakeharris.designsystem.component.state.SuccessContent
import dev.blakeharris.designsystem.preview.PreviewContent
import dev.blakeharris.designsystem.theme.AppTheme
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay

@Composable
internal fun EditCredentialScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditCredentialViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.onScreenViewed()
    }

    LaunchedEffect(state) {
        if (state is EditCredentialUiState.Saved) {
            delay(1_200.milliseconds)
            onBackClick()
        }
    }

    EditCredentialContent(
        state = state,
        modifier = modifier,
        onStageChange = viewModel::onUpdateForm,
        onBackClick = {
            viewModel.onBackClick()
            onBackClick()
        },
        onConfirmClick = {
            viewModel.onConfirmClick()
            viewModel.onSubmitForm()
        }
    )
}

@Composable
internal fun EditCredentialContent(
    state: EditCredentialUiState,
    modifier: Modifier = Modifier,
    onStageChange: (CredentialFormState) -> Unit = {},
    onBackClick: () -> Unit = {},
    onConfirmClick: () -> Unit = {}
) {
    CredentialScaffold(
        onNavIconClick = onBackClick,
        onFabClick = onConfirmClick,
        fabEnabled = state is EditCredentialUiState.Editing,
        fabVisible = state !is EditCredentialUiState.Saved,
        modifier = modifier
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when (state) {
            is EditCredentialUiState.Editing -> CredentialContent(
                state = state.formState,
                onStateChange = onStageChange,
                heading = { EditCredentialContentHeading() },
                modifier = contentModifier,
                error = state.error
            )

            is EditCredentialUiState.Error -> ErrorContent(
                text = state.message ?: stringResource(R.string.unable_to_retrieve_credential),
                modifier = contentModifier
            )

            EditCredentialUiState.Loading,
            is EditCredentialUiState.Saving -> LoadingContent(contentModifier)

            EditCredentialUiState.Saved -> SuccessContent(
                text = stringResource(R.string.credential_updated),
                modifier = contentModifier
            )
        }
    }
}

@Composable
private fun EditCredentialContentHeading() {
    ContentHeading(
        title = stringResource(R.string.edit_credential),
        subtitle = stringResource(R.string.update_an_existing_credential_in_your_vault),
        modifier = Modifier.padding(16.dp)
    )
}

@Composable
@PreviewContent
internal fun EditCredentialPreview(
    @PreviewParameter(EditCredentialUiStateProvider::class) state: EditCredentialUiState
) {
    AppTheme {
        Surface {
            EditCredentialContent(
                state = state,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

internal class EditCredentialUiStateProvider : PreviewParameterProvider<EditCredentialUiState> {
    private val form = CredentialFormState(
        name = "Example account",
        username = "jane.doe",
        emailAddress = "jane@example.com",
        password = "example-password",
        servicePin = "1234",
        twoFactorEnabled = true,
        notes = "Example notes"
    )

    override val values: Sequence<EditCredentialUiState>
        get() = sequenceOf(
            EditCredentialUiState.Loading,
            EditCredentialUiState.Editing(formState = form),
            EditCredentialUiState.Editing(
                formState = form,
                error = "A credential with this name already exists."
            ),
            EditCredentialUiState.Saving(formState = form),
            EditCredentialUiState.Saved,
            EditCredentialUiState.Error(message = "Unable to retrieve credential.")
        )
}
