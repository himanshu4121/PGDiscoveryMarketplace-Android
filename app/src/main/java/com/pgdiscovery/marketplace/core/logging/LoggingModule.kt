package com.pgdiscovery.marketplace.core.logging

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Logging types are `@Singleton` with `@Inject` constructors; this module exists
 * so the package has an explicit Hilt install point for future bindings.
 */
@Module
@InstallIn(SingletonComponent::class)
object LoggingModule
