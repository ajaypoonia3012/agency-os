package com.example.agencyos.features.auth.domain.usecase

import com.example.agencyos.core.common.coroutines.DispatcherProvider
import com.example.agencyos.core.common.usecase.SuspendUseCase
import com.example.agencyos.core.security.HashUtils
import com.example.agencyos.features.auth.domain.model.User
import com.example.agencyos.features.auth.domain.repository.AuthRepository
import javax.inject.Inject

class SaveUserUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    dispatchers: DispatcherProvider
) : SuspendUseCase<SaveUserUseCase.Params, Long>(dispatchers.io) {

    data class Params(val user: User, val rawPassword: String? = null)

    override suspend fun execute(parameters: Params): Long {
        val user = parameters.user
        val finalUser = if (!parameters.rawPassword.isNullOrEmpty()) {
            val hashedPassword = HashUtils.hashPassword(parameters.rawPassword)
            user.copy(passwordHash = hashedPassword)
        } else {
            user
        }
        return authRepository.saveUser(finalUser)
    }
}
