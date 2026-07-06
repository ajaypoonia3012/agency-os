package com.example.agencyos.features.company.data.repository

import com.example.agencyos.core.database.dao.CompanyDao
import com.example.agencyos.features.company.data.mapper.toDomain
import com.example.agencyos.features.company.data.mapper.toEntity
import com.example.agencyos.features.company.domain.model.Company
import com.example.agencyos.features.company.domain.repository.CompanyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CompanyRepositoryImpl @Inject constructor(
    private val companyDao: CompanyDao
) : CompanyRepository {

    override fun getCompanySettingsFlow(): Flow<Company?> {
        return companyDao.getAllCompaniesFlow().map { list ->
            list.firstOrNull()?.toDomain()
        }
    }

    override suspend fun getCompanyById(id: Long): Company? {
        return companyDao.getCompanyById(id)?.toDomain()
    }

    override suspend fun saveCompany(company: Company): Long {
        return companyDao.insertCompany(company.toEntity())
    }
}
