package dev.blakeharris.model

/**
 * Summary of a credential for the home screen cards. Never contains secrets.
 */
data class CredentialPreview(val id: String, val name: String, val createdAt: Long, val lastUpdated: Long)
