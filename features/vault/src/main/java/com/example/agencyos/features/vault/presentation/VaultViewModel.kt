package com.example.agencyos.features.vault.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agencyos.core.common.result.Result
import com.example.agencyos.core.database.dao.ClientDao
import com.example.agencyos.core.database.dao.ProjectDao
import com.example.agencyos.core.database.entity.ClientEntity
import com.example.agencyos.core.database.entity.CredentialEntity
import com.example.agencyos.core.database.entity.CredentialTypeEntity
import com.example.agencyos.core.database.entity.ProjectEntity
import com.example.agencyos.core.preferences.PreferenceRepository
import com.example.agencyos.core.security.CryptoEngine
import com.example.agencyos.features.vault.domain.model.BackupMetaData
import com.example.agencyos.features.vault.domain.model.BluetoothPrinter
import com.example.agencyos.features.vault.domain.model.OcrParsedContact
import com.example.agencyos.features.vault.domain.usecase.PrintEscPosReceiptUseCase
import com.example.agencyos.features.vault.domain.usecase.ProcessBackupUseCase
import com.example.agencyos.features.vault.domain.usecase.RestoreBackupUseCase
import com.example.agencyos.features.vault.domain.usecase.ScanBluetoothPrintersUseCase
import com.example.agencyos.features.vault.domain.usecase.ScanBusinessCardOcrUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.security.SecureRandom
import javax.inject.Inject

