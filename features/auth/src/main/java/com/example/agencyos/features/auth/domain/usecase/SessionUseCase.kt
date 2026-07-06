package com.example.agencyos.features.auth.domain.usecase

import com.example.agencyos.core.common.coroutines.DispatcherProvider
import com.example.agencyos.core.common.result.Result
import com.example.agencyos.core.common.usecase.FlowUseCase
import com.example.agencyos.core.preferences.PreferenceRepository
import com.example.agencyos.features.auth.domain.model.User
import com.example.agencyos.features.auth.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class SessionUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val preferenceRepository: PreferenceRepository,
    dispatchers: DispatcherProvider
) : FlowUseCase<Unit, User?>(dispatchers.io) {

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    override fun execute(parameters: Unit): Flow<Result<User?>> {
        return preferenceRepository.sessionUserId.flatMapLatest { id ->
            if (id == null) {
                flowOf(Result.Success(null))
            } else {
                val user = authRepository.getUserById(id)
                flowOf(Result.Success(user))
            }
        }
    }
}
