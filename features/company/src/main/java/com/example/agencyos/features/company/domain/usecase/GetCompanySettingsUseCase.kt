package com.example.agencyos.features.company.domain.usecase

import com.example.agencyos.core.common.coroutines.DispatcherProvider
import com.example.agencyos.core.common.result.Result
import com.example.agencyos.core.common.usecase.FlowUseCase
import com.example.agencyos.features.company.domain.model.Company
import com.example.agencyos.features.company.domain.repository.CompanyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetCompanySettingsUseCase @Inject constructor(
    private val companyRepository: CompanyRepository,
    dispatchers: DispatcherProvider
) : FlowUseCase<Unit, Company?>(dispatchers.io) {

    override fun execute(parameters: Unit): Flow<Result<Company?>> {
        return companyRepository.getCompanySettingsFlow()
            .map { company ->
                Result.Success(company)
            }
    }
}
