package com.example.agencyos.features.crm.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agencyos.core.common.model.UiState
import com.example.agencyos.core.common.result.Result
import com.example.agencyos.core.preferences.PreferenceRepository
import com.example.agencyos.features.crm.domain.model.Activity
import com.example.agencyos.features.crm.domain.model.ActivityType
import com.example.agencyos.features.crm.domain.model.Client
import com.example.agencyos.features.crm.domain.model.ClientContact
import com.example.agencyos.features.crm.domain.model.CustomFieldValue
import com.example.agencyos.features.crm.domain.model.LeadStage
import com.example.agencyos.features.crm.domain.usecase.GetClientTimelineUseCase
import com.example.agencyos.features.crm.domain.usecase.LogActivityUseCase
import com.example.agencyos.features.crm.domain.repository.CrmRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ClientWorkspaceViewModel @Inject constructor(
    private val getClientTimelineUseCase: GetClientTimelineUseCase,
    private val logActivityUseCase: LogActivityUseCase,
    private val crmRepository: CrmRepository,
    private val preferenceRepository: PreferenceRepository
) : ViewModel() {

    private val _clientState = MutableStateFlow<UiState<Client>>(UiState.Loading)
    val clientState: StateFlow<UiState<Client>> = _clientState.asStateFlow()

    private val _timelineState = MutableStateFlow<List<Activity>>(emptyList())
    val timelineState: StateFlow<List<Activity>> = _timelineState.asStateFlow()

    private val _contactsState = MutableStateFlow<List<ClientContact>>(emptyList())
    val contactsState: StateFlow<List<ClientContact>> = _contactsState.asStateFlow()

    private val _customFieldValues = MutableStateFlow<List<CustomFieldValue>>(emptyList())
    val customFieldValues: StateFlow<List<CustomFieldValue>> = _customFieldValues.asStateFlow()

    private var currentClientId: Long = 0L

    fun loadWorkspace(clientId: Long) {
        currentClientId = clientId
        viewModelScope.launch {
            _clientState.value = UiState.Loading
            val client = crmRepository.getClientById(clientId)
            if (client == null) {
                _clientState.value = UiState.Error("Client not found")
            } else {
                _clientState.value = UiState.Success(client)
                loadTimelineAndContacts(clientId)
            }
        }
    }

    private fun loadTimelineAndContacts(clientId: Long) {
        getClientTimelineUseCase(clientId).onEach { result ->
            if (result is Result.Success) {
                _timelineState.value = result.data
            }
        }.launchIn(viewModelScope)

        crmRepository.getContactsForClient(clientId).onEach { list ->
            _contactsState.value = list
        }.launchIn(viewModelScope)

        crmRepository.getCustomFieldValues(clientId).onEach { list ->
            _customFieldValues.value = list
        }.launchIn(viewModelScope)
    }

    fun updateStage(stage: LeadStage) {
        viewModelScope.launch {
            crmRepository.updateLeadStage(currentClientId, stage.name)
            // Log a system event regarding stage change
            logActivity(
                type = ActivityType.SYSTEM_EVENT,
                content = "Pipeline stage updated to ${stage.name}"
            )
            // Refresh
            loadWorkspace(currentClientId)
        }
    }

    fun logActivity(type: ActivityType, content: String, nextFollowUpDate: Long? = null) {
        viewModelScope.launch {
            // Get active logged in user session ID
            preferenceRepository.sessionUserId.onEach { userId ->
                val authorId = userId ?: 1L // Default author ID if not logged in
                val activity = Activity(
                    clientId = currentClientId,
                    userId = authorId,
                    type = type,
                    content = content,
                    nextFollowUpDate = nextFollowUpDate
                )
                logActivityUseCase(activity)
            }.launchIn(viewModelScope)
        }
    }

    fun addContact(name: String, role: String, phone: String, email: String, whatsapp: String?) {
        viewModelScope.launch {
            val contact = ClientContact(
                clientId = currentClientId,
                name = name,
                role = role,
                phone = phone,
                email = email,
                whatsapp = whatsapp
            )
            crmRepository.saveContact(contact)
        }
    }

    fun removeContact(contact: ClientContact) {
        viewModelScope.launch {
            crmRepository.deleteContact(contact)
        }
    }
}
