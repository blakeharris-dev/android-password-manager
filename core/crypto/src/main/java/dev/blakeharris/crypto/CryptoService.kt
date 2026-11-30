package dev.blakeharris.crypto

import java.security.GeneralSecurityException
import kotlin.jvm.Throws

/**
 * Authenticated encryption for data stored on the device.
 *
 * Every call takes **associated data**: a value that is not encrypted, but is bound to the ciphertext. Decryption only
 * succeeds with the exact associated data used to encrypt, so a ciphertext copied to a different context fails to
 * decrypt instead of returning the wrong secret.
 *
 * Callers should derive associated data from where the ciphertext is stored, rather than storing it next to the
 * ciphertext.
 */
interface CryptoService {
    /**
     * Encrypts [plaintext] and binds the result to [associatedData].
     *
     * Each call produces a different ciphertext, even for the same input, because a fresh, random nonce is used every
     * time.
     *
     * @param plaintext The value to encrypt
     * @param associatedData Context the ciphertext is bound to
     * @return The ciphertext, including everything needed to decrypt it, apart from the key
     * @throws GeneralSecurityException If encryption fails
     */
    @Throws(GeneralSecurityException::class)
    fun encrypt(plaintext: String, associatedData: String): ByteArray

    /**
     * Decrypts [ciphertext] produced by [encrypt] with the same [associatedData].
     *
     * @param ciphertext A value previously encrypted
     * @param associatedData The associated data used when encrypting
     * @return The original plaintext
     * @throws GeneralSecurityException If the [ciphertext] was modified, the associated data does not match, or the key
     * is unavailable.
     */
    @Throws(GeneralSecurityException::class)
    fun decrypt(ciphertext: ByteArray, associatedData: String): String
}
