package com.example.agencyos.features.project.data.mapper

import com.example.agencyos.core.database.entity.*
import com.example.agencyos.features.project.domain.model.*

fun ProjectEntity.toDomain(): Project {
    return Project(
        id = id,
        clientId = clientId,
        name = name,
        description = description,
        status = ProjectStatus.fromString(status),
        budget = budget,
        estimatedCost = estimatedCost,
        actualCost = actualCost,
        estimatedRevenue = estimatedRevenue,
        actualRevenue = actualRevenue,
        profit = profit,
        margin = margin,
        currency = currency,
        taxRate = taxRate,
        discount = discount,
        budgetRemaining = budgetRemaining,
        isRecurring = isRecurring,
        recurrenceInterval = ProjectRecurrence.fromString(recurrenceInterval),
        recurrenceEndDate = recurrenceEndDate,
        lastRecurredAt = lastRecurredAt,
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
        estimatedCost = estimatedCost,
        actualCost = actualCost,
        estimatedRevenue = estimatedRevenue,
        actualRevenue = actualRevenue,
        profit = profit,
        margin = margin,
        currency = currency,
        taxRate = taxRate,
        discount = discount,
        budgetRemaining = budgetRemaining,
        isRecurring = isRecurring,
        recurrenceInterval = recurrenceInterval.name,
        recurrenceEndDate = recurrenceEndDate,
        lastRecurredAt = lastRecurredAt,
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
        estimatedHours = estimatedHours,
        actualHours = actualHours,
        isTimerRunning = isTimerRunning,
        timerStartedAt = timerStartedAt,
        billableHours = billableHours,
        nonBillableHours = nonBillableHours,
        startedAt = startedAt,
        stoppedAt = stoppedAt,
        completedAt = completedAt,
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
        estimatedHours = estimatedHours,
        actualHours = actualHours,
        isTimerRunning = isTimerRunning,
        timerStartedAt = timerStartedAt,
        billableHours = billableHours,
        nonBillableHours = nonBillableHours,
        startedAt = startedAt,
        stoppedAt = stoppedAt,
        completedAt = completedAt,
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
        type = type,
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
        type = type,
        notes = notes
    )
}

// --- Blueprint Mappers ---

fun ProjectTemplateEntity.toDomain() = ProjectTemplate(id = id, name = name, category = category)
fun ProjectTemplate.toEntity() = ProjectTemplateEntity(id = id, name = name, category = category)

fun ProjectTemplateMilestoneEntity.toDomain() = ProjectTemplateMilestone(id = id, templateId = templateId, name = name, description = description)
fun ProjectTemplateMilestone.toEntity() = ProjectTemplateMilestoneEntity(id = id, templateId = templateId, name = name, description = description)

fun ProjectTemplateTaskEntity.toDomain() = ProjectTemplateTask(id = id, templateMilestoneId = templateMilestoneId, title = title, description = description, priority = TaskPriority.fromString(priority))
fun ProjectTemplateTask.toEntity() = ProjectTemplateTaskEntity(id = id, templateMilestoneId = templateMilestoneId, title = title, description = description, priority = priority.name)

fun ProjectTemplateChecklistEntity.toDomain() = ProjectTemplateChecklist(id = id, templateTaskId = templateTaskId, itemText = itemText)
fun ProjectTemplateChecklist.toEntity() = ProjectTemplateChecklistEntity(id = id, templateTaskId = templateTaskId, itemText = itemText)

fun TimeLogEntity.toDomain() = TimeLog(id = id, taskId = taskId, description = description, startedAt = startedAt, stoppedAt = stoppedAt, durationMs = durationMs, isBillable = isBillable)
fun TimeLog.toEntity() = TimeLogEntity(id = id, taskId = taskId, description = description, startedAt = startedAt, stoppedAt = stoppedAt, durationMs = durationMs, isBillable = isBillable)

fun ProjectFileEntity.toDomain() = ProjectFile(id = id, projectId = projectId, taskId = taskId, name = name, fileUri = fileUri, category = FileCategory.fromString(category), fileSize = fileSize, uploadedAt = uploadedAt, isClientVisible = isClientVisible)
fun ProjectFile.toEntity() = ProjectFileEntity(id = id, projectId = projectId, taskId = taskId, name = name, fileUri = fileUri, category = category.name, fileSize = fileSize, uploadedAt = uploadedAt, isClientVisible = isClientVisible)

fun CredentialTypeEntity.toDomain() = CredentialType(id = id, name = name, isCustom = isCustom, iconName = iconName)
fun CredentialType.toEntity() = CredentialTypeEntity(id = id, name = name, isCustom = isCustom, iconName = iconName)
