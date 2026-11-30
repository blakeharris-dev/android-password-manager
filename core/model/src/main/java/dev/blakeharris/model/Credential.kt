package dev.blakeharris.model

/**
 * A completed credential, before it's encrypted: user-entered content with the ID and timestamps assigned by the
 * domain layer.
 *
 * **Write-Only.** Built by use cases and passed to the repository to be stored. Never return it from a read: reads
 * return [CredentialPreview] or [SealedCredential], and secrets are only decrypted in the ViewModel.
 */
data class Credential(
    val id: String,
    val name: String,
    val createdAt: Long,
    val lastUpdated: Long,
    val secrets: CredentialSecrets
) {
    override fun toString(): String =
        "Credential(id=$id, name=$name, createdAt=$createdAt, lastUpdated=$lastUpdated, secrets=***)"
}
