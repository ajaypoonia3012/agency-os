package com.example.agencyos.features.crm.domain.usecase

import com.example.agencyos.core.common.coroutines.DispatcherProvider
import com.example.agencyos.core.common.result.Result
import com.example.agencyos.core.common.usecase.FlowUseCase
import com.example.agencyos.features.crm.domain.model.Activity
import com.example.agencyos.features.crm.domain.repository.CrmRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetClientTimelineUseCase @Inject constructor(
    private val crmRepository: CrmRepository,
    dispatchers: DispatcherProvider
) : FlowUseCase<Long, List<Activity>>(dispatchers.io) {

    override fun execute(parameters: Long): Flow<Result<List<Activity>>> {
        return crmRepository.getActivityTimeline(parameters).map { list ->
            Result.Success(list)
        }
    }
}
