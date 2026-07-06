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
import com.example.agencyos.core.database.entity.ProjectTemplateEntity
import com.example.agencyos.core.database.entity.ProjectTemplateMilestoneEntity
import com.example.agencyos.core.database.entity.ProjectTemplateTaskEntity
import com.example.agencyos.core.database.entity.ProjectTemplateChecklistEntity
import com.example.agencyos.core.database.entity.TimeLogEntity
import com.example.agencyos.core.database.entity.ProjectFileEntity
import com.example.agencyos.core.database.entity.TaskDependencyEntity
import com.example.agencyos.core.database.entity.WorkflowRuleEntity
import com.example.agencyos.core.database.entity.CredentialTypeEntity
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

    // --- Project Templates ---
    @Query("SELECT * FROM project_templates ORDER BY name ASC")
    fun getProjectTemplatesFlow(): Flow<List<ProjectTemplateEntity>>

    @Query("SELECT * FROM project_template_milestones WHERE template_id = :templateId")
    fun getTemplateMilestonesFlow(templateId: Long): Flow<List<ProjectTemplateMilestoneEntity>>

    @Query("SELECT * FROM project_template_tasks WHERE template_milestone_id = :milestoneId")
    fun getTemplateTasksFlow(milestoneId: Long): Flow<List<ProjectTemplateTaskEntity>>

    @Query("SELECT * FROM project_template_checklists WHERE template_task_id = :taskId")
    fun getTemplateChecklistsFlow(taskId: Long): Flow<List<ProjectTemplateChecklistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjectTemplate(template: ProjectTemplateEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjectTemplateMilestone(milestone: ProjectTemplateMilestoneEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjectTemplateTask(task: ProjectTemplateTaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjectTemplateChecklist(checklist: ProjectTemplateChecklistEntity): Long

    // --- Time Logs ---
    @Query("SELECT * FROM time_logs WHERE task_id = :taskId ORDER BY started_at DESC")
    fun getTimeLogsForTaskFlow(taskId: Long): Flow<List<TimeLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimeLog(log: TimeLogEntity): Long

    @Delete
    suspend fun deleteTimeLog(log: TimeLogEntity)

    // --- Project Files ---
    @Query("SELECT * FROM project_files WHERE project_id = :projectId ORDER BY uploaded_at DESC")
    fun getProjectFilesFlow(projectId: Long): Flow<List<ProjectFileEntity>>

    @Query("SELECT * FROM project_files WHERE project_id = :projectId AND category = :category ORDER BY uploaded_at DESC")
    fun getProjectFilesByCategoryFlow(projectId: Long, category: String): Flow<List<ProjectFileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjectFile(file: ProjectFileEntity): Long

    @Delete
    suspend fun deleteProjectFile(file: ProjectFileEntity)

    // --- Task Dependencies ---
    @Query("SELECT * FROM tasks WHERE id IN (SELECT predecessor_task_id FROM task_dependencies WHERE successor_task_id = :taskId)")
    fun getPredecessorTasksFlow(taskId: Long): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTaskDependency(dependency: TaskDependencyEntity)

    @Delete
    suspend fun deleteTaskDependency(dependency: TaskDependencyEntity)

    // --- Workflow Rules ---
    @Query("SELECT * FROM workflow_rules WHERE is_active = 1")
    fun getActiveWorkflowRulesFlow(): Flow<List<WorkflowRuleEntity>>

    @Query("SELECT * FROM workflow_rules WHERE trigger_type = :triggerType AND is_active = 1")
    fun getWorkflowRulesByTriggerFlow(triggerType: String): Flow<List<WorkflowRuleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkflowRule(rule: WorkflowRuleEntity): Long

    // --- Credential Types ---
    @Query("SELECT * FROM credential_types ORDER BY name ASC")
    fun getCredentialTypesFlow(): Flow<List<CredentialTypeEntity>>

    @Query("SELECT * FROM credential_types WHERE id = :id")
    suspend fun getCredentialTypeById(id: Long): CredentialTypeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCredentialType(type: CredentialTypeEntity): Long

    // --- Global Search Queries ---
    @Query("SELECT * FROM tasks WHERE project_id = :projectId AND (title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%')")
    fun searchTasksFlow(projectId: Long, query: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM project_files WHERE project_id = :projectId AND name LIKE '%' || :query || '%'")
    fun searchFilesFlow(projectId: Long, query: String): Flow<List<ProjectFileEntity>>

    @Query("SELECT * FROM credentials WHERE project_id = :projectId AND label LIKE '%' || :query || '%'")
    fun searchCredentialsFlow(projectId: Long, query: String): Flow<List<CredentialEntity>>
}
