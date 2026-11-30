package dev.blakeharris.database.credential

object CredentialEntityTestData {
    fun minimal(id: String = "minimal-credential", name: String = "Minimal") = CredentialEntity(
        id = id,
        name = name,
        createdAt = 1_000L,
        lastUpdated = 1_000L,
        payload = byteArrayOf(0x01)
    )

    fun complete(id: String = "complete-credential", name: String = "Complete") = CredentialEntity(
        id = id,
        name = name,
        createdAt = 1_000L,
        lastUpdated = 2_000L,
        payload = byteArrayOf(0x0A, 0x0B, 0x0C, 0x0D)
    )
}
