package com.example.agencyos.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.agencyos.core.database.entity.ProjectEntity
import com.example.agencyos.core.database.entity.MilestoneEntity
import com.example.agencyos.core.database.entity.TaskEntity
import com.example.agencyos.core.database.entity.CredentialEntity
import com.example.agencyos.core.database.entity.HostingConfigEntity
import com.example.agencyos.core.database.entity.DomainEntity
import com.example.agencyos.core.database.entity.DeliverableEntity
import com.example.agencyos.core.database.entity.AutomationEntity
import com.example.agencyos.core.database.entity.EventLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {

    // --- Projects ---
    @Query("SELECT * FROM projects WHERE client_id = :clientId ORDER BY name ASC")
    fun getProjectsForClientFlow(clientId: Long): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :id")
    suspend fun getProjectById(id: Long): ProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectEntity): Long

    @Update
    suspend fun updateProject(project: ProjectEntity)

    @Delete
    suspend fun deleteProject(project: ProjectEntity)

    // --- Tasks & Milestones ---
    @Query("SELECT * FROM tasks WHERE project_id = :projectId ORDER BY created_at DESC")
    fun getTasksForProjectFlow(projectId: Long): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Query("SELECT * FROM milestones WHERE project_id = :projectId ORDER BY due_date ASC")
    fun getMilestonesForProjectFlow(projectId: Long): Flow<List<MilestoneEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMilestone(milestone: MilestoneEntity): Long

    // --- Credentials Vault ---
    @Query("SELECT * FROM credentials WHERE project_id = :projectId ORDER BY label ASC")
    fun getCredentialsForProjectFlow(projectId: Long): Flow<List<CredentialEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCredential(credential: CredentialEntity): Long

    // --- Hosting & Domains ---
    @Query("SELECT * FROM hosting_configs WHERE project_id = :projectId LIMIT 1")
    fun getHostingConfigForProjectFlow(projectId: Long): Flow<HostingConfigEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHostingConfig(config: HostingConfigEntity): Long

    @Query("SELECT * FROM domains WHERE client_id = :clientId ORDER BY domain_name ASC")
    fun getDomainsForClientFlow(clientId: Long): Flow<List<DomainEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDomain(domain: DomainEntity): Long

    // --- Deliverables ---
    @Query("SELECT * FROM deliverables WHERE project_id = :projectId ORDER BY title ASC")
    fun getDeliverablesForProjectFlow(projectId: Long): Flow<List<DeliverableEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeliverable(deliverable: DeliverableEntity): Long

    // --- Automations ---
    @Query("SELECT * FROM automations WHERE project_id = :projectId ORDER BY name ASC")
    fun getAutomationsForProjectFlow(projectId: Long): Flow<List<AutomationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAutomation(automation: AutomationEntity): Long

    // --- Event Audit Logs ---
    @Query("SELECT * FROM event_logs WHERE client_id = :clientId ORDER BY timestamp DESC")
    fun getEventLogsForClientFlow(clientId: Long): Flow<List<EventLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEventLog(log: EventLogEntity): Long
}
