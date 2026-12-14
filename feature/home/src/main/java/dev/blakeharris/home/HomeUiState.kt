package dev.blakeharris.home

import dev.blakeharris.model.CredentialPreview

internal sealed interface HomeUiState {
    data class Success(val previews: List<CredentialPreview>) : HomeUiState
    data object Empty : HomeUiState
    data object Loading : HomeUiState
    data object Error : HomeUiState
}
