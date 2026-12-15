package dev.blakeharris.credential.edit

import dev.blakeharris.credential.component.CredentialFormState

internal sealed interface EditCredentialUiState {
    data class Editing(val formState: CredentialFormState = CredentialFormState(), val error: String? = null) :
        EditCredentialUiState

    data object Loading : EditCredentialUiState

    data object Saved : EditCredentialUiState

    data class Saving(val formState: CredentialFormState) : EditCredentialUiState

    data class Error(val message: String? = null) : EditCredentialUiState
}
