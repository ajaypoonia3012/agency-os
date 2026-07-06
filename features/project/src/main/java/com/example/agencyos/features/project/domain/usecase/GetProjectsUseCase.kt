package com.example.agencyos.features.project.domain.usecase

import com.example.agencyos.core.common.coroutines.DispatcherProvider
import com.example.agencyos.core.common.result.Result
import com.example.agencyos.core.common.usecase.FlowUseCase
import com.example.agencyos.features.project.domain.model.Project
import com.example.agencyos.features.project.domain.repository.ProjectRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetProjectsUseCase @Inject constructor(
    private val projectRepository: ProjectRepository,
    dispatchers: DispatcherProvider
) : FlowUseCase<Long, List<Project>>(dispatchers.io) {

    override fun execute(parameters: Long): Flow<Result<List<Project>>> {
        return projectRepository.getProjectsForClient(parameters).map { list ->
            Result.Success(list)
        }
    }
}
