package dev.blakeharris.crypto.di

import android.content.Context
import com.google.crypto.tink.Aead
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.blakeharris.crypto.CryptoService
import dev.blakeharris.crypto.KeysetStore
import dev.blakeharris.crypto.TinkCryptoService
import javax.inject.Singleton

/**
 * Provides [dev.blakeharris.crypto.CryptoService] and its implementations.
 */
@Module
@InstallIn(SingletonComponent::class)
internal object CryptoModule {
    @Provides
    @Singleton
    fun provideAead(@ApplicationContext ctx: Context): Aead = KeysetStore(ctx).aead()

    /**
     * Provides the app's [CryptoService], backed by the [Aead] from [provideAead].
     */
    @Provides
    @Singleton
    fun provideCryptoService(aead: Aead): CryptoService = TinkCryptoService(aead)
}
