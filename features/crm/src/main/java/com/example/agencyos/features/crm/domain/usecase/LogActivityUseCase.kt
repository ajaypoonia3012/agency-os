package com.example.agencyos.features.crm.domain.usecase

import com.example.agencyos.core.common.coroutines.DispatcherProvider
import com.example.agencyos.core.common.usecase.SuspendUseCase
import com.example.agencyos.features.crm.domain.model.Activity
import com.example.agencyos.features.crm.domain.repository.CrmRepository
import javax.inject.Inject

class LogActivityUseCase @Inject constructor(
    private val crmRepository: CrmRepository,
    dispatchers: DispatcherProvider
) : SuspendUseCase<Activity, Long>(dispatchers.io) {

    override suspend fun execute(parameters: Activity): Long {
        return crmRepository.logActivity(parameters)
    }
}
