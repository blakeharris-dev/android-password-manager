package dev.blakeharris.domain.credential.observe

import dev.blakeharris.model.CredentialPreview
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.map

class FakeObserveCredentialsUseCase : ObserveCredentialPreviewsUseCase {
    private val outcomes = MutableSharedFlow<Result<List<CredentialPreview>>>(
        replay = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    override fun invoke(): Flow<List<CredentialPreview>> = outcomes.map { it.getOrThrow() }

    /**
     * Emits [previews] to current and future collectors. Call with no arguments for an empty list.
     */
    fun emit(vararg previews: CredentialPreview) {
        outcomes.tryEmit(Result.success(previews.toList()))
    }

    /**
     * Makes the flow throw [error] for current collectors, and for new ones until [emit] is called.
     */
    fun fail(error: Throwable) {
        outcomes.tryEmit(Result.failure(error))
    }
}
