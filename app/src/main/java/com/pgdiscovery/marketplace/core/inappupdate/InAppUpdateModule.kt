package com.pgdiscovery.marketplace.core.inappupdate

import android.content.Context
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object InAppUpdateProvidesModule {

    @Provides
    @Singleton
    fun provideAppUpdateManager(
        @ApplicationContext context: Context,
    ): AppUpdateManager = AppUpdateManagerFactory.create(context)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class InAppUpdateBindingModule {

    @Binds
    @Singleton
    abstract fun bindInAppUpdateGateway(
        impl: PlayInAppUpdateGateway,
    ): InAppUpdateGateway
}
