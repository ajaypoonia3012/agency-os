package com.example.agencyos.features.company.domain.repository

import com.example.agencyos.features.company.domain.model.Company
import kotlinx.coroutines.flow.Flow

interface CompanyRepository {
    fun getCompanySettingsFlow(): Flow<Company?>
    suspend fun getCompanyById(id: Long): Company?
    suspend fun saveCompany(company: Company): Long
}
