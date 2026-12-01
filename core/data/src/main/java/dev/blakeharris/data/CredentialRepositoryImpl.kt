package dev.blakeharris.data

import android.annotation.SuppressLint
import dev.blakeharris.crypto.CryptoService
import dev.blakeharris.database.credential.CredentialDao
import dev.blakeharris.model.Credential
import dev.blakeharris.model.CredentialPreview
import dev.blakeharris.model.SealedCredential
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class CredentialRepositoryImpl(
    private val credentialDao: CredentialDao,
    private val cryptoService: CryptoService
) : CredentialRepository {

    override fun previews(): Flow<List<CredentialPreview>> = credentialDao.previews().map { previews ->
        previews.map {
            CredentialPreview(
                id = it.id,
                name = it.name,
                createdAt = it.createdAt,
                lastUpdated = it.lastUpdated
            )
        }
    }

    override suspend fun getSealedById(id: String): SealedCredential? = credentialDao.getById(id)?.toSealed()

    override suspend fun isNameTaken(name: String, excludingId: String?): Boolean =
        credentialDao.isNameTaken(name, excludingId)

    override suspend fun add(credential: Credential) {
        val entity = cryptoService.seal(credential).toEntity()
        rethrowingNameClash(credential.name) { credentialDao.add(entity) }
    }

    override suspend fun update(credential: Credential): Boolean {
        val sealed = cryptoService.seal(credential)
        val rowsUpdated = rethrowingNameClash(credential.name, credential.id) {
            credentialDao.update(
                id = sealed.id,
                name = sealed.name,
                payload = sealed.payload,
                lastUpdated = sealed.lastUpdated
            )
        }
        return rowsUpdated == 1
    }

    override suspend fun deleteById(id: String): Boolean = credentialDao.deleteById(id) == 1

    /**
     * Runs [block], turning a violation of the unique `name` index into [DuplicateCredentialNameException].
     */
    @Suppress("detekt:TooGenericExceptionCaught")
    private suspend inline fun <T> rethrowingNameClash(name: String, excludingId: String? = null, block: () -> T): T =
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (credentialDao.isNameTaken(name, excludingId)) throw DuplicateCredentialNameException(name, e)
            throw e
        }
}
