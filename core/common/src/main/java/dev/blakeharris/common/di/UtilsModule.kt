package dev.blakeharris.common.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.blakeharris.common.utils.Clock
import dev.blakeharris.common.utils.IdGenerator
import dev.blakeharris.common.utils.SystemClock
import dev.blakeharris.common.utils.UuidGenerator

/**
 * Provides the app's utility classes.
 */
@Module
@InstallIn(SingletonComponent::class)
object UtilsModule {

    @Provides
    fun provideIdGenerator(): IdGenerator = UuidGenerator()

    @Provides
    fun provideClock(): Clock = SystemClock()
}
