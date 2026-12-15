package dev.blakeharris.credential.edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.blakeharris.analytics.AnalyticsLogger
import dev.blakeharris.credential.component.CredentialFormState
import dev.blakeharris.credential.edit.EditCredentialAnalytics.backButtonClicked
import dev.blakeharris.credential.edit.EditCredentialAnalytics.confirmButtonClicked
import dev.blakeharris.credential.edit.EditCredentialAnalytics.editCredentialScreenViewed
import dev.blakeharris.crypto.CryptoService
import dev.blakeharris.data.CredentialRepository
import dev.blakeharris.domain.credential.update.UpdateCredentialResult
import dev.blakeharris.domain.credential.update.UpdateCredentialUseCase
import dev.blakeharris.domain.validation.CredentialField
import dev.blakeharris.model.CredentialSecrets
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
internal class EditCredentialViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val analyticsLogger: AnalyticsLogger,
    private val credentials: CredentialRepository,
    private val cryptoService: CryptoService,
    private val update: UpdateCredentialUseCase
) : ViewModel() {
    private val _state = MutableStateFlow<EditCredentialUiState>(EditCredentialUiState.Editing())
    val state: StateFlow<EditCredentialUiState> = _state.asStateFlow()

    private val credentialId = savedStateHandle.toRoute<EditCredentialRoute>().credentialId

    init {
        viewModelScope.launch {
            _state.value = EditCredentialUiState.Loading

            try {
                val sealed = credentials.getSealedById(credentialId)
                if (sealed == null) {
                    _state.value = EditCredentialUiState.Error("Credential not found.")
                    return@launch
                }

                val secrets = cryptoService.unseal(sealed)
                _state.value = EditCredentialUiState.Editing(
                    formState = CredentialFormState(
                        name = sealed.name,
                        username = secrets.username.orEmpty(),
                        emailAddress = secrets.emailAddress,
                        password = secrets.password,
                        servicePin = secrets.servicePin.orEmpty(),
                        twoFactorEnabled = secrets.twoFactorEnabled,
                        notes = secrets.notes.orEmpty()
                    )
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _state.value = EditCredentialUiState.Error("Unable to retrieve credential.")
            }
        }
    }

    fun onSubmitForm() {
        val editing = _state.value as? EditCredentialUiState.Editing ?: return
        val form = editing.formState
        _state.value = EditCredentialUiState.Saving(form)

        viewModelScope.launch {
            when (
                val result = update(
                    id = credentialId,
                    name = form.name.trim(),
                    secrets = CredentialSecrets(
                        username = form.username.trim().takeIf(String::isNotEmpty),
                        emailAddress = form.emailAddress.trim(),
                        password = form.password,
                        servicePin = form.servicePin.takeIf(String::isNotEmpty),
                        twoFactorEnabled = form.twoFactorEnabled,
                        notes = form.notes.trim().takeIf(String::isNotEmpty)
                    )
                )
            ) {
                UpdateCredentialResult.DuplicateName -> _state.value = EditCredentialUiState.Editing(
                    formState = form,
                    error = "A credential with this name already exists."
                )

                is UpdateCredentialResult.Failure -> _state.value = EditCredentialUiState.Editing(
                    formState = form,
                    error = result.cause.message
                        ?.takeIf(String::isNotBlank)
                        ?: "Unable to update credential."
                )

                is UpdateCredentialResult.Invalid -> {
                    val fields = result.errors.keys.joinToString {
                        when (it) {
                            CredentialField.NAME -> "name"
                            CredentialField.EMAIL_ADDRESS -> "email address"
                            CredentialField.PASSWORD -> "password"
                        }
                    }
                    _state.value = EditCredentialUiState.Editing(
                        formState = form,
                        error = "Please check: $fields."
                    )
                }

                UpdateCredentialResult.NotFound -> _state.value = EditCredentialUiState.Error(
                    message = "Credential no longer exists."
                )

                is UpdateCredentialResult.Success -> _state.value = EditCredentialUiState.Saved
            }
        }
    }

    fun onUpdateForm(formState: CredentialFormState) {
        val currentState = _state.value
        if (currentState is EditCredentialUiState.Editing) {
            _state.value = currentState.copy(formState = formState)
        }
    }

    fun onScreenViewed() {
        analyticsLogger.editCredentialScreenViewed()
    }

    fun onConfirmClick() {
        analyticsLogger.confirmButtonClicked()
    }

    fun onBackClick() {
        analyticsLogger.backButtonClicked()
    }
}
