package dev.blakeharris.database.credential

import androidx.sqlite.SQLiteException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeCredentialDao : CredentialDao {

    private val credentials = MutableStateFlow<Map<String, CredentialEntity>>(emptyMap())

    override fun previews(): Flow<List<CredentialPreview>> = credentials.map { map ->
        map.values
            .sortedBy { it.name.lowercase() }
            .map { CredentialPreview(it.id, it.name, it.createdAt, it.lastUpdated) }
    }

    override suspend fun getById(id: String): CredentialEntity? = credentials.value[id]

    override suspend fun isNameTaken(name: String, excludingId: String?): Boolean =
        credentials.value.values.any { it.name.equals(name, ignoreCase = true) && it.id != excludingId }

    override suspend fun add(credential: CredentialEntity) {
        if (credential.id in credentials.value) {
            throw SQLiteException("UNIQUE constraint failed: credentials.id")
        }
        if (isNameTaken(credential.name)) {
            throw SQLiteException("UNIQUE constraint failed: credentials.name")
        }
        credentials.update { it + (credential.id to credential) }
    }

    override suspend fun update(id: String, name: String, payload: ByteArray, lastUpdated: Long): Int {
        val existing = credentials.value[id] ?: return 0

        if (isNameTaken(name, excludingId = id)) {
            throw SQLiteException("UNIQUE constraint failed: credentials.name")
        }

        val updated = existing.copy(name = name, payload = payload, lastUpdated = lastUpdated)
        credentials.update { it + (id to updated) }
        return 1
    }

    override suspend fun deleteById(id: String): Int {
        if (id !in credentials.value) return 0
        credentials.update { it - id }
        return 1
    }
}
