package dev.blakeharris.crypto

import com.google.crypto.tink.Aead

/**
 * [CryptoService] backed by a Tink [Aead] primitive.
 *
 * Strings are converted to and from bytes. The [Aead] decides the algorithm and key, so this class remains the same
 * if the key or encryption mode change.
 *
 * @property aead The primitive used for encryption, built from the app's keyset.
 */
internal class TinkCryptoService(private val aead: Aead) : CryptoService {
    override fun encrypt(plaintext: String, associatedData: String): ByteArray =
        aead.encrypt(plaintext.encodeToByteArray(), associatedData.encodeToByteArray())

    override fun decrypt(ciphertext: ByteArray, associatedData: String): String =
        aead.decrypt(ciphertext, associatedData.encodeToByteArray()).decodeToString()
}
