package com.example.agencyos.features.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agencyos.core.common.model.UiState
import com.example.agencyos.core.common.result.Result
import com.example.agencyos.core.preferences.PreferenceRepository
import com.example.agencyos.features.auth.domain.model.Role
import com.example.agencyos.features.auth.domain.model.User
import com.example.agencyos.features.auth.domain.usecase.LoginUseCase
import com.example.agencyos.features.auth.domain.usecase.SaveUserUseCase
import com.example.agencyos.features.auth.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val saveUserUseCase: SaveUserUseCase,
    private val authRepository: AuthRepository,
    private val preferenceRepository: PreferenceRepository
) : ViewModel() {

    private val _loginState = MutableStateFlow<UiState<User>>(UiState.Idle)
    val loginState: StateFlow<UiState<User>> = _loginState.asStateFlow()

    private val _isFirstRun = MutableStateFlow<Boolean>(false)
    val isFirstRun: StateFlow<Boolean> = _isFirstRun.asStateFlow()

    init {
        checkFirstRun()
    }

    private fun checkFirstRun() {
        viewModelScope.launch {
            val count = authRepository.getUserCount()
            _isFirstRun.value = count == 0
        }
    }

    fun login(username: String, pin: String) {
        viewModelScope.launch {
            _loginState.value = UiState.Loading
            val result = loginUseCase(LoginUseCase.Params(username, pin))
            when (result) {
                is Result.Success -> _loginState.value = UiState.Success(result.data)
                is Result.Error -> _loginState.value = UiState.Error(
                    message = result.exception.message ?: "Authentication failed",
                    exception = result.exception
                )
                else -> {}
            }
        }
    }

    fun setupSuperAdmin(username: String, pin: String, displayName: String) {
        viewModelScope.launch {
            _loginState.value = UiState.Loading
            
            // Create default company ID since this is first run setup
            val companyId = 1L
            val superAdmin = User(
                companyId = companyId,
                username = username,
                displayName = displayName,
                passwordHash = "", // will be hashed in use case
                role = Role.SUPER_ADMIN,
                isActive = true
            )
            
            val result = saveUserUseCase(SaveUserUseCase.Params(superAdmin, pin))
            when (result) {
                is Result.Success -> {
                    // Log in immediately after creation
                    login(username, pin)
                }
                is Result.Error -> {
                    _loginState.value = UiState.Error(
                        message = result.exception.message ?: "First run setup failed",
                        exception = result.exception
                    )
                }
                else -> {}
            }
        }
    }
}
