package com.example.agencyos.core.security.di

import com.example.agencyos.core.security.AndroidBiometricAuthenticator
import com.example.agencyos.core.security.AndroidKeystoreCryptoEngine
import com.example.agencyos.core.security.CryptoEngine
import com.example.agencyos.core.security.PlatformBiometricAuthenticator
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SecurityModule {

    @Binds
    @Singleton
    abstract fun bindCryptoEngine(
        cryptoEngine: AndroidKeystoreCryptoEngine
    ): CryptoEngine

    @Binds
    @Singleton
    abstract fun bindBiometricAuthenticator(
        authenticator: AndroidBiometricAuthenticator
    ): PlatformBiometricAuthenticator
}
