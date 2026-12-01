package dev.blakeharris.crypto

import dev.blakeharris.model.Credential
import dev.blakeharris.model.CredentialSecrets
import dev.blakeharris.model.SealedCredential
import java.security.GeneralSecurityException

class FakeCryptoService : CryptoService {

    private val sealedSecrets = mutableMapOf<String, CredentialSecrets>()
    private var nextToken = 0

    var sealCount = 0
        private set

    var unsealCount = 0
        private set

    override fun encrypt(plaintext: String, associatedData: String): ByteArray {
        TODO("Not yet implemented")
    }

    override fun decrypt(ciphertext: ByteArray, associatedData: String): String {
        TODO("Not yet implemented")
    }

    override fun seal(credential: Credential): SealedCredential {
        sealCount++
        val token = "${credential.id}#${nextToken++}"
        sealedSecrets[token] = credential.secrets
        return SealedCredential(
            id = credential.id,
            name = credential.name,
            createdAt = credential.createdAt,
            lastUpdated = credential.lastUpdated,
            payload = token.encodeToByteArray()
        )
    }

    override fun unseal(sealed: SealedCredential): CredentialSecrets {
        unsealCount++
        val token = sealed.payload.decodeToString()

        val secrets = sealedSecrets[token]
            ?: throw GeneralSecurityException("Unknown payload")

        if (token.substringBefore('#') != sealed.id) {
            throw GeneralSecurityException("Payload belongs to another credential")
        }

        return secrets
    }
}
