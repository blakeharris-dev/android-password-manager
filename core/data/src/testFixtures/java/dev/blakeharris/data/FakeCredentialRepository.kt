package dev.blakeharris.data

import dev.blakeharris.model.Credential
import dev.blakeharris.model.CredentialPreview
import dev.blakeharris.model.SealedCredential
import kotlin.collections.emptyMap
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * In-memory [CredentialRepository] for tests in other modules.
 */
class FakeCredentialRepository : CredentialRepository {

    private val credentials = MutableStateFlow<Map<String, Credential>>(emptyMap())

    /**
     * If set, the next [add] or [update] operator throws this instead of storing anything.
     */
    var nextWriteError: Exception? = null

    /**
     * Returns the stored credential with [id], secrets included, for assertions.
     */
    fun stored(id: String): Credential? = credentials.value[id]

    override fun previews(): Flow<List<CredentialPreview>> = credentials.map { map ->
        map.values
            .sortedBy { it.name.lowercase() }
            .map { CredentialPreview(it.id, it.name, it.createdAt, it.lastUpdated) }
    }

    override suspend fun getSealedById(id: String): SealedCredential? = credentials.value[id]?.let {
        SealedCredential(it.id, it.name, it.createdAt, it.lastUpdated, payload = ByteArray(0))
    }

    override suspend fun isNameTaken(name: String, excludingId: String?): Boolean =
        credentials.value.values.any { it.name.equals(name, ignoreCase = true) && it.id != excludingId }

    override suspend fun add(credential: Credential) {
        throwNextWriteError()
        check(credential.id !in credentials.value) { "Duplicate ID: ${credential.id}" }
        if (isNameTaken(credential.name)) {
            throw DuplicateCredentialNameException(credential.name)
        }
        credentials.update { it + (credential.id to credential) }
    }

    override suspend fun update(credential: Credential): Boolean {
        throwNextWriteError()
        val existing = credentials.value[credential.id] ?: return false
        if (isNameTaken(credential.name, excludingId = credential.id)) {
            throw DuplicateCredentialNameException(credential.name)
        }
        credentials.update { it + (credential.id to credential.copy(createdAt = existing.createdAt)) }
        return true
    }

    override suspend fun deleteById(id: String): Boolean {
        throwNextWriteError()
        if (id !in credentials.value) return false
        credentials.update { it - id }
        return true
    }

    private fun throwNextWriteError() {
        nextWriteError?.let {
            nextWriteError = null
            throw it
        }
    }
}
