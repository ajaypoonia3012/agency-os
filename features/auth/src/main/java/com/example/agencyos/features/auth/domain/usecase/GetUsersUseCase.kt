package com.example.agencyos.features.auth.domain.usecase

import com.example.agencyos.core.common.coroutines.DispatcherProvider
import com.example.agencyos.core.common.result.Result
import com.example.agencyos.core.common.usecase.FlowUseCase
import com.example.agencyos.features.auth.domain.model.User
import com.example.agencyos.features.auth.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetUsersUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    dispatchers: DispatcherProvider
) : FlowUseCase<Long, List<User>>(dispatchers.io) {

    override fun execute(parameters: Long): Flow<Result<List<User>>> {
        return authRepository.getUsersFlow(parameters)
            .map { list ->
                Result.Success(list)
            }
    }
}
