package dev.blakeharris.domain.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.blakeharris.common.utils.Clock
import dev.blakeharris.common.utils.IdGenerator
import dev.blakeharris.data.CredentialRepository
import dev.blakeharris.domain.credential.add.AddCredentialUseCase
import dev.blakeharris.domain.credential.add.AddCredentialUseCaseImpl
import dev.blakeharris.domain.credential.delete.DeleteCredentialUseCase
import dev.blakeharris.domain.credential.delete.DeleteCredentialUseCaseImpl
import dev.blakeharris.domain.credential.observe.ObserveCredentialPreviewsUseCase
import dev.blakeharris.domain.credential.observe.ObserveCredentialPreviewsUseCaseImpl
import dev.blakeharris.domain.credential.update.UpdateCredentialUseCase
import dev.blakeharris.domain.credential.update.UpdateCredentialUseCaseImpl

/**
 * Provides use cases. All stateless, so none are scoped.
 */
@Module
@InstallIn(SingletonComponent::class)
internal object DomainModule {

    @Provides
    fun provideObserveCredentialsUseCase(repository: CredentialRepository): ObserveCredentialPreviewsUseCase =
        ObserveCredentialPreviewsUseCaseImpl(repository)

    @Provides
    fun provideAddCredentialUseCase(
        repository: CredentialRepository,
        idGenerator: IdGenerator,
        clock: Clock
    ): AddCredentialUseCase = AddCredentialUseCaseImpl(repository, idGenerator, clock)

    @Provides
    fun provideUpdateCredentialsUseCase(repository: CredentialRepository, clock: Clock): UpdateCredentialUseCase =
        UpdateCredentialUseCaseImpl(repository, clock)

    @Provides
    fun provideDeleteCredentialUseCase(repository: CredentialRepository): DeleteCredentialUseCase =
        DeleteCredentialUseCaseImpl(repository)
}
