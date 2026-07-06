package com.example.agencyos.features.project.domain.model

enum class ProjectStatus {
    PLANNING, ACTIVE, COMPLETED, ON_HOLD, CANCELLED;

    companion object {
        fun fromString(value: String): ProjectStatus {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: PLANNING
        }
    }
}

enum class TaskStatus {
    TODO, IN_PROGRESS, REVIEW, DONE;

    companion object {
        fun fromString(value: String): TaskStatus {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: TODO
        }
    }
}

enum class TaskPriority {
    LOW, MEDIUM, HIGH;

    companion object {
        fun fromString(value: String): TaskPriority {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: MEDIUM
        }
    }
}

enum class ProjectRecurrence {
    NONE, MONTHLY, QUARTERLY, HALF_YEARLY, YEARLY, CUSTOM;

    companion object {
        fun fromString(value: String?): ProjectRecurrence {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: NONE
        }
    }
}

enum class FileCategory {
    LOGO, DESIGN, SOURCE_CODE, APK, AAB, INVOICE, QUOTATION, RECEIPT, AGREEMENT, CONTRACT, VIDEO, IMAGE, PDF, ZIP, SPREADSHEET, PRESENTATION, OTHER;

    companion object {
        fun fromString(value: String): FileCategory {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: OTHER
        }
    }
}

data class Project(
    val id: Long = 0,
    val clientId: Long,
    val name: String,
    val description: String? = null,
    val status: ProjectStatus = ProjectStatus.PLANNING,
    val budget: Double = 0.0,
    
    // Financial Metrics
    val estimatedCost: Double = 0.0,
    val actualCost: Double = 0.0,
    val estimatedRevenue: Double = 0.0,
    val actualRevenue: Double = 0.0,
    val profit: Double = 0.0,
    val margin: Double = 0.0,
    val currency: String = "INR",
    val taxRate: Double = 0.0,
    val discount: Double = 0.0,
    val budgetRemaining: Double = 0.0,

    // Recurrence
    val isRecurring: Boolean = false,
    val recurrenceInterval: ProjectRecurrence = ProjectRecurrence.NONE,
    val recurrenceEndDate: Long? = null,
    val lastRecurredAt: Long? = null,

    val startDate: Long? = null,
    val endDate: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class Milestone(
    val id: Long = 0,
    val projectId: Long,
    val name: String,
    val description: String? = null,
    val dueDate: Long?,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class Task(
    val id: Long = 0,
    val projectId: Long,
    val milestoneId: Long? = null,
    val title: String,
    val description: String? = null,
    val status: TaskStatus = TaskStatus.TODO,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val dueDate: Long? = null,
    
    // Time Tracking
    val estimatedHours: Double = 0.0,
    val actualHours: Double = 0.0,
    val isTimerRunning: Boolean = false,
    val timerStartedAt: Long? = null,
    val billableHours: Double = 0.0,
    val nonBillableHours: Double = 0.0,
    val startedAt: Long? = null,
    val stoppedAt: Long? = null,
    val completedAt: Long? = null,

    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class CredentialType(
    val id: Long = 0,
    val name: String,
    val isCustom: Boolean = false,
    val iconName: String? = null
)

data class Credential(
    val id: Long = 0,
    val projectId: Long,
    val credentialTypeId: Long,
    val label: String,
    val username: String, 
    val password: String, 
    val notes: String? = null,
    val updatedAt: Long = System.currentTimeMillis()
)

data class HostingConfig(
    val id: Long = 0,
    val projectId: Long,
    val providerName: String,
    val ipAddress: String?,
    val controlPanelUrl: String?,
    val renewalDate: Long?,
    val monthlyCost: Double = 0.0
)

data class Domain(
    val id: Long = 0,
    val clientId: Long,
    val domainName: String,
    val registrarName: String?,
    val expiryDate: Long?,
    val autoRenewEnabled: Boolean = false,
    val sslStatus: String? = null
)

data class Deliverable(
    val id: Long = 0,
    val projectId: Long,
    val title: String,
    val url: String?,
    val fileUri: String?,
    val type: String = "DOCUMENT",
    val notes: String?
)

// --- Upgrade Blueprints ---

data class ProjectTemplate(
    val id: Long = 0,
    val name: String,
    val category: String
)

data class ProjectTemplateMilestone(
    val id: Long = 0,
    val templateId: Long,
    val name: String,
    val description: String?
)

data class ProjectTemplateTask(
    val id: Long = 0,
    val templateMilestoneId: Long,
    val title: String,
    val description: String?,
    val priority: TaskPriority = TaskPriority.MEDIUM
)

data class ProjectTemplateChecklist(
    val id: Long = 0,
    val templateTaskId: Long,
    val itemText: String
)

data class TimeLog(
    val id: Long = 0,
    val taskId: Long,
    val description: String?,
    val startedAt: Long,
    val stoppedAt: Long?,
    val durationMs: Long = 0,
    val isBillable: Boolean = true
)

data class ProjectFile(
    val id: Long = 0,
    val projectId: Long,
    val taskId: Long?,
    val name: String,
    val fileUri: String,
    val category: FileCategory = FileCategory.OTHER,
    val fileSize: Long,
    val uploadedAt: Long = System.currentTimeMillis(),
    val isClientVisible: Boolean = false
)

data class WorkflowRule(
    val id: Long = 0,
    val name: String,
    val triggerType: String,
    val conditionExpression: String?,
    val actionType: String,
    val actionPayload: String?,
    val isActive: Boolean = true
)
