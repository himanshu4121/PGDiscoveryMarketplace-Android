package com.pgdiscovery.marketplace.core.network.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Placeholder Hilt module for repository bindings.
 * Feature modules will add `@Binds` implementations as they are introduced.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule
