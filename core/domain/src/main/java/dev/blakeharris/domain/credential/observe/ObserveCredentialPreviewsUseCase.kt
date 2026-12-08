package dev.blakeharris.domain.credential.observe

import dev.blakeharris.data.CredentialRepository
import dev.blakeharris.model.CredentialPreview
import kotlinx.coroutines.flow.Flow

fun interface ObserveCredentialPreviewsUseCase {
    operator fun invoke(): Flow<List<CredentialPreview>>
}

internal class ObserveCredentialPreviewsUseCaseImpl(private val credentials: CredentialRepository) :
    ObserveCredentialPreviewsUseCase {
    override fun invoke(): Flow<List<CredentialPreview>> = credentials.previews()
}
