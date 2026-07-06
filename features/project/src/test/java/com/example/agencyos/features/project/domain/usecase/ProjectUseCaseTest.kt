package com.example.agencyos.features.project.domain.usecase

import com.example.agencyos.core.common.coroutines.DispatcherProvider
import com.example.agencyos.core.common.result.Result
import com.example.agencyos.features.project.domain.model.*
import com.example.agencyos.features.project.domain.repository.ProjectRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FakeProjectRepository : ProjectRepository {
    private val projects = mutableListOf<Project>()
    private val tasks = mutableListOf<Task>()
    private val milestones = mutableListOf<Milestone>()
    private val credentials = mutableListOf<Credential>()
    private val deliverables = mutableListOf<Deliverable>()
    private var hostingConfig: HostingConfig? = null
    private val domains = mutableListOf<Domain>()

    override fun getProjectsForClient(clientId: Long): Flow<List<Project>> = flowOf(projects.filter { it.clientId == clientId })

    override suspend fun getProjectById(id: Long): Project? = projects.find { it.id == id }

    override suspend fun saveProject(project: Project): Long {
        val finalProject = if (project.id == 0L) project.copy(id = (projects.size + 1).toLong()) else project
        projects.removeIf { it.id == finalProject.id }
        projects.add(finalProject)
        return finalProject.id
    }

    override suspend fun deleteProject(project: Project) {
        projects.removeIf { it.id == project.id }
    }

    override fun getTasks(projectId: Long): Flow<List<Task>> = flowOf(tasks.filter { it.projectId == projectId })

    override suspend fun saveTask(task: Task): Long {
        val finalTask = if (task.id == 0L) task.copy(id = (tasks.size + 1).toLong()) else task
        tasks.removeIf { it.id == finalTask.id }
        tasks.add(finalTask)
        return finalTask.id
    }

    override fun getMilestones(projectId: Long): Flow<List<Milestone>> = flowOf(milestones.filter { it.projectId == projectId })

    override suspend fun saveMilestone(milestone: Milestone): Long {
        val finalMilestone = if (milestone.id == 0L) milestone.copy(id = (milestones.size + 1).toLong()) else milestone
        milestones.removeIf { it.id == finalMilestone.id }
        milestones.add(finalMilestone)
        return finalMilestone.id
    }

    override fun getCredentials(projectId: Long): Flow<List<Credential>> = flowOf(credentials.filter { it.projectId == projectId })

    override suspend fun saveCredential(credential: Credential): Long {
        val finalCred = if (credential.id == 0L) credential.copy(id = (credentials.size + 1).toLong()) else credential
        credentials.removeIf { it.id == finalCred.id }
        credentials.add(finalCred)
        return finalCred.id
    }

    override fun getHostingConfig(projectId: Long): Flow<HostingConfig?> = flowOf(hostingConfig?.takeIf { it.projectId == projectId })

    override suspend fun saveHostingConfig(config: HostingConfig): Long {
        hostingConfig = config
        return 1L
    }

    override fun getDomainsForClient(clientId: Long): Flow<List<Domain>> = flowOf(domains.filter { it.clientId == clientId })

    override suspend fun saveDomain(domain: Domain): Long {
        val finalDomain = if (domain.id == 0L) domain.copy(id = (domains.size + 1).toLong()) else domain
        domains.removeIf { it.id == finalDomain.id }
        domains.add(finalDomain)
        return finalDomain.id
    }

    override fun getDeliverables(projectId: Long): Flow<List<Deliverable>> = flowOf(deliverables.filter { it.projectId == projectId })

    override suspend fun saveDeliverable(deliverable: Deliverable): Long {
        val finalDeliv = if (deliverable.id == 0L) deliverable.copy(id = (deliverables.size + 1).toLong()) else deliverable
        deliverables.removeIf { it.id == finalDeliv.id }
        deliverables.add(finalDeliv)
        return finalDeliv.id
    }
}

class TestDispatcherProvider : DispatcherProvider {
    override val main: CoroutineDispatcher = Dispatchers.Unconfined
    override val io: CoroutineDispatcher = Dispatchers.Unconfined
    override val default: CoroutineDispatcher = Dispatchers.Unconfined
    override val unconfined: CoroutineDispatcher = Dispatchers.Unconfined
}

class ProjectUseCaseTest {

    private lateinit var projectRepository: ProjectRepository
    private lateinit var getProjectsUseCase: GetProjectsUseCase
    private lateinit var saveProjectUseCase: SaveProjectUseCase
    private lateinit var saveTaskUseCase: SaveTaskUseCase

    @Before
    fun setUp() {
        projectRepository = FakeProjectRepository()
        val dispatchers = TestDispatcherProvider()
        getProjectsUseCase = GetProjectsUseCase(projectRepository, dispatchers)
        saveProjectUseCase = SaveProjectUseCase(projectRepository, dispatchers)
        saveTaskUseCase = SaveTaskUseCase(projectRepository, dispatchers)
    }

    @Test
    fun testSaveProjectAndListLoading() = runTest {
        val project = Project(
            clientId = 1L,
            name = "E-Commerce Website Build",
            status = ProjectStatus.ACTIVE,
            budget = 120000.0
        )
        val result = saveProjectUseCase(project)
        assertTrue(result is Result.Success)
        val projectId = (result as Result.Success).data
        assertEquals(1L, projectId)

        val projectList = mutableListOf<Project>()
        getProjectsUseCase(1L).collect { res ->
            if (res is Result.Success) {
                projectList.addAll(res.data)
            }
        }
        assertEquals(1, projectList.size)
        assertEquals("E-Commerce Website Build", projectList.first().name)
    }

    @Test
    fun testTaskStatusTransitions() = runTest {
        val task = Task(
            projectId = 1L,
            title = "Integrate Payment Gateway",
            description = "Setup Razorpay standard integration.",
            status = TaskStatus.TODO
        )
        val saveResult = saveTaskUseCase(task)
        assertTrue(saveResult is Result.Success)
        val taskId = (saveResult as Result.Success).data
        assertEquals(1L, taskId)

        val taskList = mutableListOf<Task>()
        projectRepository.getTasks(1L).collect { taskList.addAll(it) }
        val loadedTask = taskList.first()
        assertEquals(TaskStatus.TODO, loadedTask.status)

        // Move to IN_PROGRESS
        projectRepository.saveTask(loadedTask.copy(status = TaskStatus.IN_PROGRESS))
        val updatedList = mutableListOf<Task>()
        projectRepository.getTasks(1L).collect { updatedList.addAll(it) }
        assertEquals(TaskStatus.IN_PROGRESS, updatedList.first().status)
    }
}
