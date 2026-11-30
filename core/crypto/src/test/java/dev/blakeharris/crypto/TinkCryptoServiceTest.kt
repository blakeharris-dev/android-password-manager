package dev.blakeharris.crypto

import com.google.testing.junit.testparameterinjector.KotlinTestParameters.namedTestValues
import com.google.testing.junit.testparameterinjector.TestParameter
import com.google.testing.junit.testparameterinjector.TestParameterInjector
import java.security.GeneralSecurityException
import org.junit.Assert.assertEquals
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
}
