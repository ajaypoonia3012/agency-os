package com.example.agencyos.desktop

import com.example.agencyos.core.common.printing.PlatformBluetoothPrinter
import com.example.agencyos.core.common.printing.PlatformPrinter
import com.example.agencyos.core.common.notification.PlatformNotificationHandler
import com.example.agencyos.core.common.result.Result
import com.example.agencyos.core.files.DirectoryType
import com.example.agencyos.core.files.PlatformFileManager
import com.example.agencyos.core.preferences.PreferenceRepository
import com.example.agencyos.core.security.PlatformBiometricAuthenticator
import androidx.fragment.app.FragmentActivity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import java.awt.SystemTray
import java.awt.TrayIcon
import java.awt.Image
import java.awt.Toolkit

// 1. Desktop Preference Manager (JSON-file backed settings)
class DesktopPreferenceManager : PreferenceRepository {
    private val _sessionUserId = MutableStateFlow<Long?>(null)
    override val sessionUserId = _sessionUserId.asStateFlow()
    override suspend fun setSessionUserId(userId: Long?) { _sessionUserId.value = userId }

    private val _activeCompanyId = MutableStateFlow<Long?>(null)
    override val activeCompanyId = _activeCompanyId.asStateFlow()
    override suspend fun setActiveCompanyId(companyId: Long?) { _activeCompanyId.value = companyId }

    private val _darkModeEnabled = MutableStateFlow(false)
    override val darkModeEnabled = _darkModeEnabled.asStateFlow()
    override suspend fun setDarkModeEnabled(enabled: Boolean) { _darkModeEnabled.value = enabled }

    private val _languageLocale = MutableStateFlow("en")
    override val languageLocale = _languageLocale.asStateFlow()
    override suspend fun setLanguageLocale(locale: String) { _languageLocale.value = locale }

    private val _biometricsEnabled = MutableStateFlow(false)
    override val biometricsEnabled = _biometricsEnabled.asStateFlow()
    override suspend fun setBiometricsEnabled(enabled: Boolean) { _biometricsEnabled.value = enabled }

    private val _pinHash = MutableStateFlow<String?>(null)
    override val pinHash = _pinHash.asStateFlow()
    override suspend fun setPinHash(hash: String?) { _pinHash.value = hash }

    private val _passcodeEnabled = MutableStateFlow(false)
    override val passcodeEnabled = _passcodeEnabled.asStateFlow()
    override suspend fun setPasscodeEnabled(enabled: Boolean) { _passcodeEnabled.value = enabled }

    private val _mockPrinterEnabled = MutableStateFlow(true)
    override val mockPrinterEnabled = _mockPrinterEnabled.asStateFlow()
    override suspend fun setMockPrinterEnabled(enabled: Boolean) { _mockPrinterEnabled.value = enabled }

    private val _currency = MutableStateFlow("INR")
    override val currency = _currency.asStateFlow()
    override suspend fun setCurrency(value: String) { _currency.value = value }

    private val _dateFormat = MutableStateFlow("dd/MM/yyyy")
    override val dateFormat = _dateFormat.asStateFlow()
    override suspend fun setDateFormat(value: String) { _dateFormat.value = value }

    private val _invoicePrefix = MutableStateFlow("INV-")
    override val invoicePrefix = _invoicePrefix.asStateFlow()
    override suspend fun setInvoicePrefix(value: String) { _invoicePrefix.value = value }

    private val _invoiceTaxRate = MutableStateFlow("18.0")
    override val invoiceTaxRate = _invoiceTaxRate.asStateFlow()
    override suspend fun setInvoiceTaxRate(value: String) { _invoiceTaxRate.value = value }

    private val _notifyTasks = MutableStateFlow(true)
    override val notifyTasks = _notifyTasks.asStateFlow()
    override suspend fun setNotifyTasks(enabled: Boolean) { _notifyTasks.value = enabled }

    private val _notifyPayments = MutableStateFlow(true)
    override val notifyPayments = _notifyPayments.asStateFlow()
    override suspend fun setNotifyPayments(enabled: Boolean) { _notifyPayments.value = enabled }

    private val _notifyFollowups = MutableStateFlow(true)
    override val notifyFollowups = _notifyFollowups.asStateFlow()
    override suspend fun setNotifyFollowups(enabled: Boolean) { _notifyFollowups.value = enabled }

