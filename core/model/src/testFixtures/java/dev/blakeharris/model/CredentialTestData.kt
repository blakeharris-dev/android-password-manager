package dev.blakeharris.model

object CredentialTestData {
    fun minimalSecrets() = CredentialSecrets(
        username = null,
        emailAddress = "minimal@example.com",
        password = "password",
        servicePin = null,
        twoFactorEnabled = false,
        notes = null
    )

    fun completeSecrets() = CredentialSecrets(
        username = "username",
        emailAddress = "complete@example.com",
        password = "password",
        servicePin = "1234",
        twoFactorEnabled = true,
        notes = "Some notes"
    )

    fun minimal(id: String = "minimal-id", name: String = "Minimal", secrets: CredentialSecrets = minimalSecrets()) =
        Credential(
            id = id,
            name = name,
            createdAt = 1_000L,
            lastUpdated = 1_000L,
            secrets = secrets
        )

    fun complete(
        id: String = "complete-id",
        name: String = "Complete",
        secrets: CredentialSecrets = completeSecrets()
    ) = Credential(
        id = id,
        name = name,
        createdAt = 1_000L,
        lastUpdated = 2_000L,
        secrets = secrets
    )
}
