package dev.blakeharris.data

import app.cash.turbine.test
import dev.blakeharris.crypto.FakeCryptoService
import dev.blakeharris.database.credential.FakeCredentialDao
import dev.blakeharris.model.CredentialPreview
import dev.blakeharris.model.CredentialTestData
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CredentialRepositoryImplTest {

    private val dao = FakeCredentialDao()
    private val cryptoService = FakeCryptoService()
    private val repository = CredentialRepositoryImpl(dao, cryptoService)

    @Test
    fun `previews map stored credentials to domain previews`() = runTest {
        val credential = CredentialTestData.complete()
        repository.add(credential)

        repository.previews().test {
            val expected = CredentialPreview(
                id = credential.id,
                name = credential.name,
                createdAt = credential.createdAt,
                lastUpdated = credential.lastUpdated
            )
            assertEquals(listOf(expected), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `previews never unseals anything`() = runTest {
        repository.add(CredentialTestData.complete())

        repository.previews().test {
            awaitItem()
            cancelAndIgnoreRemainingEvents()
        }

        assertEquals(0, cryptoService.unsealCount)
    }

    @Test
    fun `add seals the credential once before storing it`() = runTest {
        val credential = CredentialTestData.complete()

        repository.add(credential)

        assertEquals(1, cryptoService.sealCount)
        assertNotNull(dao.getById(credential.id))
    }

    @Test
    fun `add stores secrets that unseal back to the original`() = runTest {
        val credential = CredentialTestData.complete()

        repository.add(credential)

        val sealed = repository.getSealedById(credential.id)!!
        assertEquals(credential.secrets, cryptoService.unseal(sealed))
    }

    @Test
    fun `add throws DuplicateCredentialNameException when the name is taken, ignoring case`() = runTest {
        repository.add(CredentialTestData.complete(id = "credential_1", name = "Netflix"))

        val clash = CredentialTestData.minimal(id = "credential_2", name = "NETFLIX")
        val error = runCatching { repository.add(clash) }.exceptionOrNull()

        assertTrue(
            "Expected DuplicateCredentialNameException but got $error",
            error is DuplicateCredentialNameException
        )
        assertEquals("NETFLIX", (error as DuplicateCredentialNameException).name)
        assertNull(repository.getSealedById(clash.id))
    }

    @Test
    fun `getSealedById returns the credential with its metadata and sealed payload`() = runTest {
        val credential = CredentialTestData.complete()
        repository.add(credential)

        val sealed = repository.getSealedById(credential.id)

        assertNotNull(sealed)
        assertEquals(credential.id, sealed!!.id)
        assertEquals(credential.name, sealed.name)
        assertEquals(credential.createdAt, sealed.createdAt)
        assertEquals(credential.lastUpdated, sealed.lastUpdated)
    }

    @Test
    fun `getSealedById doesn't unseal the payload`() = runTest {
        val credential = CredentialTestData.complete()
        repository.add(credential)

        repository.getSealedById(credential.id)

        assertEquals(0, cryptoService.unsealCount)
    }

    @Test
    fun `getSealedById returns null when the credential doesn't exist`() = runTest {
        assertNull(repository.getSealedById("missing"))
    }

    @Test
    fun `isNameTaken returns true when another credential uses the name, ignoring case`() = runTest {
        repository.add(CredentialTestData.complete(name = "Netflix"))

        assertTrue(repository.isNameTaken("netflix"))
    }

    @Test
    fun `isNameTaken returns false for the excluded credential's own name`() = runTest {
        val credential = CredentialTestData.complete(name = "Netflix")
        repository.add(credential)

        assertFalse(repository.isNameTaken("Netflix", excludingId = credential.id))
    }

    @Test
    fun `update stores the new name, secrets and last updated time`() = runTest {
        val original = CredentialTestData.complete()
        repository.add(original)
        val changed = original.copy(
            name = "Updated",
            lastUpdated = 9_000L,
            secrets = CredentialTestData.minimalSecrets()
        )

        val updated = repository.update(changed)

        assertTrue(updated)
        val sealed = repository.getSealedById(original.id)!!
        assertEquals("Updated", sealed.name)
        assertEquals(9_000L, sealed.lastUpdated)
        assertEquals(CredentialTestData.minimalSecrets(), cryptoService.unseal(sealed))
    }

    @Test
    fun `update never changes the created time`() = runTest {
        val original = CredentialTestData.complete()
        repository.add(original)
        val changed = original.copy(createdAt = 42L, lastUpdated = 9_000L)

        repository.update(changed)

        assertEquals(original.createdAt, repository.getSealedById(original.id)!!.createdAt)
    }

    @Test
    fun `update returns false when the credential doesn't exist`() = runTest {
        assertFalse(repository.update(CredentialTestData.complete()))
    }

    @Test
    fun `update throws CredentialNameTakenException when another credential uses the name`() = runTest {
        repository.add(CredentialTestData.complete(id = "credential_1", name = "Netflix"))
        val target = CredentialTestData.complete(id = "credential_2", name = "Spotify")
        repository.add(target)

        val renamed = target.copy(name = "netflix", lastUpdated = 9_000L)
        val error = runCatching { repository.update(renamed) }.exceptionOrNull()

        assertTrue(
            "Expected DuplicateCredentialNameException but got $error",
            error is DuplicateCredentialNameException
        )

        assertEquals("Spotify", repository.getSealedById(target.id)!!.name)
    }

    @Test
    fun `deleteById returns true and removes the credential when it exists`() = runTest {
        val credential = CredentialTestData.complete()
        repository.add(credential)

        assertTrue(repository.deleteById(credential.id))
        assertNull(repository.getSealedById(credential.id))
    }

    @Test
    fun `deleteById returns false when the credential doesn't exist`() = runTest {
        assertFalse(repository.deleteById("missing"))
    }
}
