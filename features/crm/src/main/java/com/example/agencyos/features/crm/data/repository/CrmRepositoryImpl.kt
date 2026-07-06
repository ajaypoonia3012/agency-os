package com.example.agencyos.features.crm.data.repository

import com.example.agencyos.core.database.dao.ClientDao
import com.example.agencyos.features.crm.data.mapper.toDomain
import com.example.agencyos.features.crm.data.mapper.toEntity
import com.example.agencyos.features.crm.domain.model.Activity
import com.example.agencyos.features.crm.domain.model.Client
import com.example.agencyos.features.crm.domain.model.ClientContact
import com.example.agencyos.features.crm.domain.model.CustomField
import com.example.agencyos.features.crm.domain.model.CustomFieldValue
import com.example.agencyos.features.crm.domain.model.Tag
import com.example.agencyos.features.crm.domain.repository.CrmRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CrmRepositoryImpl @Inject constructor(
    private val clientDao: ClientDao
) : CrmRepository {

    override fun getClientsFlow(companyId: Long): Flow<List<Client>> {
        return clientDao.getClientsForCompanyFlow(companyId).map { list ->
            list.map { entity ->
                // Map basic client info
                entity.toDomain()
            }
        }
    }

    override suspend fun getClientById(id: Long): Client? {
        val clientEntity = clientDao.getClientById(id) ?: return null
        val leadEntity = clientDao.getLeadByClientId(id)
        return clientEntity.toDomain(
            leadSource = leadEntity?.source,
            estimatedValue = leadEntity?.estimatedValue,
            lostReason = leadEntity?.lostReason
        )
  }

    override suspend fun saveClient(client: Client): Long {
        val clientId = clientDao.insertClient(client.toEntity())
        if (client.leadSource != null || client.estimatedValue != null) {
            val lead = com.example.agencyos.core.database.entity.LeadEntity(
                clientId = clientId,
                source = client.leadSource ?: "Direct",
                estimatedValue = client.estimatedValue,
                pipelineStage = client.status.name,
                lostReason = client.lostReason
            )
            clientDao.insertLead(lead)
        }
        return clientId
    }

    override suspend fun deleteClient(client: Client) {
        clientDao.deleteClient(client.toEntity())
    }

    override suspend fun searchClients(companyId: Long, query: String): List<Client> {
        val searchPattern = "%$query%"
        return clientDao.searchClients(companyId, searchPattern).map { it.toDomain() }
    }

    override suspend fun updateLeadStage(clientId: Long, stage: String) {
        clientDao.updateClientStatus(clientId, stage)
    }

    // --- Contacts ---
    override fun getContactsForClient(clientId: Long): Flow<List<ClientContact>> {
        return clientDao.getContactsForClientFlow(clientId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun saveContact(contact: ClientContact): Long {
        return clientDao.insertContact(contact.toEntity())
    }

    override suspend fun deleteContact(contact: ClientContact) {
        clientDao.deleteContact(contact.toEntity())
    }

    // --- Activity Timeline ---
    override fun getActivityTimeline(clientId: Long): Flow<List<Activity>> {
        return clientDao.getActivitiesForClientFlow(clientId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun logActivity(activity: Activity): Long {
        return clientDao.insertActivity(activity.toEntity())
    }

    // --- Tags (Stubs for junction tables to avoid build errors) ---
    override fun getTagsFlow(): Flow<List<Tag>> {
        return flowOf(emptyList())
    }

    override suspend fun saveTag(tag: Tag): Long {
        return 0L
    }

    override suspend fun associateTagWithClient(clientId: Long, tagId: Long) {}

    override suspend fun removeTagFromClient(clientId: Long, tagId: Long) {}

    // --- Custom Fields ---
    override fun getCustomFields(): Flow<List<CustomField>> {
        return clientDao.getAllCustomFieldsFlow().map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun saveCustomField(field: CustomField): Long {
        return clientDao.insertCustomField(field.toEntity())
    }

    override suspend fun saveCustomFieldValue(value: CustomFieldValue) {
        clientDao.insertCustomFieldValue(value.toEntity())
    }

    override fun getCustomFieldValues(clientId: Long): Flow<List<CustomFieldValue>> {
        return clientDao.getCustomFieldValuesForClientFlow(clientId).map { list ->
            list.map { it.toDomain() }
        }
    }
}
