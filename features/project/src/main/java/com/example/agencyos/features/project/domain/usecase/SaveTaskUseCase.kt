package com.example.agencyos.features.project.domain.usecase

import com.example.agencyos.core.common.coroutines.DispatcherProvider
import com.example.agencyos.core.common.usecase.SuspendUseCase
import com.example.agencyos.features.project.domain.model.Task
import com.example.agencyos.features.project.domain.repository.ProjectRepository
import javax.inject.Inject

class SaveTaskUseCase @Inject constructor(
    private val projectRepository: ProjectRepository,
    dispatchers: DispatcherProvider
) : SuspendUseCase<Task, Long>(dispatchers.io) {

    override suspend fun execute(parameters: Task): Long {
        return projectRepository.saveTask(parameters)
    }
}
