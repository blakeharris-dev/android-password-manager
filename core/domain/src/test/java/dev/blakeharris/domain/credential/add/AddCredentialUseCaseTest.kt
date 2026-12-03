package dev.blakeharris.domain.credential.add

import dev.blakeharris.common.utils.FakeClock
import dev.blakeharris.common.utils.FakeIdGenerator
import dev.blakeharris.data.DuplicateCredentialNameException
import dev.blakeharris.data.FakeCredentialRepository
import dev.blakeharris.domain.validation.CredentialField
import dev.blakeharris.domain.validation.FieldError
import dev.blakeharris.model.Credential
import dev.blakeharris.model.CredentialTestData
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AddCredentialUseCaseTest {

    private val repository = FakeCredentialRepository()
    private val clock = FakeClock(now = 5_000L)
    private val addCredential = AddCredentialUseCaseImpl(
        credentials = repository,
        identity = FakeIdGenerator(),
        clock = clock
    )

    @Test
    fun `stores the credential and returns its new ID`() = runTest {
        val secrets = CredentialTestData.completeSecrets()
        val result = addCredential("Netflix", secrets)

        val expected = Credential(
            id = "id-1",
            name = "Netflix",
            createdAt = 5_000L,
            lastUpdated = 5_000L,
            secrets = secrets
        )

        assertEquals(AddCredentialResult.Success("id-1"), result)
        assertEquals(expected, repository.stored("id-1"))
    }

    @Test
    fun `gives each credential a different ID`() = runTest {
        val first = addCredential("Netflix", CredentialTestData.minimalSecrets())
        val second = addCredential("Spotify", CredentialTestData.minimalSecrets())

        assertEquals(AddCredentialResult.Success("id-1"), first)
        assertEquals(AddCredentialResult.Success("id-2"), second)
    }

    @Test
    fun `returns Invalid and stores nothing when validation fails`() = runTest {
        val secrets = CredentialTestData.minimalSecrets().copy(password = "")
        val result = addCredential("Netflix", secrets)

        val expectedResult = AddCredentialResult.Invalid(mapOf(CredentialField.PASSWORD to FieldError.REQUIRED))

        assertEquals(expectedResult, result)
        assertNull(repository.stored("id-1"))
    }

    @Test
    fun `returns DuplicateName when the name is taken, ignoring case`() = runTest {
        addCredential("Netflix", CredentialTestData.minimalSecrets())
        val result = addCredential("NETFLIX", CredentialTestData.completeSecrets())

        assertEquals(AddCredentialResult.DuplicateName, result)
        assertNull(repository.stored("id-2"))
    }

    @Test
    fun `returns DuplicateName when the repository reports a clash during the insert`() = runTest {
        repository.nextWriteError = DuplicateCredentialNameException("Netflix")

        val result = addCredential("Netflix", CredentialTestData.minimalSecrets())

        assertEquals(AddCredentialResult.DuplicateName, result)
    }

    @Test
    fun `returns Failure with the cause when storing fails`() = runTest {
        val error = IOException("disk full")
        repository.nextWriteError = error

        val result = addCredential("Netflix", CredentialTestData.minimalSecrets())

        assertTrue(result is AddCredentialResult.Failure)
        assertEquals(error, (result as AddCredentialResult.Failure).cause)
    }
}
