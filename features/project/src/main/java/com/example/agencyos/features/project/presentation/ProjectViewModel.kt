package com.example.agencyos.features.project.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agencyos.core.common.model.UiState
import com.example.agencyos.features.project.domain.model.*
import com.example.agencyos.features.project.domain.usecase.*
import com.example.agencyos.features.project.domain.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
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

    private var currentProjectId: Long = 0L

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
    }

    fun addProject(clientId: Long, name: String, description: String?, budget: Double) {
        viewModelScope.launch {
            val project = Project(
                clientId = clientId,
                name = name,
                description = description,
                status = ProjectStatus.PLANNING,
                budget = budget
            )
            saveProjectUseCase(project)
        }
    }

    fun updateProjectStatus(status: ProjectStatus) {
        val currentProj = (activeProjectState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            saveProjectUseCase(currentProj.copy(status = status))
            loadProjectWorkspace(currentProjectId)
        }
    }

    fun addTask(title: String, description: String?, priority: TaskPriority) {
        viewModelScope.launch {
            val task = Task(
                projectId = currentProjectId,
                title = title,
                description = description,
                status = TaskStatus.TODO,
                priority = priority
            )
            saveTaskUseCase(task)
        }
    }

    fun updateTaskStatus(task: Task, status: TaskStatus) {
        viewModelScope.launch {
            saveTaskUseCase(task.copy(status = status))
        }
    }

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

    fun addCredential(label: String, user: String, pass: String, notes: String?, category: CredentialCategory) {
        viewModelScope.launch {
            val cred = Credential(
                projectId = currentProjectId,
                label = label,
                username = user,
                password = pass,
                notes = notes,
                category = category
            )
            projectRepository.saveCredential(cred)
        }
    }

    fun addDeliverable(title: String, url: String?, fileUri: String?, type: DeliverableType) {
        viewModelScope.launch {
            val deliv = Deliverable(
                projectId = currentProjectId,
                title = title,
                url = url,
                fileUri = fileUri,
                type = type,
                notes = null
            )
            projectRepository.saveDeliverable(deliv)
        }
    }
}
