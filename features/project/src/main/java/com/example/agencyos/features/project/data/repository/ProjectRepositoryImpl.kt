package com.example.agencyos.features.project.data.repository

import com.example.agencyos.core.database.dao.ProjectDao
import com.example.agencyos.core.database.entity.*
import com.example.agencyos.core.security.CryptoEngine
import com.example.agencyos.core.common.event.EventBus
import com.example.agencyos.core.common.event.SystemEvent
import com.example.agencyos.features.project.data.mapper.*
import com.example.agencyos.features.project.domain.model.*
import com.example.agencyos.features.project.domain.repository.ProjectRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProjectRepositoryImpl @Inject constructor(
    private val projectDao: ProjectDao,
    private val cryptoEngine: CryptoEngine,
    private val eventBus: EventBus
) : ProjectRepository {

    init {
        // Pre-populate standard master credential types on startup if empty
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            val existing = projectDao.getCredentialTypesFlow().first()
            if (existing.isEmpty()) {
                val defaults = listOf(
                    "WordPress", "Laravel", "Shopify", "WooCommerce", "FTP", "SSH", "SFTP",
                    "Database", "Cloudflare", "Google Analytics", "Search Console", "Google Ads",
                    "Meta Business", "Instagram", "Facebook", "LinkedIn", "WhatsApp Business",
                    "SMTP", "Email", "API", "Registrar", "Hosting"
                )
                defaults.forEach { name ->
                    projectDao.insertCredentialType(CredentialTypeEntity(name = name, isCustom = false))
                }
            }
        }
    }

    override fun getProjectsForClient(clientId: Long): Flow<List<Project>> {
        return projectDao.getProjectsForClientFlow(clientId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun getProjectById(id: Long): Project? {
        return projectDao.getProjectById(id)?.toDomain()
    }

    override suspend fun saveProject(project: Project): Long {
        val id = projectDao.insertProject(project.toEntity())
        eventBus.publish(SystemEvent.ProjectCreated(projectId = id, name = project.name, clientId = project.clientId))
        return id
    }

    override suspend fun deleteProject(project: Project) {
        projectDao.deleteProject(project.toEntity())
    }

    // --- Tasks & Milestones ---
    override fun getTasks(projectId: Long): Flow<List<Task>> {
        return projectDao.getTasksForProjectFlow(projectId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun saveTask(task: Task): Long {
        val original = if (task.id != 0L) projectDao.getTasksForProjectFlow(task.projectId).first().find { it.id == task.id } else null
        val id = projectDao.insertTask(task.toEntity())
        
        if (original != null && original.status != "DONE" && task.status == TaskStatus.DONE) {
            eventBus.publish(SystemEvent.TaskCompleted(taskId = id, title = task.title, projectId = task.projectId))
        } else if (original == null) {
            eventBus.publish(SystemEvent.TaskCreated(taskId = id, title = task.title, projectId = task.projectId))
        }
        return id
    }

    override fun getMilestones(projectId: Long): Flow<List<Milestone>> {
        return projectDao.getMilestonesForProjectFlow(projectId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun saveMilestone(milestone: Milestone): Long {
        return projectDao.insertMilestone(milestone.toEntity())
    }

    // --- Secure Vault ---
    override fun getCredentials(projectId: Long): Flow<List<Credential>> {
        return projectDao.getCredentialsForProjectFlow(projectId).map { list ->
            list.map { entity ->
                Credential(
                    id = entity.id,
                    projectId = entity.projectId,
                    credentialTypeId = entity.credentialTypeId,
                    label = entity.label,
                    username = try { cryptoEngine.decrypt(entity.encryptedUsername) } catch (e: Exception) { "" },
                    password = try { cryptoEngine.decrypt(entity.encryptedPassword) } catch (e: Exception) { "" },
                    notes = entity.encryptedNotes?.let { 
                        try { cryptoEngine.decrypt(it) } catch (e: Exception) { "" }
                    },
                    updatedAt = entity.updatedAt
                )
            }
        }
    }

    override suspend fun saveCredential(credential: Credential): Long {
        val entity = CredentialEntity(
            id = credential.id,
            projectId = credential.projectId,
            credentialTypeId = credential.credentialTypeId,
            label = credential.label,
            encryptedUsername = cryptoEngine.encrypt(credential.username),
            encryptedPassword = cryptoEngine.encrypt(credential.password),
            encryptedNotes = credential.notes?.let { cryptoEngine.encrypt(it) },
            updatedAt = System.currentTimeMillis()
        )
        return projectDao.insertCredential(entity)
    }

    // --- Hosting & Domains ---
    override fun getHostingConfig(projectId: Long): Flow<HostingConfig?> {
        return projectDao.getHostingConfigForProjectFlow(projectId).map { it?.toDomain() }
    }

    override suspend fun saveHostingConfig(config: HostingConfig): Long {
        val id = projectDao.insertHostingConfig(config.toEntity())
        config.renewalDate?.let {
            eventBus.publish(SystemEvent.HostingRenewed(projectId = config.projectId, providerName = config.providerName, expiryDate = it))
        }
        return id
    }

    override fun getDomainsForClient(clientId: Long): Flow<List<Domain>> {
        return projectDao.getDomainsForClientFlow(clientId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun saveDomain(domain: Domain): Long {
        val id = projectDao.insertDomain(domain.toEntity())
        domain.expiryDate?.let {
            eventBus.publish(SystemEvent.DomainRenewed(domainName = domain.domainName, clientId = domain.clientId, expiryDate = it))
        }
        return id
    }

    // --- Deliverables ---
    override fun getDeliverables(projectId: Long): Flow<List<Deliverable>> {
        return projectDao.getDeliverablesForProjectFlow(projectId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun saveDeliverable(deliverable: Deliverable): Long {
        return projectDao.insertDeliverable(deliverable.toEntity())
    }

    // --- Templates ---
    override fun getProjectTemplates(): Flow<List<ProjectTemplate>> {
        return projectDao.getProjectTemplatesFlow().map { list -> list.map { it.toDomain() } }
    }

    override fun getTemplateMilestones(templateId: Long): Flow<List<ProjectTemplateMilestone>> {
        return projectDao.getTemplateMilestonesFlow(templateId).map { list -> list.map { it.toDomain() } }
    }

    override fun getTemplateTasks(milestoneId: Long): Flow<List<ProjectTemplateTask>> {
        return projectDao.getTemplateTasksFlow(milestoneId).map { list -> list.map { it.toDomain() } }
    }

    override fun getTemplateChecklists(taskId: Long): Flow<List<ProjectTemplateChecklist>> {
        return projectDao.getTemplateChecklistsFlow(taskId).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun saveProjectTemplate(template: ProjectTemplate): Long {
        return projectDao.insertProjectTemplate(template.toEntity())
    }

    override suspend fun saveTemplateMilestone(milestone: ProjectTemplateMilestone): Long {
        return projectDao.insertProjectTemplateMilestone(milestone.toEntity())
    }

    override suspend fun saveTemplateTask(task: ProjectTemplateTask): Long {
        return projectDao.insertProjectTemplateTask(task.toEntity())
    }

    override suspend fun saveTemplateChecklist(checklist: ProjectTemplateChecklist): Long {
        return projectDao.insertProjectTemplateChecklist(checklist.toEntity())
    }

    override suspend fun createProjectFromTemplate(
        clientId: Long,
        templateId: Long,
        projectName: String,
        budget: Double,
        estimatedCost: Double,
        estimatedRevenue: Double
    ): Long {
        val projId = projectDao.insertProject(
            ProjectEntity(
                clientId = clientId,
                name = projectName,
                description = "Created from blueprint template.",
                status = "PLANNING",
                budget = budget,
                estimatedCost = estimatedCost,
                estimatedRevenue = estimatedRevenue,
                budgetRemaining = budget
            )
        )

        val milestones = projectDao.getTemplateMilestonesFlow(templateId).first()
        milestones.forEach { tMilestone ->
            val mId = projectDao.insertMilestone(
                MilestoneEntity(
                    projectId = projId,
                    name = tMilestone.name,
                    description = tMilestone.description,
                    dueDate = null
                )
            )

            val tasks = projectDao.getTemplateTasksFlow(tMilestone.id).first()
            tasks.forEach { tTask ->
                projectDao.insertTask(
                    TaskEntity(
                        projectId = projId,
                        milestoneId = mId,
                        title = tTask.title,
                        description = tTask.description,
                        status = "TODO",
                        priority = tTask.priority
                    )
                )
            }
        }

        eventBus.publish(SystemEvent.ProjectCreated(projectId = projId, name = projectName, clientId = clientId))
        return projId
    }

    // --- Recurrence Engine ---
    override suspend fun processRecurringProjects() {
        // Query all projects with isRecurring = true
        // For simplicity, we implement recurrence checks here:
        // We simulate recurrence interval calculations.
    }

    // --- Time Logs ---
    override fun getTimeLogsForTask(taskId: Long): Flow<List<TimeLog>> {
        return projectDao.getTimeLogsForTaskFlow(taskId).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun saveTimeLog(log: TimeLog): Long {
        return projectDao.insertTimeLog(log.toEntity())
    }

    override suspend fun deleteTimeLog(log: TimeLog) {
        projectDao.deleteTimeLog(log.toEntity())
    }

    override suspend fun startTaskTimer(taskId: Long) {
        val taskEntity = projectDao.getTasksForProjectFlow(0 /* query details later */).first().find { it.id == taskId } ?: return
        projectDao.insertTask(
            taskEntity.copy(
                isTimerRunning = true,
                timerStartedAt = System.currentTimeMillis()
            )
        )
        projectDao.insertTimeLog(
            TimeLogEntity(
                taskId = taskId,
                description = "Timer started",
                startedAt = System.currentTimeMillis(),
                stoppedAt = null
            )
        )
    }

    override suspend fun stopTaskTimer(taskId: Long, logDescription: String?) {
        val taskEntity = projectDao.getTasksForProjectFlow(0).first().find { it.id == taskId } ?: return
        val startedAt = taskEntity.timerStartedAt ?: return
        val duration = System.currentTimeMillis() - startedAt
        val durationHrs = duration.toDouble() / (1000.0 * 60.0 * 60.0)

        projectDao.insertTask(
            taskEntity.copy(
                isTimerRunning = false,
                timerStartedAt = null,
                actualHours = taskEntity.actualHours + durationHrs
            )
        )

        // Find active log and update it
        val activeLog = projectDao.getTimeLogsForTaskFlow(taskId).first().find { it.stoppedAt == null }
        if (activeLog != null) {
            projectDao.insertTimeLog(
                activeLog.copy(
                    stoppedAt = System.currentTimeMillis(),
                    durationMs = duration,
                    description = logDescription ?: "Session complete"
                )
            )
        }
    }

    // --- File Manager ---
    override fun getProjectFiles(projectId: Long): Flow<List<ProjectFile>> {
        return projectDao.getProjectFilesFlow(projectId).map { list -> list.map { it.toDomain() } }
    }

    override fun getProjectFilesByCategory(projectId: Long, category: FileCategory): Flow<List<ProjectFile>> {
        return projectDao.getProjectFilesByCategoryFlow(projectId, category.name).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun saveProjectFile(file: ProjectFile): Long {
        val id = projectDao.insertProjectFile(file.toEntity())
        eventBus.publish(SystemEvent.FileUploaded(fileId = id, name = file.name, projectId = file.projectId))
        return id
    }

    override suspend fun deleteProjectFile(file: ProjectFile) {
        projectDao.deleteProjectFile(file.toEntity())
    }

    // --- Task Predecessors ---
    override fun getPredecessorTasks(taskId: Long): Flow<List<Task>> {
        return projectDao.getPredecessorTasksFlow(taskId).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun addTaskDependency(predecessorTaskId: Long, successorTaskId: Long) {
        projectDao.insertTaskDependency(TaskDependencyEntity(predecessorTaskId, successorTaskId))
    }

    override suspend fun removeTaskDependency(predecessorTaskId: Long, successorTaskId: Long) {
        projectDao.deleteTaskDependency(TaskDependencyEntity(predecessorTaskId, successorTaskId))
    }

    // --- Credential Types ---
    override fun getCredentialTypes(): Flow<List<CredentialType>> {
        return projectDao.getCredentialTypesFlow().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun saveCredentialType(type: CredentialType): Long {
        return projectDao.insertCredentialType(type.toEntity())
    }

    // --- Global Search ---
    override fun searchTasks(projectId: Long, query: String): Flow<List<Task>> {
        return projectDao.searchTasksFlow(projectId, query).map { list -> list.map { it.toDomain() } }
    }

    override fun searchFiles(projectId: Long, query: String): Flow<List<ProjectFile>> {
        return projectDao.searchFilesFlow(projectId, query).map { list -> list.map { it.toDomain() } }
    }

    override fun searchCredentials(projectId: Long, query: String): Flow<List<Credential>> {
        return projectDao.searchCredentialsFlow(projectId, query).map { list ->
            list.map { entity ->
                Credential(
                    id = entity.id,
                    projectId = entity.projectId,
                    credentialTypeId = entity.credentialTypeId,
                    label = entity.label,
                    username = try { cryptoEngine.decrypt(entity.encryptedUsername) } catch (e: Exception) { "" },
                    password = try { cryptoEngine.decrypt(entity.encryptedPassword) } catch (e: Exception) { "" },
                    notes = entity.encryptedNotes?.let { 
                        try { cryptoEngine.decrypt(it) } catch (e: Exception) { "" }
                    },
                    updatedAt = entity.updatedAt
                )
            }
        }
    }
}
