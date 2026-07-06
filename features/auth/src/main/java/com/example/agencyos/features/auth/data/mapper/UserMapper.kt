package com.example.agencyos.features.auth.data.mapper

import com.example.agencyos.core.database.entity.UserEntity
import com.example.agencyos.features.auth.domain.model.Role
import com.example.agencyos.features.auth.domain.model.User

fun UserEntity.toDomain(): User {
    return User(
        id = id,
        companyId = companyId,
        username = username,
        displayName = displayName,
        passwordHash = passwordHash,
        role = Role.fromString(role),
        isActive = isActive
    )
}

fun User.toEntity(): UserEntity {
    return UserEntity(
        id = id,
        companyId = companyId,
        username = username,
        passwordHash = passwordHash,
        role = role.name,
        displayName = displayName,
        isActive = isActive
    )
}
