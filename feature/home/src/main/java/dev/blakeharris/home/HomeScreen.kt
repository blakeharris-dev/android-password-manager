package dev.blakeharris.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import dev.blakeharris.designsystem.component.state.ErrorContent
import dev.blakeharris.designsystem.component.state.InfoContent
import dev.blakeharris.designsystem.component.state.LoadingContent
import dev.blakeharris.designsystem.preview.PreviewContent
import dev.blakeharris.designsystem.theme.AppTheme
import dev.blakeharris.home.component.CredentialCard
import dev.blakeharris.home.component.HomeScaffold
import dev.blakeharris.model.CredentialPreview

@Composable
internal fun HomeScreen(
    modifier: Modifier = Modifier,
    onAddCredentialClick: () -> Unit = {},
    onViewCredentialClick: (String) -> Unit = {},
    onEditCredentialClick: (String) -> Unit = {},
    onDeleteCredentialClick: (String) -> Unit = {},
    onSettingsClick: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.onScreenViewed() }

    HomeScreenContent(
        state = state,
        modifier = modifier,
        onAddCredentialClick = {
            viewModel.onAddCredentialClicked()
            onAddCredentialClick()
        },
        onViewCredentialClick = { credentialId ->
            viewModel.onViewCredentialClicked()
            onViewCredentialClick(credentialId)
        },
        onEditCredentialClick = { credentialId ->
            viewModel.onEditCredentialClicked()
            onEditCredentialClick(credentialId)
        },
        onDeleteCredentialClick = { credentialId ->
            viewModel.onDeleteCredentialClicked()
            onDeleteCredentialClick(credentialId)
        },
        onSettingsClick = {
            viewModel.onSettingsClicked()
            onSettingsClick()
        }
    )
}

@Composable
internal fun HomeScreenContent(
    state: HomeUiState,
    modifier: Modifier = Modifier,
    onAddCredentialClick: () -> Unit = {},
    onViewCredentialClick: (String) -> Unit = {},
    onEditCredentialClick: (String) -> Unit = {},
    onDeleteCredentialClick: (String) -> Unit = {},
    onSettingsClick: () -> Unit = {}
) {
    HomeScaffold(
        onSettingsClick = onSettingsClick,
        onFabClick = onAddCredentialClick,
        modifier = modifier
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when (state) {
            HomeUiState.Loading -> LoadingContent(modifier = contentModifier)

            HomeUiState.Empty -> InfoContent(
                text = stringResource(R.string.no_credentials_saved),
                modifier = contentModifier
            )

            HomeUiState.Error -> ErrorContent(
                text = stringResource(R.string.unable_to_retrieve_credential_previews),
                modifier = contentModifier
            )

            is HomeUiState.Success -> {
                LazyColumn(
                    modifier = contentModifier,
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.previews) {
                        CredentialCard(
                            preview = it,
                            onViewClick = { onViewCredentialClick(it.id) },
                            onEditClick = { onEditCredentialClick(it.id) },
                            onDeleteClick = { onDeleteCredentialClick(it.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
@PreviewContent
internal fun HomeScreenContentPreview(@PreviewParameter(HomeUiStateProvider::class) state: HomeUiState) {
    AppTheme {
        Surface {
            HomeScreenContent(
                state = state,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

internal class HomeUiStateProvider : PreviewParameterProvider<HomeUiState> {
    override val values: Sequence<HomeUiState>
        get() = sequenceOf(
            HomeUiState.Loading,
            HomeUiState.Empty,
            HomeUiState.Error,
            HomeUiState.Success(
                listOf(
                    CredentialPreview("1", "Test Credential", 5000L, 1000L),
                    CredentialPreview("2", "Test Credential 2", 5000L, 5000L)
                )
            )
        )
}
