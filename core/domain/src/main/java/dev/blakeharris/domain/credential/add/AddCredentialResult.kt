package dev.blakeharris.domain.credential.add

import dev.blakeharris.domain.validation.CredentialField
import dev.blakeharris.domain.validation.FieldError

/**
 * Outcome of [AddCredentialUseCase].
 */
sealed interface AddCredentialResult {
    /**
     * Credential stored. [id] is its new identifier.
     */
    data class Success(val id: String) : AddCredentialResult

    /**
     * One or more fields failed validation. Nothing was stored.
     */
    data class Invalid(val errors: Map<CredentialField, FieldError>) : AddCredentialResult

    /**
     * Another credential uses this name, ignoring case. Nothing was stored.
     */
    data object DuplicateName : AddCredentialResult

    /**
     * Storage failed for another reason.
     */
    data class Failure(val cause: Throwable) : AddCredentialResult
}
