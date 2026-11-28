package com.pgdiscovery.marketplace.core.network.di

@Suppress("UnusedPrivateProperty")
abstract class BaseRepository(
    private val api: TokenApi,
) : SafeApiCall
