package com.example.agencyos.features.vault.domain.usecase

import com.example.agencyos.core.common.coroutines.DispatcherProvider
import com.example.agencyos.core.common.result.Result
import com.example.agencyos.features.vault.domain.model.BackupMetaData
import com.example.agencyos.features.vault.domain.model.BluetoothPrinter
import com.example.agencyos.features.vault.domain.model.OcrParsedContact
import com.example.agencyos.features.vault.domain.repository.VaultRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.security.SecureRandom

class FakeVaultRepository : VaultRepository {
    private val printers = mutableListOf<BluetoothPrinter>()
    var mockOcrResult = OcrParsedContact()

    override suspend fun getPairedPrinters(): List<BluetoothPrinter> = printers
    override fun scanForPrinters(): Flow<List<BluetoothPrinter>> = flowOf(printers)

    override suspend fun printData(macAddress: String, data: ByteArray): Result<Unit> {
        return Result.Success(Unit)
    }

    override suspend fun createBackup(destinationUri: String): Result<BackupMetaData> {
        return Result.Success(
            BackupMetaData(
                version = 1,
                timestamp = System.currentTimeMillis(),
                clientCount = 0,
                projectCount = 0,
                invoiceCount = 0,
                fileSize = 1024L
            )
        )
    }

    override suspend fun restoreBackup(sourceUri: String): Result<Unit> {
        return Result.Success(Unit)
    }

    override suspend fun recognizeTextFromUri(imageUri: String): Result<OcrParsedContact> {
        return Result.Success(mockOcrResult)
    }
}

class TestDispatcherProvider : DispatcherProvider {
    override val main: CoroutineDispatcher = Dispatchers.Unconfined
    override val io: CoroutineDispatcher = Dispatchers.Unconfined
    override val default: CoroutineDispatcher = Dispatchers.Unconfined
    override val unconfined: CoroutineDispatcher = Dispatchers.Unconfined
}

class VaultUseCaseTest {

    private lateinit var repository: FakeVaultRepository
    private lateinit var processBackup: ProcessBackupUseCase
    private lateinit var restoreBackup: RestoreBackupUseCase
    private lateinit var scanBusinessCardOcr: ScanBusinessCardOcrUseCase

    @Before
    fun setUp() {
        repository = FakeVaultRepository()
        val dispatchers = TestDispatcherProvider()
        processBackup = ProcessBackupUseCase(repository, dispatchers)
        restoreBackup = RestoreBackupUseCase(repository, dispatchers)
        scanBusinessCardOcr = ScanBusinessCardOcrUseCase(repository, dispatchers)
    }

    @Test
    fun testBackupAndRestore() = runTest {
        val backupRes = processBackup("/mock/backup.zip")
        assertTrue(backupRes is Result.Success)
        assertEquals(1024L, (backupRes as Result.Success).data.fileSize)

        val restoreRes = restoreBackup("/mock/backup.zip")
        assertTrue(restoreRes is Result.Success)
    }

    @Test
    fun testOcrParsedText() = runTest {
        repository.mockOcrResult = OcrParsedContact(
            clientName = "Ajay Poonia",
            phone = "+919988776655",
            email = "ajay@example.com",
            website = "example.com"
        )
        val ocrRes = scanBusinessCardOcr("content://media/card.jpg")
        assertTrue(ocrRes is Result.Success)
        assertEquals("Ajay Poonia", (ocrRes as Result.Success).data.clientName)
        assertEquals("+919988776655", ocrRes.data.phone)
        assertEquals("ajay@example.com", ocrRes.data.email)
    }

    @Test
    fun testPasswordStrengthLogic() {
        // Password strength levels: 1 (Too short/Weak) to 4 (Strong)
        fun calculatePasswordStrength(password: String): Int {
            if (password.length < 6) return 1
            var score = 2
            if (password.length >= 10) score++
            if (password.any { it.isUpperCase() }) score++
            if (password.any { it.isDigit() }) score++
            if (password.any { "!@#$%^&*()-_=+".contains(it) }) score++
            return score.coerceAtLeast(1).coerceAtMost(4)
        }

        assertEquals(1, calculatePasswordStrength("123"))
        assertEquals(1, calculatePasswordStrength("abc"))
        assertEquals(2, calculatePasswordStrength("abcdefg")) // weak: length only
        assertEquals(4, calculatePasswordStrength("Abcdefgh1!")) // strong: length, upper, digit, special
    }

    @Test
    fun testPasswordGeneration() {
        fun generateSecurePassword(length: Int = 14): String {
            val uppercase = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
            val lowercase = "abcdefghijklmnopqrstuvwxyz"
            val digits = "0123456789"
            val special = "!@#$%^&*()-_=+"
            val allChars = uppercase + lowercase + digits + special

            val random = SecureRandom()
            val password = StringBuilder()

            password.append(uppercase[random.nextInt(uppercase.length)])
            password.append(lowercase[random.nextInt(lowercase.length)])
            password.append(digits[random.nextInt(digits.length)])
            password.append(special[random.nextInt(special.length)])

            for (i in 4 until length) {
                password.append(allChars[random.nextInt(allChars.length)])
            }

            return password.toString().toList().shuffled().joinToString("")
        }

        val pass = generateSecurePassword(14)
        assertEquals(14, pass.length)
        assertTrue(pass.any { it.isUpperCase() })
        assertTrue(pass.any { it.isLowerCase() })
        assertTrue(pass.any { it.isDigit() })
    }
}
