package dev.blakeharris.domain.credential.observe

import app.cash.turbine.test
import dev.blakeharris.data.FakeCredentialRepository
import dev.blakeharris.model.Credential
import dev.blakeharris.model.CredentialPreview
import dev.blakeharris.model.CredentialTestData
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveCredentialsUseCaseTest {
    private val repository = FakeCredentialRepository()
    private val observeCredentialPreviews = ObserveCredentialPreviewsUseCaseImpl(credentials = repository)

    private val credential = CredentialTestData.complete(id = "credential_1", name = "Netflix")

    @Test
    fun `emits an empty list when no credentials are stored`() = runTest {
        observeCredentialPreviews().test {
            assertEquals(emptyList<CredentialPreview>(), awaitItem())
        }
    }

    @Test
    fun `emits previews of the stored credentials`() = runTest {
        repository.add(credential)

        observeCredentialPreviews().test {
            assertEquals(listOf(credential.toPreview()), awaitItem())
        }
    }

    @Test
    fun `emits updated previews when the stored credentials change`() = runTest {
        observeCredentialPreviews().test {
            assertEquals(emptyList<CredentialPreview>(), awaitItem())

            repository.add(credential)
            assertEquals(listOf(credential.toPreview()), awaitItem())

            repository.deleteById(credential.id)
            assertEquals(emptyList<CredentialPreview>(), awaitItem())
        }
    }

    private fun Credential.toPreview() = CredentialPreview(id, name, createdAt, lastUpdated)
}
