package com.example.agencyos.features.crm.domain.usecase

import com.example.agencyos.core.common.coroutines.DispatcherProvider
import com.example.agencyos.core.common.usecase.SuspendUseCase
import com.example.agencyos.features.crm.domain.model.Client
import com.example.agencyos.features.crm.domain.repository.CrmRepository
import javax.inject.Inject

class SaveClientLeadUseCase @Inject constructor(
    private val crmRepository: CrmRepository,
    dispatchers: DispatcherProvider
) : SuspendUseCase<Client, Long>(dispatchers.io) {

    override suspend fun execute(parameters: Client): Long {
        return crmRepository.saveClient(parameters)
    }
}
