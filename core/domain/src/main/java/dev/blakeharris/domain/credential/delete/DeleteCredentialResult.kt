package dev.blakeharris.domain.credential.delete

/**
 * Outcome of [DeleteCredentialUseCase].
 */
sealed interface DeleteCredentialResult {
    /**
     * Credential deleted.
     */
    data object Success : DeleteCredentialResult

    /**
     * Credential wasn't found.
     */
    data object NotFound : DeleteCredentialResult

    /**
     * Deletion failed for another reason.
     */
    data class Failure(val cause: Throwable) : DeleteCredentialResult
}
