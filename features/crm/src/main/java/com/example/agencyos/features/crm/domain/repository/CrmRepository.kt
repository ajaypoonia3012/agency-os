package com.example.agencyos.features.crm.domain.repository

import com.example.agencyos.features.crm.domain.model.Client
import com.example.agencyos.features.crm.domain.model.ClientContact
import com.example.agencyos.features.crm.domain.model.Activity
import com.example.agencyos.features.crm.domain.model.Tag
import com.example.agencyos.features.crm.domain.model.CustomField
import com.example.agencyos.features.crm.domain.model.CustomFieldValue
import kotlinx.coroutines.flow.Flow

interface CrmRepository {
    // Client Core
    fun getClientsFlow(companyId: Long): Flow<List<Client>>
    suspend fun getClientById(id: Long): Client?
    suspend fun saveClient(client: Client): Long
    suspend fun deleteClient(client: Client)
    suspend fun searchClients(companyId: Long, query: String): List<Client>

    // Lead Pipeline
    suspend fun updateLeadStage(clientId: Long, stage: String)

    // Multi-contacts
    fun getContactsForClient(clientId: Long): Flow<List<ClientContact>>
    suspend fun saveContact(contact: ClientContact): Long
    suspend fun deleteContact(contact: ClientContact)

    // Activity Timeline
    fun getActivityTimeline(clientId: Long): Flow<List<Activity>>
    suspend fun logActivity(activity: Activity): Long

    // Tags
    fun getTagsFlow(): Flow<List<Tag>>
    suspend fun saveTag(tag: Tag): Long
    suspend fun associateTagWithClient(clientId: Long, tagId: Long)
    suspend fun removeTagFromClient(clientId: Long, tagId: Long)

    // Custom Fields
    fun getCustomFields(): Flow<List<CustomField>>
    suspend fun saveCustomField(field: CustomField): Long
    suspend fun saveCustomFieldValue(value: CustomFieldValue)
    fun getCustomFieldValues(clientId: Long): Flow<List<CustomFieldValue>>
}
