package dev.blakeharris.data

import dev.blakeharris.model.Credential
import dev.blakeharris.model.CredentialPreview
import dev.blakeharris.model.SealedCredential
import kotlinx.coroutines.flow.Flow

/**
 * Provides access to stored credential data.
 */
interface CredentialRepository {

    /**
     * Observes credential summaries.
     *
     * @return A flow that emits the latest previews whenever credential data changes.
     */
    fun previews(): Flow<List<CredentialPreview>>

    /**
     * Retrieves a credential, with its secrets still sealed, by its unique ID.
     *
     * @param id Unique identifier of the credential
     * @return The sealed credential or `null` if none exists
     */
    suspend fun getSealedById(id: String): SealedCredential?

    /**
     * Utility function to check if a credential other than [excludingId] already uses [name].
     *
     * @param name The name to check
     * @param excludingId The credential being edited, so keeping its own name isn't a clash. `null` when adding.
     * @return `true` if [name] is already in use, `false` otherwise
     */
    suspend fun isNameTaken(name: String, excludingId: String? = null): Boolean

    /**
     * Seals and stores a credential.
     *
     * @param credential Credential to store
     * @throws DuplicateCredentialNameException If another credential already uses the same name
     */
    suspend fun add(credential: Credential)

    /**
     * Seals and stores new values for an existing credential.
     *
     * Updates name, secrets, and lastUpdated. createAt is ignored: the stored creation time is never changed.
     *
     * @param credential The credential with updated values
     * @return `true` if successfully updated, `false` if it doesn't exist
     * @throws DuplicateCredentialNameException If another credential already uses the same, updated name
     */
    suspend fun update(credential: Credential): Boolean

    /**
     * Deletes a credential by its unique ID.
     *
     * @param id Unique identifier of the credential
     * @return `true` if the credential was deleted, `false` otherwise
     */
    suspend fun deleteById(id: String): Boolean
}
