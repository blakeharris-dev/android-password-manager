package dev.blakeharris.domain.credential.update

import dev.blakeharris.common.utils.Clock
import dev.blakeharris.data.CredentialRepository
import dev.blakeharris.data.DuplicateCredentialNameException
import dev.blakeharris.domain.validation.CredentialValidator
import dev.blakeharris.model.Credential
import dev.blakeharris.model.CredentialSecrets
import kotlinx.coroutines.CancellationException

/**
 * Validates and updates an existing credential.
 */
fun interface UpdateCredentialUseCase {
    /**
     * @param id The identifier of the credential to update
     * @param name The name of the credential, normalised, may be unchanged.
     * @param secrets The credential's secrets, normalised
     */
    suspend operator fun invoke(id: String, name: String, secrets: CredentialSecrets): UpdateCredentialResult
}

/**
 * Concrete implementation of [UpdateCredentialUseCase].
 */
@Suppress("TooGenericExceptionCaught", "ReturnCount")
internal class UpdateCredentialUseCaseImpl(private val credentials: CredentialRepository, private val clock: Clock) :
    UpdateCredentialUseCase {
    override suspend fun invoke(id: String, name: String, secrets: CredentialSecrets): UpdateCredentialResult {
        val errors = CredentialValidator.validate(name, secrets)
        if (errors.isNotEmpty()) {
            return UpdateCredentialResult.Invalid(errors)
        }

        return try {
            val existing = credentials.getSealedById(id)
                ?: return UpdateCredentialResult.NotFound

            if (credentials.isNameTaken(name, id)) {
                return UpdateCredentialResult.DuplicateName
            }

            val credential = Credential(
                id = id,
                name = name,
                createdAt = existing.createdAt,
                lastUpdated = clock.nowMillis(),
                secrets = secrets
            )

            if (credentials.update(credential)) {
                UpdateCredentialResult.Success(id)
            } else {
                UpdateCredentialResult.NotFound
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: DuplicateCredentialNameException) {
            UpdateCredentialResult.DuplicateName
        } catch (e: Exception) {
            UpdateCredentialResult.Failure(e)
        }
    }
}
