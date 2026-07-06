package com.example.agencyos.features.project.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agencyos.core.common.model.UiState
import com.example.agencyos.features.project.domain.model.*
import com.example.agencyos.features.project.domain.usecase.*
import com.example.agencyos.features.project.domain.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProjectViewModel @Inject constructor(
    private val getProjectsUseCase: GetProjectsUseCase,
    private val getTasksUseCase: GetTasksUseCase,
    private val saveProjectUseCase: SaveProjectUseCase,
    private val saveTaskUseCase: SaveTaskUseCase,
    private val projectRepository: ProjectRepository
) : ViewModel() {

    private val _projectsState = MutableStateFlow<List<Project>>(emptyList())
    val projectsState: StateFlow<List<Project>> = _projectsState.asStateFlow()

    private val _activeProjectState = MutableStateFlow<UiState<Project>>(UiState.Loading)
    val activeProjectState: StateFlow<UiState<Project>> = _activeProjectState.asStateFlow()

    private val _tasksState = MutableStateFlow<List<Task>>(emptyList())
    val tasksState: StateFlow<List<Task>> = _tasksState.asStateFlow()

    private val _milestonesState = MutableStateFlow<List<Milestone>>(emptyList())
    val milestonesState: StateFlow<List<Milestone>> = _milestonesState.asStateFlow()

    private val _vaultState = MutableStateFlow<List<Credential>>(emptyList())
    val vaultState: StateFlow<List<Credential>> = _vaultState.asStateFlow()

    private val _hostingState = MutableStateFlow<HostingConfig?>(null)
    val hostingState: StateFlow<HostingConfig?> = _hostingState.asStateFlow()

    private val _deliverablesState = MutableStateFlow<List<Deliverable>>(emptyList())
    val deliverablesState: StateFlow<List<Deliverable>> = _deliverablesState.asStateFlow()

    // Upgraded Workspace States
    private val _templatesState = MutableStateFlow<List<ProjectTemplate>>(emptyList())
    val templatesState: StateFlow<List<ProjectTemplate>> = _templatesState.asStateFlow()

    private val _filesState = MutableStateFlow<List<ProjectFile>>(emptyList())
    val filesState: StateFlow<List<ProjectFile>> = _filesState.asStateFlow()

    private val _credentialTypesState = MutableStateFlow<List<CredentialType>>(emptyList())
    val credentialTypesState: StateFlow<List<CredentialType>> = _credentialTypesState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Global Search results
    val searchResults = combine(
        _searchQuery,
        _tasksState,
        _filesState,
        _vaultState
    ) { query, tasks, files, credentials ->
        if (query.isBlank()) {
            emptyList<Any>()
        } else {
            val matchingTasks = tasks.filter { it.title.contains(query, ignoreCase = true) || it.description?.contains(query, ignoreCase = true) == true }
            val matchingFiles = files.filter { it.name.contains(query, ignoreCase = true) }
            val matchingCreds = credentials.filter { it.label.contains(query, ignoreCase = true) }
            matchingTasks + matchingFiles + matchingCreds
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var currentProjectId: Long = 0L

    init {
        loadTemplates()
        loadCredentialTypes()
    }

    private fun loadTemplates() {
        projectRepository.getProjectTemplates().onEach {
            _templatesState.value = it
        }.launchIn(viewModelScope)
    }

    private fun loadCredentialTypes() {
        projectRepository.getCredentialTypes().onEach {
            _credentialTypesState.value = it
        }.launchIn(viewModelScope)
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun loadProjectsForClient(clientId: Long) {
        projectRepository.getProjectsForClient(clientId).onEach { list ->
            _projectsState.value = list
        }.launchIn(viewModelScope)
    }

    fun loadProjectWorkspace(projectId: Long) {
        currentProjectId = projectId
        viewModelScope.launch {
            _activeProjectState.value = UiState.Loading
            val proj = projectRepository.getProjectById(projectId)
            if (proj == null) {
                _activeProjectState.value = UiState.Error("Project not found")
            } else {
                _activeProjectState.value = UiState.Success(proj)
                loadWorkspaceDetails(projectId)
            }
        }
    }

    private fun loadWorkspaceDetails(projectId: Long) {
        projectRepository.getTasks(projectId).onEach {
            _tasksState.value = it
        }.launchIn(viewModelScope)

        projectRepository.getMilestones(projectId).onEach {
            _milestonesState.value = it
        }.launchIn(viewModelScope)

        projectRepository.getCredentials(projectId).onEach {
            _vaultState.value = it
        }.launchIn(viewModelScope)

        projectRepository.getHostingConfig(projectId).onEach {
            _hostingState.value = it
        }.launchIn(viewModelScope)

        projectRepository.getDeliverables(projectId).onEach {
            _deliverablesState.value = it
        }.launchIn(viewModelScope)

        projectRepository.getProjectFiles(projectId).onEach {
            _filesState.value = it
        }.launchIn(viewModelScope)
    }

    fun addProject(clientId: Long, name: String, description: String?, budget: Double) {
        viewModelScope.launch {
            val project = Project(
                clientId = clientId,
                name = name,
                description = description,
                status = ProjectStatus.PLANNING,
                budget = budget,
                budgetRemaining = budget
            )
            saveProjectUseCase(project)
        }
    }

    fun createProjectFromTemplate(
        clientId: Long,
        templateId: Long,
        name: String,
        budget: Double,
        estimatedCost: Double,
        estimatedRevenue: Double
    ) {
        viewModelScope.launch {
            projectRepository.createProjectFromTemplate(
                clientId = clientId,
                templateId = templateId,
                projectName = name,
                budget = budget,
                estimatedCost = estimatedCost,
                estimatedRevenue = estimatedRevenue
            )
        }
    }

    fun updateProjectStatus(status: ProjectStatus) {
        val currentProj = (activeProjectState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            saveProjectUseCase(currentProj.copy(status = status))
            loadProjectWorkspace(currentProjectId)
        }
    }

    // Task Operations
    fun addTask(title: String, description: String?, priority: TaskPriority, estimatedHours: Double = 0.0) {
        viewModelScope.launch {
            val task = Task(
                projectId = currentProjectId,
                title = title,
                description = description,
                status = TaskStatus.TODO,
                priority = priority,
                estimatedHours = estimatedHours
            )
            saveTaskUseCase(task)
        }
    }

    fun updateTaskStatus(task: Task, status: TaskStatus) {
        viewModelScope.launch {
            saveTaskUseCase(task.copy(status = status))
        }
    }

    // Time Tracking
    fun startTimer(taskId: Long) {
        viewModelScope.launch {
            projectRepository.startTaskTimer(taskId)
        }
    }

    fun stopTimer(taskId: Long, description: String?) {
        viewModelScope.launch {
            projectRepository.stopTaskTimer(taskId, description)
        }
    }

    // Milestones
    fun addMilestone(name: String, description: String?, dueDate: Long?) {
        viewModelScope.launch {
            val milestone = Milestone(
                projectId = currentProjectId,
                name = name,
                description = description,
                dueDate = dueDate
            )
            projectRepository.saveMilestone(milestone)
        }
    }

    fun toggleMilestone(milestone: Milestone) {
        viewModelScope.launch {
            projectRepository.saveMilestone(milestone.copy(isCompleted = !milestone.isCompleted))
        }
    }

    // Files
    fun addProjectFile(name: String, uri: String, category: FileCategory, size: Long, isClientVisible: Boolean) {
        viewModelScope.launch {
            val file = ProjectFile(
                projectId = currentProjectId,
                taskId = null,
                name = name,
                fileUri = uri,
                category = category,
                fileSize = size,
                isClientVisible = isClientVisible
            )
            projectRepository.saveProjectFile(file)
        }
    }

    fun deleteProjectFile(file: ProjectFile) {
        viewModelScope.launch {
            projectRepository.deleteProjectFile(file)
        }
    }

    // Credentials
    fun addCredential(label: String, user: String, pass: String, notes: String?, credentialTypeId: Long) {
        viewModelScope.launch {
            val cred = Credential(
                projectId = currentProjectId,
                credentialTypeId = credentialTypeId,
                label = label,
                username = user,
                password = pass,
                notes = notes
            )
            projectRepository.saveCredential(cred)
        }
    }

    fun addCustomCredentialType(name: String) {
        viewModelScope.launch {
            projectRepository.saveCredentialType(CredentialType(name = name, isCustom = true))
        }
    }

    // Environments & Hosting
    fun saveHostingConfig(provider: String, ip: String?, renewal: Long?, cost: Double) {
        viewModelScope.launch {
            val config = HostingConfig(
                projectId = currentProjectId,
                providerName = provider,
                ipAddress = ip,
                controlPanelUrl = null,
                renewalDate = renewal,
                monthlyCost = cost
            )
            projectRepository.saveHostingConfig(config)
        }
    }
}
