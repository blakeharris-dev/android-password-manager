package dev.blakeharris.crypto

import com.google.crypto.tink.Aead
import dev.blakeharris.model.Credential
import dev.blakeharris.model.CredentialSecrets
import dev.blakeharris.model.SealedCredential
import java.security.GeneralSecurityException
import kotlinx.serialization.SerializationException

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

    override fun seal(credential: Credential): SealedCredential = SealedCredential(
        id = credential.id,
        name = credential.name,
        createdAt = credential.createdAt,
        lastUpdated = credential.lastUpdated,
        payload = encrypt(
            SecretsPayloadCodec.encode(credential.secrets),
            associatedData(credential.id)
        )
    )

    override fun unseal(sealed: SealedCredential): CredentialSecrets {
        val decrypted = decrypt(sealed.payload, associatedData(sealed.id))

        return try {
            SecretsPayloadCodec.decode(decrypted)
        } catch (e: SerializationException) {
            throw GeneralSecurityException("Payload could not be read", e)
        }
    }

    private fun associatedData(id: String): String = "credential:$id"
}
