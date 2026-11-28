package com.pgdiscovery.marketplace.core.network.di

import javax.inject.Qualifier

/**
 * Qualifier for an [okhttp3.OkHttpClient] that does not attach Authorization headers
 * or token authenticators. Used specifically for direct file uploads to AWS S3 presigned URLs.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class UnauthenticatedOkHttpClient
