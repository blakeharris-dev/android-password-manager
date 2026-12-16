package dev.blakeharris.credential.view

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.blakeharris.analytics.AnalyticsLogger
import dev.blakeharris.credential.component.CredentialFormState
import dev.blakeharris.credential.view.ViewCredentialAnalytics.viewCredentialScreenViewed
import dev.blakeharris.crypto.CryptoService
import dev.blakeharris.data.CredentialRepository
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
internal class ViewCredentialViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val analyticsLogger: AnalyticsLogger,
    private val credentials: CredentialRepository,
    private val cryptoService: CryptoService
) : ViewModel() {
    private val _state = MutableStateFlow<ViewCredentialUiState>(ViewCredentialUiState.Loading)
    val state: StateFlow<ViewCredentialUiState> = _state.asStateFlow()

    private val credentialId = savedStateHandle.toRoute<ViewCredentialRoute>().credentialId

    init {
        viewModelScope.launch {
            _state.value = ViewCredentialUiState.Loading

            try {
                val sealed = credentials.getSealedById(credentialId)
                if (sealed == null) {
                    _state.value = ViewCredentialUiState.Error()
                    return@launch
                }

                val secrets = cryptoService.unseal(sealed)
                _state.value = ViewCredentialUiState.Success(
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
                _state.value = ViewCredentialUiState.Error()
            }
        }
    }

    fun onScreenViewed() {
        analyticsLogger.viewCredentialScreenViewed()
    }
}
