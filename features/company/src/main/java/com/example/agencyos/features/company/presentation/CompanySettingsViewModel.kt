package com.example.agencyos.features.company.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agencyos.core.common.model.UiState
import com.example.agencyos.core.common.result.Result
import com.example.agencyos.features.company.domain.model.Company
import com.example.agencyos.features.company.domain.usecase.GetCompanySettingsUseCase
import com.example.agencyos.features.company.domain.usecase.UpdateCompanySettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CompanySettingsViewModel @Inject constructor(
    private val getCompanySettingsUseCase: GetCompanySettingsUseCase,
    private val updateCompanySettingsUseCase: UpdateCompanySettingsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<Company?>>(UiState.Loading)
    val uiState: StateFlow<UiState<Company?>> = _uiState.asStateFlow()

    private val _saveState = MutableStateFlow<UiState<Long>>(UiState.Idle)
    val saveState: StateFlow<UiState<Long>> = _saveState.asStateFlow()

    init {
        loadSettings()
    }

    fun loadSettings() {
        getCompanySettingsUseCase(Unit).onEach { result ->
            when (result) {
                is Result.Loading -> _uiState.value = UiState.Loading
                is Result.Success -> _uiState.value = UiState.Success(result.data)
                is Result.Error -> _uiState.value = UiState.Error(
                    message = result.exception.message ?: "Failed to load settings",
                    exception = result.exception
                )
            }
        }.launchIn(viewModelScope)
    }

    fun saveSettings(company: Company) {
        viewModelScope.launch {
            _saveState.value = UiState.Loading
            val result = updateCompanySettingsUseCase(company)
            when (result) {
                is Result.Success -> {
                    _saveState.value = UiState.Success(result.data)
                    loadSettings() // reload settings
                }
                is Result.Error -> {
                    _saveState.value = UiState.Error(
                        message = result.exception.message ?: "Failed to save settings",
                        exception = result.exception
                    )
                }
                else -> {}
            }
        }
    }
}
