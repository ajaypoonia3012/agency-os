package com.example.agencyos.features.project.data.repository

import com.example.agencyos.core.database.dao.ProjectDao
import com.example.agencyos.core.security.CryptoEngine
import com.example.agencyos.features.project.data.mapper.toDomain
import com.example.agencyos.features.project.data.mapper.toEntity
import com.example.agencyos.features.project.domain.model.*
import com.example.agencyos.features.project.domain.repository.ProjectRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProjectRepositoryImpl @Inject constructor(
    private val projectDao: ProjectDao,
    private val cryptoEngine: CryptoEngine
) : ProjectRepository {

    override fun getProjectsForClient(clientId: Long): Flow<List<Project>> {
        return projectDao.getProjectsForClientFlow(clientId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun getProjectById(id: Long): Project? {
        return projectDao.getProjectById(id)?.toDomain()
    }

    override suspend fun saveProject(project: Project): Long {
        return projectDao.insertProject(project.toEntity())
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
        return projectDao.insertTask(task.toEntity())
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
                    label = entity.label,
                    username = try { cryptoEngine.decrypt(entity.encryptedUsername) } catch (e: Exception) { "" },
                    password = try { cryptoEngine.decrypt(entity.encryptedPassword) } catch (e: Exception) { "" },
                    notes = entity.encryptedNotes?.let { 
                        try { cryptoEngine.decrypt(it) } catch (e: Exception) { "" }
                    },
                    category = CredentialCategory.fromString(entity.category),
                    updatedAt = entity.updatedAt
                )
            }
        }
    }

    override suspend fun saveCredential(credential: Credential): Long {
        val entity = com.example.agencyos.core.database.entity.CredentialEntity(
            id = credential.id,
            projectId = credential.projectId,
            label = credential.label,
            encryptedUsername = cryptoEngine.encrypt(credential.username),
            encryptedPassword = cryptoEngine.encrypt(credential.password),
            encryptedNotes = credential.notes?.let { cryptoEngine.encrypt(it) },
            category = credential.category.name,
            updatedAt = System.currentTimeMillis()
        )
        return projectDao.insertCredential(entity)
    }

    // --- Hosting & Domains ---
    override fun getHostingConfig(projectId: Long): Flow<HostingConfig?> {
        return projectDao.getHostingConfigForProjectFlow(projectId).map { it?.toDomain() }
    }

    override suspend fun saveHostingConfig(config: HostingConfig): Long {
        return projectDao.insertHostingConfig(config.toEntity())
    }

    override fun getDomainsForClient(clientId: Long): Flow<List<Domain>> {
        return projectDao.getDomainsForClientFlow(clientId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun saveDomain(domain: Domain): Long {
        return projectDao.insertDomain(domain.toEntity())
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
}
