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

    // Upgraded Fake Data Stores
    private val templates = mutableListOf<ProjectTemplate>()
    private val templateMilestones = mutableListOf<ProjectTemplateMilestone>()
    private val templateTasks = mutableListOf<ProjectTemplateTask>()
    private val templateChecklists = mutableListOf<ProjectTemplateChecklist>()
    private val timeLogs = mutableListOf<TimeLog>()
    private val projectFiles = mutableListOf<ProjectFile>()
    private val dependencies = mutableListOf<Pair<Long, Long>>() // Predecessor -> Successor
    private val credentialTypes = mutableListOf<CredentialType>()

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

    // --- Templates Upgrades ---
    override fun getProjectTemplates(): Flow<List<ProjectTemplate>> = flowOf(templates)
    override fun getTemplateMilestones(templateId: Long): Flow<List<ProjectTemplateMilestone>> = flowOf(templateMilestones.filter { it.templateId == templateId })
    override fun getTemplateTasks(milestoneId: Long): Flow<List<ProjectTemplateTask>> = flowOf(templateTasks.filter { it.templateMilestoneId == milestoneId })
    override fun getTemplateChecklists(taskId: Long): Flow<List<ProjectTemplateChecklist>> = flowOf(templateChecklists.filter { it.templateTaskId == taskId })

    override suspend fun saveProjectTemplate(template: ProjectTemplate): Long {
        val final = if (template.id == 0L) template.copy(id = (templates.size + 1).toLong()) else template
        templates.add(final)
        return final.id
    }

    override suspend fun saveTemplateMilestone(milestone: ProjectTemplateMilestone): Long {
        val final = if (milestone.id == 0L) milestone.copy(id = (templateMilestones.size + 1).toLong()) else milestone
        templateMilestones.add(final)
        return final.id
    }

    override suspend fun saveTemplateTask(task: ProjectTemplateTask): Long {
        val final = if (task.id == 0L) task.copy(id = (templateTasks.size + 1).toLong()) else task
        templateTasks.add(final)
        return final.id
    }

    override suspend fun saveTemplateChecklist(checklist: ProjectTemplateChecklist): Long {
        val final = if (checklist.id == 0L) checklist.copy(id = (templateChecklists.size + 1).toLong()) else checklist
        templateChecklists.add(final)
        return final.id
    }

    override suspend fun createProjectFromTemplate(
        clientId: Long,
        templateId: Long,
        projectName: String,
        budget: Double,
        estimatedCost: Double,
        estimatedRevenue: Double
    ): Long {
        val projId = saveProject(
            Project(
                clientId = clientId,
                name = projectName,
                description = "Blueprint template project",
                budget = budget,
                estimatedCost = estimatedCost,
                estimatedRevenue = estimatedRevenue
            )
        )

        templateMilestones.filter { it.templateId == templateId }.forEach { tMilestone ->
            val mId = saveMilestone(Milestone(projectId = projId, name = tMilestone.name, description = tMilestone.description, dueDate = null))
            templateTasks.filter { it.templateMilestoneId == tMilestone.id }.forEach { tTask ->
                saveTask(Task(projectId = projId, milestoneId = mId, title = tTask.title, description = tTask.description))
            }
        }
        return projId
    }

    override suspend fun processRecurringProjects() {}

    // --- Time Logs ---
    override fun getTimeLogsForTask(taskId: Long): Flow<List<TimeLog>> = flowOf(timeLogs.filter { it.taskId == taskId })

    override suspend fun saveTimeLog(log: TimeLog): Long {
        val final = if (log.id == 0L) log.copy(id = (timeLogs.size + 1).toLong()) else log
        timeLogs.add(final)
        return final.id
    }

    override suspend fun deleteTimeLog(log: TimeLog) {
        timeLogs.removeIf { it.id == log.id }
    }

    override suspend fun startTaskTimer(taskId: Long) {
        val t = tasks.find { it.id == taskId } ?: return
        saveTask(t.copy(isTimerRunning = true, timerStartedAt = System.currentTimeMillis()))
        saveTimeLog(TimeLog(taskId = taskId, description = "Timer started", startedAt = System.currentTimeMillis(), stoppedAt = null))
    }

    override suspend fun stopTaskTimer(taskId: Long, logDescription: String?) {
        val t = tasks.find { it.id == taskId } ?: return
        val start = t.timerStartedAt ?: return
        val duration = System.currentTimeMillis() - start
        saveTask(t.copy(isTimerRunning = false, timerStartedAt = null, actualHours = t.actualHours + (duration.toDouble() / 3600000.0)))
        
        val activeLog = timeLogs.find { it.taskId == taskId && it.stoppedAt == null }
        if (activeLog != null) {
            timeLogs.remove(activeLog)
            timeLogs.add(activeLog.copy(stoppedAt = System.currentTimeMillis(), durationMs = duration, description = logDescription))
        }
    }

    // --- Files ---
    override fun getProjectFiles(projectId: Long): Flow<List<ProjectFile>> = flowOf(projectFiles.filter { it.projectId == projectId })
    override fun getProjectFilesByCategory(projectId: Long, category: FileCategory): Flow<List<ProjectFile>> = flowOf(projectFiles.filter { it.projectId == projectId && it.category == category })
    override suspend fun saveProjectFile(file: ProjectFile): Long {
        val final = if (file.id == 0L) file.copy(id = (projectFiles.size + 1).toLong()) else file
        projectFiles.add(final)
        return final.id
    }
    override suspend fun deleteProjectFile(file: ProjectFile) {
        projectFiles.removeIf { it.id == file.id }
    }

    // --- Predecessor ---
    override fun getPredecessorTasks(taskId: Long): Flow<List<Task>> {
        val predIds = dependencies.filter { it.second == taskId }.map { it.first }
        return flowOf(tasks.filter { it.id in predIds })
    }

    override suspend fun addTaskDependency(predecessorTaskId: Long, successorTaskId: Long) {
        dependencies.add(Pair(predecessorTaskId, successorTaskId))
    }

    override suspend fun removeTaskDependency(predecessorTaskId: Long, successorTaskId: Long) {
        dependencies.remove(Pair(predecessorTaskId, successorTaskId))
    }

    override fun getCredentialTypes(): Flow<List<CredentialType>> = flowOf(credentialTypes)
    override suspend fun saveCredentialType(type: CredentialType): Long {
        val final = if (type.id == 0L) type.copy(id = (credentialTypes.size + 1).toLong()) else type
        credentialTypes.add(final)
        return final.id
    }

    override fun searchTasks(projectId: Long, query: String): Flow<List<Task>> = flowOf(tasks.filter { it.projectId == projectId && it.title.contains(query, ignoreCase = true) })
    override fun searchFiles(projectId: Long, query: String): Flow<List<ProjectFile>> = flowOf(projectFiles.filter { it.projectId == projectId && it.name.contains(query, ignoreCase = true) })
    override fun searchCredentials(projectId: Long, query: String): Flow<List<Credential>> = flowOf(credentials.filter { it.projectId == projectId && it.label.contains(query, ignoreCase = true) })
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

    @Test
    fun testProjectTemplateInstantiation() = runTest {
        // Create blueprint template
        val templateId = projectRepository.saveProjectTemplate(ProjectTemplate(name = "Website Template", category = "WEBSITE_DEV"))
        val milestoneId = projectRepository.saveTemplateMilestone(ProjectTemplateMilestone(templateId = templateId, name = "UX Design Phase", description = "Mockups & Wireframes"))
        projectRepository.saveTemplateTask(ProjectTemplateTask(templateMilestoneId = milestoneId, title = "Create Figma Wireframes", description = "Draft core pages layouts"))

        // Create project from template
        val newProjId = projectRepository.createProjectFromTemplate(
            clientId = 1L,
            templateId = templateId,
            projectName = "Client Corporate Site Build",
            budget = 80000.0,
            estimatedCost = 30000.0,
            estimatedRevenue = 80000.0
        )

        // Verify project and milestones replicated
        val project = projectRepository.getProjectById(newProjId)
        assertEquals("Client Corporate Site Build", project?.name)
        assertEquals(80000.0, project?.budget)

        val milestones = mutableListOf<Milestone>()
        projectRepository.getMilestones(newProjId).collect { milestones.addAll(it) }
        assertEquals(1, milestones.size)
        assertEquals("UX Design Phase", milestones.first().name)

        val tasks = mutableListOf<Task>()
        projectRepository.getTasks(newProjId).collect { tasks.addAll(it) }
        assertEquals(1, tasks.size)
        assertEquals("Create Figma Wireframes", tasks.first().title)
    }

    @Test
    fun testTaskTimerTracking() = runTest {
        val taskId = projectRepository.saveTask(
            Task(projectId = 1L, title = "Develop REST API endpoints", status = TaskStatus.IN_PROGRESS)
        )
        
        projectRepository.startTaskTimer(taskId)
        var logs = mutableListOf<TimeLog>()
        projectRepository.getTimeLogsForTask(taskId).collect { logs.addAll(it) }
        assertEquals(1, logs.size)
        assertEquals("Timer started", logs.first().description)

        projectRepository.stopTaskTimer(taskId, "API endpoints written and tested")
        val finalLogs = mutableListOf<TimeLog>()
        projectRepository.getTimeLogsForTask(taskId).collect { finalLogs.addAll(it) }
        assertEquals(1, finalLogs.size)
        assertEquals("API endpoints written and tested", finalLogs.first().description)
    }
}
