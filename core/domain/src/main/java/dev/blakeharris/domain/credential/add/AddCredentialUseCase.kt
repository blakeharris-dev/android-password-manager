package dev.blakeharris.domain.credential.add

import dev.blakeharris.common.utils.Clock
import dev.blakeharris.common.utils.IdGenerator
import dev.blakeharris.data.CredentialRepository
import dev.blakeharris.data.DuplicateCredentialNameException
import dev.blakeharris.domain.validation.CredentialValidator
import dev.blakeharris.model.Credential
import dev.blakeharris.model.CredentialSecrets
import kotlinx.coroutines.CancellationException

/**
 * Validates and stores a new credential, assigning it an ID and capturing timestamps.
 */
fun interface AddCredentialUseCase {
    /**
     * @param name The name of the credential, normalised.
     * @param secrets The credential's secrets, normalised.
     */
    suspend operator fun invoke(name: String, secrets: CredentialSecrets): AddCredentialResult
}

/**
 * Concrete implementation of [AddCredentialUseCase].
 */
@Suppress("TooGenericExceptionCaught", "ReturnCount")
internal class AddCredentialUseCaseImpl(
    private val credentials: CredentialRepository,
    private val identity: IdGenerator,
    private val clock: Clock
) : AddCredentialUseCase {
    override suspend fun invoke(name: String, secrets: CredentialSecrets): AddCredentialResult {
        val errors = CredentialValidator.validate(name, secrets)
        if (errors.isNotEmpty()) {
            return AddCredentialResult.Invalid(errors)
        }

        return try {
            if (credentials.isNameTaken(name)) {
                return AddCredentialResult.DuplicateName
            }

            val now = clock.nowMillis()
            val credential = Credential(
                id = identity.newId(),
                name = name,
                createdAt = now,
                lastUpdated = now,
                secrets = secrets
            )
            credentials.add(credential)
            AddCredentialResult.Success(credential.id)
        } catch (e: CancellationException) {
            throw e
        } catch (_: DuplicateCredentialNameException) {
            AddCredentialResult.DuplicateName
        } catch (e: Exception) {
            AddCredentialResult.Failure(e)
        }
    }
}
