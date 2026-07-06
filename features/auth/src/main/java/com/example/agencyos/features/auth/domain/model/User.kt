package com.example.agencyos.features.auth.domain.model

enum class Role(val displayName: String) {
    SUPER_ADMIN("Super Admin"),
    ADMIN("Admin"),
    PROJECT_MANAGER("Project Manager"),
    ACCOUNTS("Accounts"),
    SALES("Sales");

    companion object {
        fun fromString(role: String): Role {
            return entries.find { it.name.equals(role, ignoreCase = true) } ?: SALES
        }
    }
}

data class User(
    val id: Long = 0,
    val companyId: Long,
    val username: String,
    val displayName: String,
    val passwordHash: String,
    val role: Role,
    val isActive: Boolean = true,
    val signaturePath: String? = null
)
