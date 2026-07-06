package com.example.agencyos.features.auth.domain.repository

import com.example.agencyos.features.auth.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun getUsersFlow(companyId: Long): Flow<List<User>>
    suspend fun getUserById(id: Long): User?
    suspend fun getUserByUsername(username: String): User?
    suspend fun saveUser(user: User): Long
    suspend fun deleteUser(user: User)
    suspend fun getUserCount(): Int
}
