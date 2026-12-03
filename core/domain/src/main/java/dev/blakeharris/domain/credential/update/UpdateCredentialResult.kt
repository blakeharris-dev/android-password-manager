package dev.blakeharris.domain.credential.update

import dev.blakeharris.domain.validation.CredentialField
import dev.blakeharris.domain.validation.FieldError

/**
 * Outcome of [UpdateCredentialUseCase].
 */
sealed interface UpdateCredentialResult {
    /**
     * Credential updated.
     */
    data class Success(val id: String) : UpdateCredentialResult

    /**
     * One or more fields failed validation. Nothing was updated.
     */
    data class Invalid(val errors: Map<CredentialField, FieldError>) : UpdateCredentialResult

    /**
     * Another credential uses this name, ignoring case. Nothing was updated.
     */
    data object DuplicateName : UpdateCredentialResult

    /**
     * No credential has the provided ID.
     */
    data object NotFound : UpdateCredentialResult

    /**
     * Updating failed for another reason.
     */
    data class Failure(val cause: Throwable) : UpdateCredentialResult
}
