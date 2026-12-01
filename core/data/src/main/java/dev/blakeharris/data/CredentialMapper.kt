package dev.blakeharris.data

import dev.blakeharris.database.credential.CredentialEntity
import dev.blakeharris.model.SealedCredential

/**
 * Converts this database row to a sealed credential. The payload is passed on still encrypted.
 */
internal fun CredentialEntity.toSealed(): SealedCredential = SealedCredential(
    id = id,
    name = name,
    createdAt = createdAt,
    lastUpdated = lastUpdated,
    payload = payload
)

/**
 * Converts this sealed credential to a database row. The payload is stored as is.
 */
internal fun SealedCredential.toEntity(): CredentialEntity = CredentialEntity(
    id = id,
    name = name,
    createdAt = createdAt,
    lastUpdated = lastUpdated,
    payload = payload
)
