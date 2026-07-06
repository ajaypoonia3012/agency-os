package com.example.agencyos.features.company.domain.usecase

import com.example.agencyos.core.common.coroutines.DispatcherProvider
import com.example.agencyos.core.common.usecase.SuspendUseCase
import com.example.agencyos.features.company.domain.model.Company
import com.example.agencyos.features.company.domain.repository.CompanyRepository
import javax.inject.Inject

class UpdateCompanySettingsUseCase @Inject constructor(
    private val companyRepository: CompanyRepository,
    dispatchers: DispatcherProvider
) : SuspendUseCase<Company, Long>(dispatchers.io) {

    override suspend fun execute(parameters: Company): Long {
        return companyRepository.saveCompany(parameters)
    }
}
