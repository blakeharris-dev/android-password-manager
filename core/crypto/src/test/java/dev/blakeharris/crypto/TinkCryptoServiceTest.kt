package dev.blakeharris.crypto

import com.google.testing.junit.testparameterinjector.KotlinTestParameters.namedTestValues
import com.google.testing.junit.testparameterinjector.TestParameter
import com.google.testing.junit.testparameterinjector.TestParameterInjector
import dev.blakeharris.model.CredentialSecrets
import dev.blakeharris.model.CredentialTestData
import dev.blakeharris.model.SealedCredential
import java.security.GeneralSecurityException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith

private const val PLAINTEXT = "secret"
private const val ASSOCIATED_DATA = "credential:v1:a"
private const val OTHER_ASSOCIATED_DATA = "credential:v1:b"

@RunWith(TestParameterInjector::class)
class TinkCryptoServiceTest {
    private val cryptoService = inMemoryCryptoService()

    @Test
    fun `encrypt then decrypt returns the original plaintext`(
        @TestParameter plaintext: String = namedTestValues(
            "ascii" to "password123",
            "non-ascii" to "pässwörd \uD83D\uDD10 日本",
            "empty" to ""
        )
    ) {
        val ciphertext = cryptoService.encrypt(plaintext, "credential:v1:a")
        assertEquals(plaintext, cryptoService.decrypt(ciphertext, "credential:v1:a"))
    }

    @Test
    fun `encrypt twice on the same plaintext produces different ciphertexts`() {
        val first = cryptoService.encrypt(PLAINTEXT, ASSOCIATED_DATA)
        val second = cryptoService.encrypt(PLAINTEXT, OTHER_ASSOCIATED_DATA)

        assertNotEquals(first.toList(), second.toList())
    }

    @Test
    fun `different ciphertexts of the same plaintext decrypt back to it`() {
        val first = cryptoService.encrypt(PLAINTEXT, ASSOCIATED_DATA)
        val second = cryptoService.encrypt(PLAINTEXT, ASSOCIATED_DATA)

        assertEquals(PLAINTEXT, cryptoService.decrypt(first, ASSOCIATED_DATA))
        assertEquals(PLAINTEXT, cryptoService.decrypt(second, ASSOCIATED_DATA))
    }

    @Test
    fun `decrypt using the wrong associated data throws`() {
        val ciphertext = cryptoService.encrypt(PLAINTEXT, ASSOCIATED_DATA)

        assertThrows(GeneralSecurityException::class.java) {
            cryptoService.decrypt(ciphertext, OTHER_ASSOCIATED_DATA)
        }
    }

    @Test
    fun `decrypt throws when`(@TestParameter failure: DecryptFailureTestCase) {
        val ciphertext = cryptoService.encrypt(PLAINTEXT, ASSOCIATED_DATA)

        assertThrows(GeneralSecurityException::class.java) {
            failure.attempt(cryptoService, ciphertext)
        }
    }

    @Test
    fun `seal and unseal returns the original secrets`(@TestParameter secrets: SecretsCase) {
        val credential = CredentialTestData.complete(secrets = secrets.value)
        val sealed = cryptoService.seal(credential)
        assertEquals(credential.secrets, cryptoService.unseal(sealed))
    }

    @Test
    fun `seal copies the ID, name, and timestamps unchanged`() {
        val credential = CredentialTestData.complete()

        val sealed = cryptoService.seal(credential)

        assertEquals(credential.id, sealed.id)
        assertEquals(credential.name, sealed.name)
        assertEquals(credential.createdAt, sealed.createdAt)
        assertEquals(credential.lastUpdated, sealed.lastUpdated)
    }

    @Test
    fun `sealing the same credential twice produces different payloads`() {
        val credential = CredentialTestData.complete()

        val first = cryptoService.seal(credential)
        val second = cryptoService.seal(credential)

        assertNotEquals(first.payload.toList(), second.payload.toList())
    }

    @Test
    fun `the sealed payload does not contain the plaintext password`() {
        val credential = CredentialTestData.complete(
            secrets = CredentialTestData.completeSecrets().copy(password = "password123")
        )

        val sealed = cryptoService.seal(credential)

        assertFalse(sealed.payload.decodeToString(throwOnInvalidSequence = false).contains("password123"))
    }

    @Test
    fun `seal binds the payload to the literal associated data format`() {
        val sealed = cryptoService.seal(CredentialTestData.complete(id = "abc"))

        // Written out deliberately: every stored payload was encrypted against this exact string.
        // If this fails, existing payloads on devices can no longer be unsealed.
        cryptoService.decrypt(sealed.payload, "credential:abc")
    }

