package dev.blakeharris.credential.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.blakeharris.analytics.AnalyticsLogger
import dev.blakeharris.common.utils.IdGenerator
import dev.blakeharris.credential.add.AddCredentialAnalytics.addCredentialScreenViewed
import dev.blakeharris.credential.add.AddCredentialAnalytics.backButtonClicked
import dev.blakeharris.credential.add.AddCredentialAnalytics.confirmButtonClicked
import dev.blakeharris.credential.component.CredentialFormState
import dev.blakeharris.data.CredentialRepository
import dev.blakeharris.model.Credential
import dev.blakeharris.model.CredentialSecrets
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
internal class AddCredentialViewModel @Inject constructor(
    private val analyticsLogger: AnalyticsLogger,
    private val credentials: CredentialRepository,
    private val identity: IdGenerator
) : ViewModel() {
    private val _state = MutableStateFlow<AddCredentialUiState>(AddCredentialUiState.Editing())
    val state: StateFlow<AddCredentialUiState> = _state.asStateFlow()

    @Suppress("TooGenericExceptionCaught")
    fun onSubmitForm() {
        val editing = _state.value as? AddCredentialUiState.Editing ?: return
        val form = editing.formState

        _state.value = AddCredentialUiState.Saving(form)

        viewModelScope.launch {
            val timestamp = System.currentTimeMillis()

            try {
                credentials.add(
                    Credential(
                        id = identity.newId(),
                        name = form.name.trim(),
                        createdAt = timestamp,
                        lastUpdated = timestamp,
                        secrets = CredentialSecrets(
                            username = form.username.trim(),
                            emailAddress = form.emailAddress.trim(),
                            password = form.password,
                            servicePin = form.servicePin.takeIf(String::isNotEmpty),
                            twoFactorEnabled = form.twoFactorEnabled,
                            notes = form.notes.takeIf(String::isNotEmpty)
                        )
                    )
                )

                _state.value = AddCredentialUiState.Saved
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _state.value = AddCredentialUiState.Editing(
                    formState = form,
                    error = exception.message ?: "Unable to save credential."
                )
            }
        }
    }

    fun onUpdateForm(formState: CredentialFormState) {
        val currentState = _state.value
        if (currentState is AddCredentialUiState.Editing) {
            _state.value = currentState.copy(formState = formState)
        }
    }

    fun onScreenViewed() {
        analyticsLogger.addCredentialScreenViewed()
    }

    fun onConfirmClick() {
        analyticsLogger.confirmButtonClicked()
    }

    fun onBackClicked() {
        analyticsLogger.backButtonClicked()
    }
}
