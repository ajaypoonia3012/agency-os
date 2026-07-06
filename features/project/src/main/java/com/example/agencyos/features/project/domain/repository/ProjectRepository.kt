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

    // Secure Vault (Automated encryption via HashUtils/Security module)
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
}
