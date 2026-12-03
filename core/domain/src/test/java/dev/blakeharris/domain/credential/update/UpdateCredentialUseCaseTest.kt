package dev.blakeharris.domain.credential.update

import dev.blakeharris.common.utils.FakeClock
import dev.blakeharris.data.DuplicateCredentialNameException
import dev.blakeharris.data.FakeCredentialRepository
import dev.blakeharris.domain.validation.CredentialField
import dev.blakeharris.domain.validation.FieldError
import dev.blakeharris.model.CredentialTestData
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class UpdateCredentialUseCaseTest {

    private val repository = FakeCredentialRepository()
    private val clock = FakeClock(now = 9_000L)
    private val updateCredential = UpdateCredentialUseCaseImpl(
        credentials = repository,
        clock = clock
    )

    // createdAt = 1_000L, lastUpdated = 2_000L
    private val original = CredentialTestData.complete(id = "credential_1", name = "Netflix")

    @Before
    fun storeOriginal() = runTest { repository.add(original) }

    @Test
    fun `stores the new name and secrets`() = runTest {
        val secrets = CredentialTestData.minimalSecrets()

        val result = updateCredential(original.id, "Netflix Family", secrets)

        assertEquals(UpdateCredentialResult.Success(original.id), result)
        val stored = repository.stored(original.id)!!
        assertEquals("Netflix Family", stored.name)
        assertEquals(secrets, stored.secrets)
    }

    @Test
    fun `sets the last updated time to now and keeps the created time`() = runTest {
        updateCredential(original.id, original.name, original.secrets)

        val stored = repository.stored(original.id)!!
        assertEquals(9_000L, stored.lastUpdated)
        assertEquals(original.createdAt, stored.createdAt)
    }

    @Test
    fun `allows keeping the credential's own name`() = runTest {
        val result = updateCredential(original.id, "Netflix", CredentialTestData.minimalSecrets())

        assertEquals(UpdateCredentialResult.Success(original.id), result)
    }

    @Test
    fun `returns Invalid and changes nothing when validation fails`() = runTest {
        val result = updateCredential(original.id, "", original.secrets)

        assertEquals(UpdateCredentialResult.Invalid(mapOf(CredentialField.NAME to FieldError.REQUIRED)), result)
        assertEquals(original, repository.stored(original.id))
    }

    @Test
    fun `returns NotFound when no credential has the ID`() = runTest {
        val result = updateCredential("missing", "Spotify", CredentialTestData.minimalSecrets())

        assertEquals(UpdateCredentialResult.NotFound, result)
    }

    @Test
    fun `returns DuplicateName when another credential uses the name, ignoring case`() = runTest {
        repository.add(CredentialTestData.minimal(id = "credential_2", name = "Spotify"))

        val result = updateCredential(original.id, "spotify", original.secrets)

        assertEquals(UpdateCredentialResult.DuplicateName, result)
        assertEquals(original, repository.stored(original.id))
    }

    @Test
    fun `returns DuplicateName when the repository reports a clash during the update`() = runTest {
        repository.nextWriteError = DuplicateCredentialNameException("Spotify")

        val result = updateCredential(original.id, "Spotify", original.secrets)

        assertEquals(UpdateCredentialResult.DuplicateName, result)
    }

    @Test
    fun `returns Failure with the cause when storing fails`() = runTest {
        val error = IOException("disk full")
        repository.nextWriteError = error

        val result = updateCredential(original.id, original.name, original.secrets)

        assertTrue(result is UpdateCredentialResult.Failure)
        assertEquals(error, (result as UpdateCredentialResult.Failure).cause)
    }
}
