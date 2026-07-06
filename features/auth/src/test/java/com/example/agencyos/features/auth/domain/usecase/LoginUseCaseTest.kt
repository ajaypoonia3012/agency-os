package com.example.agencyos.features.auth.domain.usecase

import com.example.agencyos.core.common.coroutines.DispatcherProvider
import com.example.agencyos.core.common.result.Result
import com.example.agencyos.core.preferences.PreferenceRepository
import com.example.agencyos.features.auth.domain.model.Role
import com.example.agencyos.features.auth.domain.model.User
import com.example.agencyos.features.auth.domain.repository.AuthRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FakeAuthRepository : AuthRepository {
    private val users = mutableListOf<User>()

    override fun getUsersFlow(companyId: Long): Flow<List<User>> = flowOf(users.filter { it.companyId == companyId })

    override suspend fun getUserById(id: Long): User? = users.find { it.id == id }

    override suspend fun getUserByUsername(username: String): User? = users.find { it.username == username }

    override suspend fun saveUser(user: User): Long {
        val finalUser = if (user.id == 0L) user.copy(id = (users.size + 1).toLong()) else user
        users.removeIf { it.id == finalUser.id }
        users.add(finalUser)
        return finalUser.id
    }

    override suspend fun deleteUser(user: User) {
        users.removeIf { it.id == user.id }
    }

    override suspend fun getUserCount(): Int = users.size
}

class FakePreferenceRepository : PreferenceRepository {
    val session = MutableStateFlow<Long?>(null)
    val company = MutableStateFlow<Long?>(null)

    override val sessionUserId: Flow<Long?> = session
    override suspend fun setSessionUserId(userId: Long?) { session.value = userId }

    override val activeCompanyId: Flow<Long?> = company
    override suspend fun setActiveCompanyId(companyId: Long?) { company.value = companyId }

    override val darkModeEnabled: Flow<Boolean> = flowOf(false)
    override suspend fun setDarkModeEnabled(enabled: Boolean) {}

    override val languageLocale: Flow<String> = flowOf("en")
    override suspend fun setLanguageLocale(locale: String) {}

    override val biometricsEnabled: Flow<Boolean> = flowOf(false)
    override suspend fun setBiometricsEnabled(enabled: Boolean) {}

    override val pinHash: Flow<String?> = flowOf(null)
    override suspend fun setPinHash(hash: String?) {}

    override val passcodeEnabled: Flow<Boolean> = flowOf(false)
    override suspend fun setPasscodeEnabled(enabled: Boolean) {}

    override suspend fun clearSession() { session.value = null }
}

class TestDispatcherProvider : DispatcherProvider {
    override val main: CoroutineDispatcher = Dispatchers.Unconfined
    override val io: CoroutineDispatcher = Dispatchers.Unconfined
    override val default: CoroutineDispatcher = Dispatchers.Unconfined
    override val unconfined: CoroutineDispatcher = Dispatchers.Unconfined
}

class LoginUseCaseTest {

    private lateinit var authRepository: AuthRepository
    private lateinit var preferenceRepository: FakePreferenceRepository
    private lateinit var saveUserUseCase: SaveUserUseCase
    private lateinit var loginUseCase: LoginUseCase

    @Before
    fun setUp() {
        authRepository = FakeAuthRepository()
        preferenceRepository = FakePreferenceRepository()
        val dispatchers = TestDispatcherProvider()
        saveUserUseCase = SaveUserUseCase(authRepository, dispatchers)
        loginUseCase = LoginUseCase(authRepository, preferenceRepository, dispatchers)
    }

    @Test
    fun testSuccessfulLogin() = runTest {
        // 1. Create a user
        val user = User(
            companyId = 1L,
            username = "jaipur_admin",
            displayName = "Jaipur Admin",
            passwordHash = "",
            role = Role.ADMIN
        )
        val resultSave = saveUserUseCase(SaveUserUseCase.Params(user, "123456"))
        assertTrue(resultSave is Result.Success)

        // 2. Perform login
        val loginResult = loginUseCase(LoginUseCase.Params("jaipur_admin", "123456"))
        assertTrue(loginResult is Result.Success)

        val loggedInUser = (loginResult as Result.Success).data
        assertEquals("jaipur_admin", loggedInUser.username)
        assertEquals(1L, preferenceRepository.session.value)
    }
}
