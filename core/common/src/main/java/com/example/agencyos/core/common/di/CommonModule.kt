package com.example.agencyos.core.common.di

import com.example.agencyos.core.common.event.EventBus
import com.example.agencyos.core.common.event.EventBusImpl
import com.example.agencyos.core.common.notification.AndroidNotificationHandler
import com.example.agencyos.core.common.notification.PlatformNotificationHandler
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CommonModule {

    @Binds
    @Singleton
    abstract fun bindEventBus(
        eventBusImpl: EventBusImpl
    ): EventBus

    @Binds
    @Singleton
    abstract fun bindPlatformNotificationHandler(
        handler: AndroidNotificationHandler
    ): PlatformNotificationHandler
}