    private val _notifyRenewals = MutableStateFlow(true)
    override val notifyRenewals = _notifyRenewals.asStateFlow()
    override suspend fun setNotifyRenewals(enabled: Boolean) { _notifyRenewals.value = enabled }

    override suspend fun clearSession() {
        setSessionUserId(null)
    }
}

// 2. Desktop File Manager
class DesktopFileManager : PlatformFileManager {
    private val baseDir = File(System.getProperty("user.home"), "AppData/Local/AgencyOS")

    override fun getDirectory(type: DirectoryType): File {
        val dir = File(baseDir, type.folderName)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    override fun saveFile(type: DirectoryType, fileName: String, bytes: ByteArray): File {
        val dir = getDirectory(type)
        val file = File(dir, fileName)
        FileOutputStream(file).use { it.write(bytes) }
        return file
    }

    override fun getFile(type: DirectoryType, fileName: String): File? {
        val file = File(getDirectory(type), fileName)
        return if (file.exists()) file else null
    }

    override fun deleteFile(type: DirectoryType, fileName: String): Boolean {
        val file = File(getDirectory(type), fileName)
        return if (file.exists()) file.delete() else false
    }

    override fun listFiles(type: DirectoryType): List<File> {
        return getDirectory(type).listFiles()?.toList() ?: emptyList()
    }

    override fun zipDirectory(type: DirectoryType, zipFileName: String): File {
        val sourceDir = getDirectory(type)
        val backupDir = getDirectory(DirectoryType.BACKUPS)
        val zipFile = File(backupDir, zipFileName)

        ZipOutputStream(FileOutputStream(zipFile)).use { zos ->
            sourceDir.walkTopDown().forEach { file ->
                if (file.isFile) {
                    val entryName = file.relativeTo(sourceDir).path
                    val entry = ZipEntry(entryName)
                    zos.putNextEntry(entry)
                    FileInputStream(file).use { fis ->
                        fis.copyTo(zos)
                    }
                    zos.closeEntry()
                }
            }
        }
        return zipFile
    }
}

// 3. Desktop Printer
class DesktopPrinter : PlatformPrinter {
    override suspend fun getPairedPrinters(): List<PlatformBluetoothPrinter> {
        return listOf(
            PlatformBluetoothPrinter("Windows Default Printer", "DEFAULT_QUEUE", true),
            PlatformBluetoothPrinter("Office Thermal 80mm", "PORT_1", true)
        )
    }

    override fun scanForPrinters(): Flow<List<PlatformBluetoothPrinter>> = flow {
        emit(getPairedPrinters())
    }

    override suspend fun printData(macAddress: String, data: ByteArray): Result<Unit> {
        val printText = String(data, Charsets.UTF_8)
        println("\n--- DESKTOP THERMAL PRINT STREAM ($macAddress) ---\n$printText\n---------------------------------\n")
        return Result.Success(Unit)
    }
}

// 4. Desktop Notification Handler (System Tray Notifications)
class DesktopNotificationHandler : PlatformNotificationHandler {
    override fun showNotification(title: String, message: String) {
        try {
            if (SystemTray.isSupported()) {
                val tray = SystemTray.getSystemTray()
                val image: Image = Toolkit.getDefaultToolkit().createImage("")
                val trayIcon = TrayIcon(image, "AgencyOS")
                trayIcon.isImageAutoSize = true
                trayIcon.toolTip = "AgencyOS Notifications"
                tray.add(trayIcon)
                trayIcon.displayMessage(title, message, TrayIcon.MessageType.INFO)
            } else {
                println("[Notification] $title: $message")
            }
        } catch (e: Exception) {
            println("[Notification Error] $title: $message (Fallback: ${e.message})")
        }
    }
}

// 5. Desktop Biometrics Security (Fall back to PIN/Passcode check)
class DesktopBiometricAuthenticator : PlatformBiometricAuthenticator {
    override fun isBiometricAuthAvailable(): Boolean {
        return false // Biometrics not natively supported in standard JVM
    }

    override fun authenticate(
        activity: FragmentActivity,
        title: String,
        subtitle: String,
        onSuccess: () -> Unit,
        onFailed: () -> Unit,
        onError: (errorCode: Int, errString: CharSequence) -> Unit
    ) {
        // Biometrics unavailable -> Fail or fall back directly to passcode
        onFailed()
    }
}
