package com.example.agencyos.features.project.data.mapper

import com.example.agencyos.core.database.entity.ProjectEntity
import com.example.agencyos.core.database.entity.MilestoneEntity
import com.example.agencyos.core.database.entity.TaskEntity
import com.example.agencyos.core.database.entity.HostingConfigEntity
import com.example.agencyos.core.database.entity.DomainEntity
import com.example.agencyos.core.database.entity.DeliverableEntity
import com.example.agencyos.features.project.domain.model.*

fun ProjectEntity.toDomain(): Project {
    return Project(
        id = id,
        clientId = clientId,
        name = name,
        description = description,
        status = ProjectStatus.fromString(status),
        budget = budget,
        startDate = startDate,
        endDate = endDate,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun Project.toEntity(): ProjectEntity {
    return ProjectEntity(
        id = id,
        clientId = clientId,
        name = name,
        description = description,
        status = status.name,
        budget = budget,
        startDate = startDate,
        endDate = endDate,
        createdAt = createdAt,
        updatedAt = System.currentTimeMillis()
    )
}

fun MilestoneEntity.toDomain(): Milestone {
    return Milestone(
        id = id,
        projectId = projectId,
        name = name,
        description = description,
        dueDate = dueDate,
        isCompleted = isCompleted,
        createdAt = createdAt
    )
}

fun Milestone.toEntity(): MilestoneEntity {
    return MilestoneEntity(
        id = id,
        projectId = projectId,
        name = name,
        description = description,
        dueDate = dueDate,
        isCompleted = isCompleted,
        createdAt = createdAt
    )
}

fun TaskEntity.toDomain(): Task {
    return Task(
        id = id,
        projectId = projectId,
        milestoneId = milestoneId,
        title = title,
        description = description,
        status = TaskStatus.fromString(status),
        priority = TaskPriority.fromString(priority),
        dueDate = dueDate,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun Task.toEntity(): TaskEntity {
    return TaskEntity(
        id = id,
        projectId = projectId,
        milestoneId = milestoneId,
        title = title,
        description = description,
        status = status.name,
        priority = priority.name,
        dueDate = dueDate,
        createdAt = createdAt,
        updatedAt = System.currentTimeMillis()
    )
}

fun HostingConfigEntity.toDomain(): HostingConfig {
    return HostingConfig(
        id = id,
        projectId = projectId,
        providerName = providerName,
        ipAddress = ipAddress,
        controlPanelUrl = controlPanelUrl,
        renewalDate = renewalDate,
        monthlyCost = monthlyCost
    )
}

fun HostingConfig.toEntity(): HostingConfigEntity {
    return HostingConfigEntity(
        id = id,
        projectId = projectId,
        providerName = providerName,
        ipAddress = ipAddress,
        controlPanelUrl = controlPanelUrl,
        renewalDate = renewalDate,
        monthlyCost = monthlyCost
    )
}

fun DomainEntity.toDomain(): Domain {
    return Domain(
        id = id,
        clientId = clientId,
        domainName = domainName,
        registrarName = registrarName,
        expiryDate = expiryDate,
        autoRenewEnabled = autoRenewEnabled,
        sslStatus = sslStatus
    )
}

fun Domain.toEntity(): DomainEntity {
    return DomainEntity(
        id = id,
        clientId = clientId,
        domainName = domainName,
        registrarName = registrarName,
        expiryDate = expiryDate,
        autoRenewEnabled = autoRenewEnabled,
        sslStatus = sslStatus
    )
}

fun DeliverableEntity.toDomain(): Deliverable {
    return Deliverable(
        id = id,
        projectId = projectId,
        title = title,
        url = url,
        fileUri = fileUri,
        type = DeliverableType.fromString(type),
        notes = notes
    )
}

fun Deliverable.toEntity(): DeliverableEntity {
    return DeliverableEntity(
        id = id,
        projectId = projectId,
        title = title,
        url = url,
        fileUri = fileUri,
        type = type.name,
        notes = notes
    )
}
