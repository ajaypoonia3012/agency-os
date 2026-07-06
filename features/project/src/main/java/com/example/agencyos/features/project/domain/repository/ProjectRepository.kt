package com.example.agencyos.features.project.domain.repository

import com.example.agencyos.features.project.domain.model.*
import kotlinx.coroutines.flow.Flow

interface ProjectRepository {
    // Projects
    fun getProjectsForClient(clientId: Long): Flow<List<Project>>
    suspend fun getProjectById(id: Long): Project?
    suspend fun saveProject(project: Project): Long
    suspend fun deleteProject(project: Project)

    // Tasks & Milestones
    fun getTasks(projectId: Long): Flow<List<Task>>
    suspend fun saveTask(task: Task): Long
    fun getMilestones(projectId: Long): Flow<List<Milestone>>
    suspend fun saveMilestone(milestone: Milestone): Long

    // Secure Vault
    fun getCredentials(projectId: Long): Flow<List<Credential>>
    suspend fun saveCredential(credential: Credential): Long

    // Domain & Hosting
    fun getHostingConfig(projectId: Long): Flow<HostingConfig?>
    suspend fun saveHostingConfig(config: HostingConfig): Long
    fun getDomainsForClient(clientId: Long): Flow<List<Domain>>
    suspend fun saveDomain(domain: Domain): Long

    // Deliverables
    fun getDeliverables(projectId: Long): Flow<List<Deliverable>>
    suspend fun saveDeliverable(deliverable: Deliverable): Long

    // --- Architectural Upgrades ---

    // Project Templates
    fun getProjectTemplates(): Flow<List<ProjectTemplate>>
    fun getTemplateMilestones(templateId: Long): Flow<List<ProjectTemplateMilestone>>
    fun getTemplateTasks(milestoneId: Long): Flow<List<ProjectTemplateTask>>
    fun getTemplateChecklists(taskId: Long): Flow<List<ProjectTemplateChecklist>>
    suspend fun saveProjectTemplate(template: ProjectTemplate): Long
    suspend fun saveTemplateMilestone(milestone: ProjectTemplateMilestone): Long
    suspend fun saveTemplateTask(task: ProjectTemplateTask): Long
    suspend fun saveTemplateChecklist(checklist: ProjectTemplateChecklist): Long
    suspend fun createProjectFromTemplate(
        clientId: Long,
        templateId: Long,
        projectName: String,
        budget: Double,
        estimatedCost: Double,
        estimatedRevenue: Double
    ): Long

    // Recurrence Engine
    suspend fun processRecurringProjects()

    // Time Tracking
    fun getTimeLogsForTask(taskId: Long): Flow<List<TimeLog>>
    suspend fun saveTimeLog(log: TimeLog): Long
    suspend fun deleteTimeLog(log: TimeLog)
    suspend fun startTaskTimer(taskId: Long)
    suspend fun stopTaskTimer(taskId: Long, logDescription: String?)

    // Project File Manager
    fun getProjectFiles(projectId: Long): Flow<List<ProjectFile>>
    fun getProjectFilesByCategory(projectId: Long, category: FileCategory): Flow<List<ProjectFile>>
    suspend fun saveProjectFile(file: ProjectFile): Long
    suspend fun deleteProjectFile(file: ProjectFile)

    // Predecessor Dependencies
    fun getPredecessorTasks(taskId: Long): Flow<List<Task>>
    suspend fun addTaskDependency(predecessorTaskId: Long, successorTaskId: Long)
    suspend fun removeTaskDependency(predecessorTaskId: Long, successorTaskId: Long)

    // Credential Types
    fun getCredentialTypes(): Flow<List<CredentialType>>
    suspend fun saveCredentialType(type: CredentialType): Long

    // Global Search Queries
    fun searchTasks(projectId: Long, query: String): Flow<List<Task>>
    fun searchFiles(projectId: Long, query: String): Flow<List<ProjectFile>>
    fun searchCredentials(projectId: Long, query: String): Flow<List<Credential>>
}
