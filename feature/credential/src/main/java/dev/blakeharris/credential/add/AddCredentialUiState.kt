package dev.blakeharris.credential.add

import dev.blakeharris.credential.component.CredentialFormState

internal sealed interface AddCredentialUiState {
    data class Editing(val formState: CredentialFormState = CredentialFormState(), val error: String? = null) :
        AddCredentialUiState

    data class Saving(val formState: CredentialFormState) : AddCredentialUiState

    data object Saved : AddCredentialUiState
}
