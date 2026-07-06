package com.example.agencyos.features.auth.data.repository

import com.example.agencyos.core.database.dao.UserDao
import com.example.agencyos.features.auth.data.mapper.toDomain
import com.example.agencyos.features.auth.data.mapper.toEntity
import com.example.agencyos.features.auth.domain.model.User
import com.example.agencyos.features.auth.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val userDao: UserDao
) : AuthRepository {

    override fun getUsersFlow(companyId: Long): Flow<List<User>> {
        return userDao.getUsersForCompanyFlow(companyId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun getUserById(id: Long): User? {
        return userDao.getUserById(id)?.toDomain()
    }

    override suspend fun getUserByUsername(username: String): User? {
        return userDao.getUserByUsername(username)?.toDomain()
    }

    override suspend fun saveUser(user: User): Long {
        // Since Room insert can abort on username conflict, let's insert or update
        val existing = userDao.getUserByUsername(user.username)
        return if (existing != null && existing.id != user.id) {
            throw IllegalArgumentException("Username already exists")
        } else if (user.id != 0L) {
            userDao.updateUser(user.toEntity())
            user.id
        } else {
            userDao.insertUser(user.toEntity())
        }
    }

    override suspend fun deleteUser(user: User) {
        userDao.deleteUser(user.toEntity())
    }

    override suspend fun getUserCount(): Int {
        return userDao.getUserCount()
    }
}
