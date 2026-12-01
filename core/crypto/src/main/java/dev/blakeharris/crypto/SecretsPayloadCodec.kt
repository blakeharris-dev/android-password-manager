package dev.blakeharris.crypto

import dev.blakeharris.model.CredentialSecrets
import java.security.GeneralSecurityException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/**
 * Converts [CredentialSecrets] to and from text stored inside a sealed payload.
 *
 * **Persisted contract.** Payloads on the device were written in this format. See [SecretsPayload] for which changes
 * are safe.
 */
internal object SecretsPayloadCodec {

    private val json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    fun encode(secrets: CredentialSecrets): String = json.encodeToString<SecretsPayload>(secrets.toPayload())

    /**
     * @throws GeneralSecurityException If [text] isn't a readable payload.
     */
    fun decode(text: String): CredentialSecrets = try {
        json.decodeFromString<SecretsPayload>(text).toSecrets()
    } catch (e: SerializationException) {
        throw GeneralSecurityException("Payload could not be decoded", e)
    }
}
