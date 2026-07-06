package com.example.agencyos.features.auth.domain.usecase

import com.example.agencyos.core.common.coroutines.DispatcherProvider
import com.example.agencyos.core.common.usecase.SuspendUseCase
import com.example.agencyos.core.preferences.PreferenceRepository
import com.example.agencyos.core.security.HashUtils
import com.example.agencyos.features.auth.domain.model.User
import com.example.agencyos.features.auth.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val preferenceRepository: PreferenceRepository,
    dispatchers: DispatcherProvider
) : SuspendUseCase<LoginUseCase.Params, User>(dispatchers.io) {

    data class Params(val username: String, val rawPassword: String)

    override suspend fun execute(parameters: Params): User {
        val user = authRepository.getUserByUsername(parameters.username)
            ?: throw IllegalArgumentException("User not found")

        if (!user.isActive) {
            throw IllegalStateException("User account is inactive")
        }

        val isValid = HashUtils.verifyPassword(parameters.rawPassword, user.passwordHash)
        if (!isValid) {
            throw IllegalArgumentException("Invalid password")
        }

        preferenceRepository.setSessionUserId(user.id)
        preferenceRepository.setActiveCompanyId(user.companyId)
        return user
    }
}
