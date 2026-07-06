package com.example.agencyos.core.preferences.di

import com.example.agencyos.core.preferences.PreferenceManager
import com.example.agencyos.core.preferences.PreferenceRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PreferencesModule {

    @Binds
    @Singleton
    abstract fun bindPreferenceRepository(
        preferenceManager: PreferenceManager
    ): PreferenceRepository
}
