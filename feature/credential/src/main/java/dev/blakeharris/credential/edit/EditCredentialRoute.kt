package dev.blakeharris.credential.edit

import androidx.annotation.Keep
import kotlinx.serialization.Serializable

@Keep
@Serializable
data class EditCredentialRoute(val credentialId: String)
