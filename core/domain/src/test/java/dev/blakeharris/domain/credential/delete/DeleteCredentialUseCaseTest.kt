package dev.blakeharris.domain.credential.delete

import dev.blakeharris.data.FakeCredentialRepository
import dev.blakeharris.model.Credential
import dev.blakeharris.model.CredentialSecrets
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DeleteCredentialUseCaseTest {
    private lateinit var repository: FakeCredentialRepository
    private lateinit var useCase: DeleteCredentialUseCase

    @Before
    fun setUp() {
        repository = FakeCredentialRepository()
        useCase = DeleteCredentialUseCaseImpl(repository)
    }

    @Test
    fun `returns Success and removes the credential when it exists`() = runTest {
        repository.add(credential(id = "1", name = "Email"))

        val result = useCase("1")

        assertEquals(DeleteCredentialResult.Success, result)
        assertNull(repository.stored("1"))
    }

    @Test
    fun `only removes the credential with the given id`() = runTest {
        repository.add(credential(id = "1", name = "Email"))
        repository.add(credential(id = "2", name = "Bank"))

        useCase("1")

        assertNull(repository.stored("1"))
        assertNotNull(repository.stored("2"))
    }

    @Test
    fun `returns NotFound when no credential has the given id`() = runTest {
        repository.add(credential(id = "1", name = "Email"))

        val result = useCase("missing")

        assertEquals(DeleteCredentialResult.NotFound, result)
        assertNotNull(repository.stored("1"))
    }

    @Test
    fun `returns Failure wrapping the cause when the repository throws`() = runTest {
        repository.add(credential(id = "1", name = "Email"))
        val error = IOException("Disk error")
        repository.nextWriteError = error

        val result = useCase("1")

        assertTrue(result is DeleteCredentialResult.Failure)
        assertSame(error, (result as DeleteCredentialResult.Failure).cause)
        assertNotNull(repository.stored("1"))
    }

    @Test
    fun `rethrows CancellationException instead of returning Failure`() = runTest {
        repository.add(credential(id = "1", name = "Email"))
        val cancellation = CancellationException("Cancelled")
        repository.nextWriteError = cancellation

        val thrown = runCatching { useCase("1") }.exceptionOrNull()

        assertSame(cancellation, thrown)
    }

    private fun credential(id: String, name: String) = Credential(
        id = id,
        name = name,
        createdAt = 1_700_000_000_000L,
        lastUpdated = 1_700_000_000_000L,
        secrets = CredentialSecrets(
            username = null,
            emailAddress = "test@example.com",
            password = "password",
            servicePin = null,
            twoFactorEnabled = false,
            notes = null
        )
    )
}