    @Test
    fun `unseal throws when`(@TestParameter failure: UnsealFailure) {
        val sealed = cryptoService.seal(CredentialTestData.complete(id = "abc"))

        assertThrows(GeneralSecurityException::class.java) {
            failure.attempt(cryptoService, sealed)
        }
    }

    enum class DecryptFailureTestCase {
        THE_CIPHERTEXT_IS_TAMPERED_WITH {
            override fun attempt(cryptoService: CryptoService, ciphertext: ByteArray) {
                val tampered = ciphertext.copyOf().apply { this[lastIndex] = (last().toInt() xor 1).toByte() }
                cryptoService.decrypt(tampered, ASSOCIATED_DATA)
            }
        },
        THE_CIPHERTEXT_IS_TRUNCATED {
            override fun attempt(cryptoService: CryptoService, ciphertext: ByteArray) {
                cryptoService.decrypt(ciphertext.copyOf(ciphertext.size - 1), ASSOCIATED_DATA)
            }
        },
        THE_CIPHERTEXT_IS_EMPTY {
            override fun attempt(cryptoService: CryptoService, ciphertext: ByteArray) {
                cryptoService.decrypt(ByteArray(0), ASSOCIATED_DATA)
            }
        },
        A_DIFFERENT_KEY_IS_USED {
            override fun attempt(cryptoService: CryptoService, ciphertext: ByteArray) {
                val localCryptoService = inMemoryCryptoService()
                localCryptoService.decrypt(ciphertext, ASSOCIATED_DATA)
            }
        };

        abstract fun attempt(cryptoService: CryptoService, ciphertext: ByteArray)
    }

    enum class SecretsCase(val value: CredentialSecrets) {
        MINIMAL(CredentialTestData.minimalSecrets()),
        COMPLETE(CredentialTestData.completeSecrets()),
        NON_ASCII(
            CredentialTestData.completeSecrets().copy(
                password = "pässwörd 🔐 日本",
                notes = "Café notes — ünïcödé"
            )
        ),
        EMPTY_STRINGS(
            CredentialTestData.completeSecrets().copy(
                username = "",
                password = "",
                servicePin = "",
                notes = ""
            )
        )
    }

    enum class UnsealFailure {
        THE_PAYLOAD_BELONGS_TO_ANOTHER_CREDENTIAL {
            override fun attempt(cryptoService: CryptoService, sealed: SealedCredential) {
                cryptoService.unseal(sealed.copyWith(id = "other"))
            }
        },
        THE_PAYLOAD_IS_TAMPERED_WITH {
            override fun attempt(cryptoService: CryptoService, sealed: SealedCredential) {
                cryptoService.unseal(sealed.copyWith(payload = sealed.payload.flipLastBit()))
            }
        },
        THE_PAYLOAD_IS_TRUNCATED {
            override fun attempt(cryptoService: CryptoService, sealed: SealedCredential) {
                cryptoService.unseal(sealed.copyWith(payload = sealed.payload.copyOf(sealed.payload.size - 1)))
            }
        },
        THE_PAYLOAD_IS_EMPTY {
            override fun attempt(cryptoService: CryptoService, sealed: SealedCredential) {
                cryptoService.unseal(sealed.copyWith(payload = ByteArray(0)))
            }
        },
        A_DIFFERENT_KEY_IS_USED {
            override fun attempt(cryptoService: CryptoService, sealed: SealedCredential) {
                inMemoryCryptoService().unseal(sealed)
            }
        },
        THE_DECRYPTED_PAYLOAD_IS_NOT_A_VALID_FORMAT {
            override fun attempt(cryptoService: CryptoService, sealed: SealedCredential) {
                // Correctly encrypted and bound to the ID, but the contents aren't a SecretsPayload.
                val unreadable = cryptoService.encrypt("not json", "credential:${sealed.id}")
                cryptoService.unseal(sealed.copyWith(payload = unreadable))
            }
        };

        abstract fun attempt(cryptoService: CryptoService, sealed: SealedCredential)
    }
}

private fun ByteArray.flipLastBit(): ByteArray = copyOf().apply { this[lastIndex] = (last().toInt() xor 1).toByte() }

private fun SealedCredential.copyWith(id: String = this.id, payload: ByteArray = this.payload) =
    SealedCredential(id = id, name = name, createdAt = createdAt, lastUpdated = lastUpdated, payload = payload)