@HiltViewModel
class VaultViewModel @Inject constructor(
    private val projectDao: ProjectDao,
    private val clientDao: ClientDao,
    private val cryptoEngine: CryptoEngine,
    private val preferences: PreferenceRepository,
    private val processBackup: ProcessBackupUseCase,
    private val restoreBackup: RestoreBackupUseCase,
    private val scanBluetoothPrinters: ScanBluetoothPrintersUseCase,
    private val printEscPosReceipt: PrintEscPosReceiptUseCase,
    private val scanBusinessCardOcr: ScanBusinessCardOcrUseCase
) : ViewModel() {

    // Projects list
    private val _projects = MutableStateFlow<List<ProjectEntity>>(emptyList())
    val projects: StateFlow<List<ProjectEntity>> = _projects.asStateFlow()

    // Credential Types
    private val _credentialTypes = MutableStateFlow<List<CredentialTypeEntity>>(emptyList())
    val credentialTypes: StateFlow<List<CredentialTypeEntity>> = _credentialTypes.asStateFlow()

    // Credentials vault list
    private val _credentials = MutableStateFlow<List<CredentialEntity>>(emptyList())
    val credentials: StateFlow<List<CredentialEntity>> = _credentials.asStateFlow()

    // Bluetooth printers
    private val _pairedPrinters = MutableStateFlow<List<BluetoothPrinter>>(emptyList())
    val pairedPrinters: StateFlow<List<BluetoothPrinter>> = _pairedPrinters.asStateFlow()

    private val _mockPrinterEnabled = MutableStateFlow(false)
    val mockPrinterEnabled: StateFlow<Boolean> = _mockPrinterEnabled.asStateFlow()

    private val _printStatus = MutableStateFlow<Result<Unit>?>(null)
    val printStatus: StateFlow<Result<Unit>?> = _printStatus.asStateFlow()

    // OCR contact
    private val _ocrContact = MutableStateFlow<OcrParsedContact?>(null)
    val ocrContact: StateFlow<OcrParsedContact?> = _ocrContact.asStateFlow()

    private val _ocrStatus = MutableStateFlow<Result<OcrParsedContact>?>(null)
    val ocrStatus: StateFlow<Result<OcrParsedContact>?> = _ocrStatus.asStateFlow()

    // Backup & Restore
    private val _backupStatus = MutableStateFlow<Result<BackupMetaData>?>(null)
    val backupStatus: StateFlow<Result<BackupMetaData>?> = _backupStatus.asStateFlow()

    private val _restoreStatus = MutableStateFlow<Result<Unit>?>(null)
    val restoreStatus: StateFlow<Result<Unit>?> = _restoreStatus.asStateFlow()

    init {
        loadProjects()
        loadCredentialTypes()
        loadPrinters()
        loadMockPrinterPreference()
    }

    private fun loadProjects() {
        viewModelScope.launch {
            // Standard fallback query since we don't have companyId parameters here
            projectDao.getProjectsForClientFlow(1L).collect { list ->
                _projects.value = list
            }
        }
    }

    private fun loadCredentialTypes() {
        viewModelScope.launch {
            projectDao.getCredentialTypesFlow().collect { list ->
                _credentialTypes.value = list
            }
        }
    }

    fun loadCredentials(projectId: Long) {
        viewModelScope.launch {
            projectDao.getCredentialsForProjectFlow(projectId).collect { list ->
                _credentials.value = list
            }
        }
    }

    fun saveCredential(
        id: Long = 0,
        projectId: Long,
        credentialTypeId: Long,
        label: String,
        usernamePlain: String,
        passwordPlain: String,
        notesPlain: String?
    ) {
        viewModelScope.launch {
            val entity = CredentialEntity(
                id = id,
                projectId = projectId,
                credentialTypeId = credentialTypeId,
                label = label,
                encryptedUsername = cryptoEngine.encrypt(usernamePlain),
                encryptedPassword = cryptoEngine.encrypt(passwordPlain),
                encryptedNotes = notesPlain?.let { cryptoEngine.encrypt(it) }
            )
            projectDao.insertCredential(entity)
            loadCredentials(projectId)
        }
    }

    fun decryptField(encryptedText: String): String {
        return try {
            cryptoEngine.decrypt(encryptedText)
        } catch (e: Exception) {
            "Decryption Error"
        }
    }

    private fun loadPrinters() {
        viewModelScope.launch {
            scanBluetoothPrinters().collect { list ->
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
            val res = printEscPosReceipt(macAddress, bytes)
            _printStatus.value = res
        }
    }

    fun runOcrOnCard(imageUri: String) {
        viewModelScope.launch {
            _ocrStatus.value = Result.Loading
            val result = scanBusinessCardOcr(imageUri)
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
            val client = ClientEntity(
                companyId = 1L,
                name = clientName,
                website = website.takeIf { it.isNotEmpty() },
                status = "LEAD"
            )
            val clientId = clientDao.insertClient(client)

            val contact = com.example.agencyos.core.database.entity.ClientContactEntity(
                clientId = clientId,
                name = clientName,
                role = "Primary",
                phone = phone,
                email = email
            )
            clientDao.insertContact(contact)

            val lead = com.example.agencyos.core.database.entity.LeadEntity(
                clientId = clientId,
                source = "OCR Scanned Business Card",
                pipelineStage = "LEAD"
            )
            clientDao.insertLead(lead)

            _ocrContact.value = null // reset
        }
    }

    fun triggerBackup(destinationPath: String) {
        viewModelScope.launch {
            _backupStatus.value = Result.Loading
            val res = processBackup(destinationPath)
            _backupStatus.value = res
        }
    }

    fun triggerRestore(sourcePath: String) {
        viewModelScope.launch {
            _restoreStatus.value = Result.Loading
            val res = restoreBackup(sourcePath)
            _restoreStatus.value = res
        }
    }

    fun generateSecurePassword(length: Int = 14): String {
        val uppercase = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
        val lowercase = "abcdefghijklmnopqrstuvwxyz"
        val digits = "0123456789"
        val special = "!@#$%^&*()-_=+"
        val allChars = uppercase + lowercase + digits + special

        val random = SecureRandom()
        val password = StringBuilder()

        // Ensure at least one character from each set
        password.append(uppercase[random.nextInt(uppercase.length)])
        password.append(lowercase[random.nextInt(lowercase.length)])
        password.append(digits[random.nextInt(digits.length)])
        password.append(special[random.nextInt(special.length)])

        for (i in 4 until length) {
            password.append(allChars[random.nextInt(allChars.length)])
        }

        return password.toString().toList().shuffled().joinToString("")
    }

    fun calculatePasswordStrength(password: String): Int {
        if (password.length < 6) return 1
        var score = 2
        if (password.length >= 10) score++
        if (password.any { it.isUpperCase() }) score++
        if (password.any { it.isDigit() }) score++
        if (password.any { "!@#$%^&*()-_=+".contains(it) }) score++
        return score.coerceAtLeast(1).coerceAtMost(4)
    }
}
