package com.example.agencyos.features.crm.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agencyos.core.common.model.UiState
import com.example.agencyos.core.common.result.Result
import com.example.agencyos.core.preferences.PreferenceRepository
import com.example.agencyos.features.crm.domain.model.Client
import com.example.agencyos.features.crm.domain.model.LeadStage
import com.example.agencyos.features.crm.domain.usecase.GetClientsListUseCase
import com.example.agencyos.features.crm.domain.usecase.SaveClientLeadUseCase
import com.example.agencyos.features.crm.domain.repository.CrmRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class CrmDashboardViewModel @Inject constructor(
    private val getClientsListUseCase: GetClientsListUseCase,
    private val saveClientLeadUseCase: SaveClientLeadUseCase,
    private val crmRepository: CrmRepository,
    private val preferenceRepository: PreferenceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<Client>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<Client>>> = _uiState.asStateFlow()

    private val _searchResult = MutableStateFlow<List<Client>>(emptyList())
    val searchResult: StateFlow<List<Client>> = _searchResult.asStateFlow()

    private val _activeCompanyId = MutableStateFlow<Long?>(null)
    val activeCompanyId: StateFlow<Long?> = _activeCompanyId.asStateFlow()

    init {
        loadActiveCompanyAndClients()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun loadActiveCompanyAndClients() {
        preferenceRepository.activeCompanyId.onEach { id ->
            _activeCompanyId.value = id
        }.flatMapLatest { companyId ->
            if (companyId == null) {
                flowOf(Result.Success(emptyList()))
            } else {
                getClientsListUseCase(companyId)
            }
        }.onEach { result ->
            when (result) {
                is Result.Loading -> _uiState.value = UiState.Loading
                is Result.Success -> _uiState.value = UiState.Success(result.data)
                is Result.Error -> _uiState.value = UiState.Error(
                    message = result.exception.message ?: "Failed to load clients",
                    exception = result.exception
                )
            }
        }.launchIn(viewModelScope)
    }

    fun searchClients(query: String) {
        viewModelScope.launch {
            val companyId = _activeCompanyId.value ?: return@launch
            if (query.isEmpty()) {
                _searchResult.value = emptyList()
            } else {
                _searchResult.value = crmRepository.searchClients(companyId, query)
            }
        }
    }

    fun addLead(name: String, source: String, estValue: Double) {
        viewModelScope.launch {
            val companyId = _activeCompanyId.value ?: return@launch
            val newLead = Client(
                companyId = companyId,
                name = name,
                status = LeadStage.LEAD,
                leadSource = source,
                estimatedValue = estValue
            )
            saveClientLeadUseCase(newLead)
        }
    }
}
