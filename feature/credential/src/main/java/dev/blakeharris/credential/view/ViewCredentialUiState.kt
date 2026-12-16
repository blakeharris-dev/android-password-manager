package dev.blakeharris.credential.view

import dev.blakeharris.credential.component.CredentialFormState

internal sealed interface ViewCredentialUiState {
    data class Success(val formState: CredentialFormState) : ViewCredentialUiState
    data object Loading : ViewCredentialUiState
    data class Error(val message: String? = null) : ViewCredentialUiState
}
