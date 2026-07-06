package com.example.agencyos.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.agencyos.core.database.entity.ClientContactEntity
import com.example.agencyos.core.database.entity.ClientEntity
import com.example.agencyos.core.database.entity.ActivityEntity
import com.example.agencyos.core.database.entity.CustomFieldEntity
import com.example.agencyos.core.database.entity.CustomFieldValueEntity
import com.example.agencyos.core.database.entity.LeadEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ClientDao {

    // --- Clients ---
    @Query("SELECT * FROM clients WHERE company_id = :companyId ORDER BY name ASC")
    fun getClientsForCompanyFlow(companyId: Long): Flow<List<ClientEntity>>

    @Query("SELECT * FROM clients WHERE id = :id")
    suspend fun getClientById(id: Long): ClientEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClient(client: ClientEntity): Long

    @Update
    suspend fun updateClient(client: ClientEntity)

    @Delete
    suspend fun deleteClient(client: ClientEntity)

    @Query("""
        SELECT DISTINCT c.* FROM clients c
        LEFT JOIN client_contacts cc ON c.id = cc.client_id
        WHERE c.company_id = :companyId AND (
            c.name LIKE :query OR
            c.website LIKE :query OR
            c.gst_number LIKE :query OR
            cc.name LIKE :query OR
            cc.email LIKE :query OR
            cc.phone LIKE :query
        )
        ORDER BY c.name ASC
    """)
    suspend fun searchClients(companyId: Long, query: String): List<ClientEntity>

    // --- Leads Pipeline ---
    @Query("SELECT * FROM leads WHERE client_id = :clientId")
    suspend fun getLeadByClientId(clientId: Long): LeadEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLead(lead: LeadEntity): Long

    @Query("UPDATE clients SET status = :stage WHERE id = :clientId")
    suspend fun updateClientStatus(clientId: Long, stage: String)

    // --- Contacts ---
    @Query("SELECT * FROM client_contacts WHERE client_id = :clientId ORDER BY name ASC")
    fun getContactsForClientFlow(clientId: Long): Flow<List<ClientContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: ClientContactEntity): Long

    @Delete
    suspend fun deleteContact(contact: ClientContactEntity)

    // --- Activity Timeline ---
    @Query("SELECT * FROM activities WHERE client_id = :clientId ORDER BY created_at DESC")
    fun getActivitiesForClientFlow(clientId: Long): Flow<List<ActivityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(activity: ActivityEntity): Long

    // --- Custom Fields ---
    @Query("SELECT * FROM custom_fields ORDER BY field_name ASC")
    fun getAllCustomFieldsFlow(): Flow<List<CustomFieldEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomField(field: CustomFieldEntity): Long

    @Query("SELECT * FROM custom_field_values WHERE client_id = :clientId")
    fun getCustomFieldValuesForClientFlow(clientId: Long): Flow<List<CustomFieldValueEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomFieldValue(value: CustomFieldValueEntity)
}
