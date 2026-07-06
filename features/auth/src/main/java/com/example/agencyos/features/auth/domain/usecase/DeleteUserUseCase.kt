package com.example.agencyos.features.auth.domain.usecase

import com.example.agencyos.core.common.coroutines.DispatcherProvider
import com.example.agencyos.core.common.usecase.SuspendUseCase
import com.example.agencyos.features.auth.domain.model.User
import com.example.agencyos.features.auth.domain.repository.AuthRepository
import javax.inject.Inject

class DeleteUserUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    dispatchers: DispatcherProvider
) : SuspendUseCase<User, Unit>(dispatchers.io) {

    override suspend fun execute(parameters: User) {
        authRepository.deleteUser(parameters)
    }
}
