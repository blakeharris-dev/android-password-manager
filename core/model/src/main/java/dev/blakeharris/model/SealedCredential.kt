package dev.blakeharris.model

/**
 * A stored credential with its secrets still encrypted, as read from storage.
 *
 * [payload] is the [CredentialSecrets], serialised and encrypted by `CryptoService.seal()` and bound
 * to [id]. Decrypt it with `CryptoService.open()`, only when the secrets are about to be displayed.
 */
class SealedCredential(
    val id: String,
    val name: String,
    val createdAt: Long,
    val lastUpdated: Long,
    val payload: ByteArray
) {
    override fun toString(): String =
        "SealedCredential(id=$id, name=$name, createdAt=$createdAt, lastUpdated=$lastUpdated, payload=***)"
}
