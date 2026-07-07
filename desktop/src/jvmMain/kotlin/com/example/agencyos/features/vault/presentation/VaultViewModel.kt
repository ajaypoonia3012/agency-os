package com.example.agencyos.features.vault.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agencyos.core.common.model.UiState
import com.example.agencyos.core.common.result.Result
import com.example.agencyos.core.preferences.PreferenceRepository
import com.example.agencyos.desktop.DesktopDatabase
import com.example.agencyos.features.vault.domain.model.BackupMetaData
import com.example.agencyos.features.vault.domain.model.BluetoothPrinter
import com.example.agencyos.features.vault.domain.model.OcrParsedContact
import com.example.agencyos.features.vault.domain.repository.VaultRepository
import com.example.agencyos.core.database.entity.ProjectEntity
import com.example.agencyos.core.database.entity.ClientEntity
import com.example.agencyos.core.database.entity.CredentialEntity
import com.example.agencyos.core.database.entity.CredentialTypeEntity
import com.example.agencyos.core.security.CryptoEngine
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.security.SecureRandom

class VaultViewModel(
    private val repository: VaultRepository,
    private val preferences: PreferenceRepository,
    private val cryptoEngine: CryptoEngine
) : ViewModel() {

    private val _projects = MutableStateFlow<List<ProjectEntity>>(emptyList())
    val projects: StateFlow<List<ProjectEntity>> = _projects.asStateFlow()

    private val _clients = MutableStateFlow<List<ClientEntity>>(emptyList())
    val clients: StateFlow<List<ClientEntity>> = _clients.asStateFlow()

    private val _credentialTypes = MutableStateFlow<List<CredentialTypeEntity>>(emptyList())
    val credentialTypes: StateFlow<List<CredentialTypeEntity>> = _credentialTypes.asStateFlow()

    private val _credentials = MutableStateFlow<List<CredentialEntity>>(emptyList())
    val credentials: StateFlow<List<CredentialEntity>> = _credentials.asStateFlow()

    private val _pairedPrinters = MutableStateFlow<List<BluetoothPrinter>>(emptyList())
    val pairedPrinters: StateFlow<List<BluetoothPrinter>> = _pairedPrinters.asStateFlow()

    private val _mockPrinterEnabled = MutableStateFlow(true)
    val mockPrinterEnabled: StateFlow<Boolean> = _mockPrinterEnabled.asStateFlow()

    private val _printStatus = MutableStateFlow<Result<Unit>?>(null)
    val printStatus: StateFlow<Result<Unit>?> = _printStatus.asStateFlow()

    private val _ocrContact = MutableStateFlow<OcrParsedContact?>(null)
    val ocrContact: StateFlow<OcrParsedContact?> = _ocrContact.asStateFlow()

    private val _ocrStatus = MutableStateFlow<Result<OcrParsedContact>?>(null)
    val ocrStatus: StateFlow<Result<OcrParsedContact>?> = _ocrStatus.asStateFlow()

    private val _backupStatus = MutableStateFlow<Result<BackupMetaData>?>(null)
    val backupStatus: StateFlow<Result<BackupMetaData>?> = _backupStatus.asStateFlow()

    private val _restoreStatus = MutableStateFlow<Result<Unit>?>(null)
    val restoreStatus: StateFlow<Result<Unit>?> = _restoreStatus.asStateFlow()

    private val _securePassword = MutableStateFlow("")
    val securePassword: StateFlow<String> = _securePassword.asStateFlow()

    init {
        loadData()
        loadPrinters()
        loadMockPrinterPreference()
    }

    private fun loadData() {
        viewModelScope.launch {
            DesktopDatabase.projects.collect { list ->
                _projects.value = list.map {
                    ProjectEntity(
                        id = it.id,
                        clientId = it.clientId,
                        name = it.name,
                        description = it.description,
                        status = it.status,
                        budget = it.budget,
                        estimatedCost = it.estimatedCost,
                        actualCost = it.actualCost,
                        estimatedRevenue = it.estimatedRevenue
                    )
                }
            }
        }

        viewModelScope.launch {
            DesktopDatabase.clients.collect { list ->
                _clients.value = list.map {
                    ClientEntity(
                        id = it.id,
                        companyId = 1L,
                        name = it.name,
                        website = it.website,
                        gstNumber = null,
                        panNumber = null,
                        status = it.stage.name
                    )
                }
            }
        }

        viewModelScope.launch {
            DesktopDatabase.credentialTypes.collect { list ->
                _credentialTypes.value = list.map {
                    CredentialTypeEntity(
                        id = it.id,
                        name = it.name,
                        isCustom = false,
                        iconName = null
                    )
                }
            }
        }

        viewModelScope.launch {
            DesktopDatabase.credentials.collect { list ->
                _credentials.value = list.map {
                    CredentialEntity(
                        id = it.id,
                        projectId = it.projectId,
                        credentialTypeId = it.credentialTypeId,
                        label = it.label,
                        encryptedUsername = it.username,
                        encryptedPassword = it.password,
                        encryptedNotes = it.notes
                    )
                }
            }
        }
    }

    private fun loadPrinters() {
        viewModelScope.launch {
            repository.scanForPrinters().collect { list ->
                _pairedPrinters.value = list
            }
        }
    }

    private fun loadMockPrinterPreference() {
        viewModelScope.launch {
            preferences.mockPrinterEnabled.collect { enabled ->
                _mockPrinterEnabled.value = enabled
            }
        }
    }

    fun toggleMockPrinter(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setMockPrinterEnabled(enabled)
            _mockPrinterEnabled.value = enabled
        }
    }

    fun testPrint(macAddress: String, text: String) {
        viewModelScope.launch {
            _printStatus.value = Result.Loading
            val bytes = text.toByteArray(Charsets.UTF_8)
            val res = repository.printData(macAddress, bytes)
            _printStatus.value = res
        }
    }

    fun runOcrOnCard(imageUri: String) {
        viewModelScope.launch {
            _ocrStatus.value = Result.Loading
            val result = repository.recognizeTextFromUri(imageUri)
            _ocrStatus.value = result
            if (result is Result.Success) {
                _ocrContact.value = result.data
            } else {
                _ocrContact.value = null
            }
        }
    }

    fun saveOcrLead(clientName: String, phone: String, email: String, website: String) {
        viewModelScope.launch {
            val list = DesktopDatabase.clients.value.toMutableList()
            val id = (list.maxOfOrNull { it.id } ?: 0L) + 1
            list.add(
                com.example.agencyos.features.crm.domain.model.Client(
                    id = id,
                    name = clientName,
                    email = email,
                    phone = phone,
                    website = website,
                    stage = com.example.agencyos.features.crm.domain.model.LeadStage.LEAD,
                    createdAt = System.currentTimeMillis()
                )
            )
            DesktopDatabase.clients.value = list
        }
    }

    fun generatePassword(length: Int, includeUpper: Boolean, includeNumbers: Boolean, includeSpecial: Boolean) {
        val lower = "abcdefghijklmnopqrstuvwxyz"
        val upper = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
        val numbers = "0123456789"
        val special = "!@#$%^&*()_-+=<>?"
        
        var allowed = lower
        if (includeUpper) allowed += upper
        if (includeNumbers) allowed += numbers
        if (includeSpecial) allowed += special

        val random = SecureRandom()
        val pwd = StringBuilder()
        for (i in 0 until length) {
            pwd.append(allowed[random.nextInt(allowed.length)])
        }
        _securePassword.value = pwd.toString()
    }

    fun saveCredential(projectId: Long, typeId: Long, label: String, user: String, pass: String, notes: String) {
        viewModelScope.launch {
            val list = DesktopDatabase.credentials.value.toMutableList()
            val id = (list.maxOfOrNull { it.id } ?: 0L) + 1
            list.add(
                com.example.agencyos.features.project.domain.model.Credential(
                    id = id,
                    projectId = projectId,
                    username = user,
                    password = pass,
                    notes = notes,
                    credentialTypeId = typeId,
                    label = label,
                    createdAt = System.currentTimeMillis()
                )
            )
            DesktopDatabase.credentials.value = list
        }
    }

    fun createBackup(destinationUri: String) {
        viewModelScope.launch {
            _backupStatus.value = Result.Loading
            val res = repository.createBackup(destinationUri)
            _backupStatus.value = res
        }
    }

    fun restoreBackup(sourceUri: String) {
        viewModelScope.launch {
            _restoreStatus.value = Result.Loading
            val res = repository.restoreBackup(sourceUri)
            _restoreStatus.value = res
        }
    }

    fun decryptField(encrypted: String): String {
        return try {
            cryptoEngine.decrypt(encrypted)
        } catch (e: Exception) {
            "Decryption Error"
        }
    }
}
