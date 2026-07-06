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

enum class CredentialCategory {
    HOSTING, REGISTRAR, CMS, SOCIAL, CUSTOM;

    companion object {
        fun fromString(value: String): CredentialCategory {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: CUSTOM
        }
    }
}

enum class DeliverableType {
    SOURCE_CODE, DESIGN_FILE, DEPLOYED_SITE, DOCUMENT;

    companion object {
        fun fromString(value: String): DeliverableType {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: DOCUMENT
        }
    }
}

data class Project(
    val id: Long = 0,
    val clientId: Long,
    val name: String,
    val description: String?,
    val status: ProjectStatus = ProjectStatus.PLANNING,
    val budget: Double = 0.0,
    val startDate: Long? = null,
    val endDate: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class Milestone(
    val id: Long = 0,
    val projectId: Long,
    val name: String,
    val description: String?,
    val dueDate: Long?,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class Task(
    val id: Long = 0,
    val projectId: Long,
    val milestoneId: Long? = null,
    val title: String,
    val description: String?,
    val status: TaskStatus = TaskStatus.TODO,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val dueDate: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class Credential(
    val id: Long = 0,
    val projectId: Long,
    val label: String,
    val username: String, // Plaintext username on domain layer (encrypted in DB)
    val password: String, // Plaintext password on domain layer (encrypted in DB)
    val notes: String? = null,
    val category: CredentialCategory = CredentialCategory.CUSTOM,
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
    val type: DeliverableType = DeliverableType.DOCUMENT,
    val notes: String?
)
