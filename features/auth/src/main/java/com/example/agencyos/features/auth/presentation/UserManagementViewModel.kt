package com.example.agencyos.features.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agencyos.core.common.model.UiState
import com.example.agencyos.core.common.result.Result
import com.example.agencyos.core.preferences.PreferenceRepository
import com.example.agencyos.features.auth.domain.model.Role
import com.example.agencyos.features.auth.domain.model.User
import com.example.agencyos.features.auth.domain.usecase.DeleteUserUseCase
import com.example.agencyos.features.auth.domain.usecase.GetUsersUseCase
import com.example.agencyos.features.auth.domain.usecase.SaveUserUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserManagementViewModel @Inject constructor(
    private val getUsersUseCase: GetUsersUseCase,
    private val saveUserUseCase: SaveUserUseCase,
    private val deleteUserUseCase: DeleteUserUseCase,
    private val preferenceRepository: PreferenceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<User>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<User>>> = _uiState.asStateFlow()

    private val _operationState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val operationState: StateFlow<UiState<Unit>> = _operationState.asStateFlow()

    init {
        loadUsers()
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    fun loadUsers() {
        preferenceRepository.activeCompanyId.flatMapLatest { companyId ->
            if (companyId == null) {
                flowOf(Result.Success(emptyList()))
            } else {
                getUsersUseCase(companyId)
            }
        }.onEach { result ->
            when (result) {
                is Result.Loading -> _uiState.value = UiState.Loading
                is Result.Success -> _uiState.value = UiState.Success(result.data)
                is Result.Error -> _uiState.value = UiState.Error(
                    message = result.exception.message ?: "Failed to load users",
                    exception = result.exception
                )
            }
        }.launchIn(viewModelScope)
    }

    fun createUser(username: String, pin: String, displayName: String, role: Role, companyId: Long) {
        viewModelScope.launch {
            _operationState.value = UiState.Loading
            val newUser = User(
                companyId = companyId,
                username = username,
                displayName = displayName,
                passwordHash = "", // hashed inside usecase
                role = role,
                isActive = true
            )
            val result = saveUserUseCase(SaveUserUseCase.Params(newUser, pin))
            when (result) {
                is Result.Success -> _operationState.value = UiState.Success(Unit)
                is Result.Error -> _operationState.value = UiState.Error(
                    message = result.exception.message ?: "Failed to create user",
                    exception = result.exception
                )
                else -> {}
            }
        }
    }

    fun toggleUserActive(user: User) {
        viewModelScope.launch {
            val updated = user.copy(isActive = !user.isActive)
            saveUserUseCase(SaveUserUseCase.Params(updated))
        }
    }

    fun deleteUser(user: User) {
        viewModelScope.launch {
            _operationState.value = UiState.Loading
            val result = deleteUserUseCase(user)
            when (result) {
                is Result.Success -> _operationState.value = UiState.Success(Unit)
                is Result.Error -> _operationState.value = UiState.Error(
                    message = result.exception.message ?: "Failed to delete user",
                    exception = result.exception
                )
                else -> {}
            }
        }
    }
}
