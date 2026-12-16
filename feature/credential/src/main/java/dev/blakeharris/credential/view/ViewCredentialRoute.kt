package dev.blakeharris.credential.view

import androidx.annotation.Keep
import kotlinx.serialization.Serializable

@Keep
@Serializable
data class ViewCredentialRoute(val credentialId: String)
