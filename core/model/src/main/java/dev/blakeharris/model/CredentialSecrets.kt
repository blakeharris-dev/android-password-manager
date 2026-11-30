package dev.blakeharris.model

/**
 * The parts of a credential that are encrypted: everything except the ID, name and timestamps,
 * which are stored as plaintext alongside it.
 *
 * Produced by the presentation layer when a valid form is submitted (for adding and updating), and
 * returned by `CryptoService.open()` when a credential is revealed.
 *
 * **Contains secrets in plaintext.** Keep it short-lived: don't log it, cache it or hold it in
 * state longer than needed. [toString] is redacted so it can't be accidentally leaked.
 */
data class CredentialSecrets(
    val username: String?,
    val emailAddress: String,
    val password: String,
    val servicePin: String?,
    val twoFactorEnabled: Boolean,
    val notes: String?
) {
    override fun toString(): String = "CredentialSecrets(***)"
}
