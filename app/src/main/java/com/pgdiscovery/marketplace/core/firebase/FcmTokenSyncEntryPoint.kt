package com.pgdiscovery.marketplace.core.firebase

import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface FcmTokenSyncEntryPoint {
    fun fcmTokenSyncManager(): FcmTokenSyncManager
}
