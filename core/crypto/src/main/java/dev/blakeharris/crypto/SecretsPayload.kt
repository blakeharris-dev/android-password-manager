package dev.blakeharris.crypto

import android.annotation.SuppressLint
import dev.blakeharris.model.CredentialSecrets
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The serialized form of [CredentialSecrets] inside a sealed payload.
 *
 * **Persisted contract.** Payloads on the device were written with these field names. Renaming or removing a field
 * makes existing payload unreadable: add fields with defaults instead and bump [version] when the format changes
 * in a way older code can't read.
 */
@SuppressLint("UnsafeOptInUsageError")
@Serializable
internal data class SecretsPayload(
    @SerialName("v") val version: Int = 1,
    @SerialName("username") val username: String?,
    @SerialName("email") val emailAddress: String,
    @SerialName("password") val password: String,
    @SerialName("pin") val servicePin: String?,
    @SerialName("2fa") val twoFactorEnabled: Boolean,
    @SerialName("notes") val notes: String?
) {

    override fun toString(): String = "SecretsPayload(***)"

    fun toSecrets() = CredentialSecrets(
        username = username,
        emailAddress = emailAddress,
        password = password,
        servicePin = servicePin,
        twoFactorEnabled = twoFactorEnabled,
        notes = notes
    )
}

internal fun CredentialSecrets.toPayload() = SecretsPayload(
    username = username,
    emailAddress = emailAddress,
    password = password,
    servicePin = servicePin,
    twoFactorEnabled = twoFactorEnabled,
    notes = notes
)
