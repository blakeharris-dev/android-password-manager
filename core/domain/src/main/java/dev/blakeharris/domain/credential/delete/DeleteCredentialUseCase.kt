package dev.blakeharris.domain.credential.delete

import dev.blakeharris.data.CredentialRepository
import kotlinx.coroutines.CancellationException

/**
 * Deletes a credential by its ID.
 */
fun interface DeleteCredentialUseCase {
    suspend operator fun invoke(id: String): DeleteCredentialResult
}

/**
 * Concrete implementation of [DeleteCredentialUseCase].
 */
@Suppress("TooGenericExceptionCaught")
internal class DeleteCredentialUseCaseImpl(private val credentials: CredentialRepository) : DeleteCredentialUseCase {
    override suspend fun invoke(id: String): DeleteCredentialResult = try {
        if (credentials.deleteById(id)) {
            DeleteCredentialResult.Success
        } else {
            DeleteCredentialResult.NotFound
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        DeleteCredentialResult.Failure(e)
    }
}
