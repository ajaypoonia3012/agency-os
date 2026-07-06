package com.example.agencyos.features.project.domain.usecase

import com.example.agencyos.core.common.coroutines.DispatcherProvider
import com.example.agencyos.core.common.usecase.SuspendUseCase
import com.example.agencyos.features.project.domain.model.Project
import com.example.agencyos.features.project.domain.repository.ProjectRepository
import javax.inject.Inject

class SaveProjectUseCase @Inject constructor(
    private val projectRepository: ProjectRepository,
    dispatchers: DispatcherProvider
) : SuspendUseCase<Project, Long>(dispatchers.io) {

    override suspend fun execute(parameters: Project): Long {
        return projectRepository.saveProject(parameters)
    }
}
