package com.example.agencyos.features.vault.domain.usecase

import com.example.agencyos.core.common.coroutines.DispatcherProvider
import com.example.agencyos.core.common.result.Result
import com.example.agencyos.features.vault.domain.model.BackupMetaData
import com.example.agencyos.features.vault.domain.model.BluetoothPrinter
import com.example.agencyos.features.vault.domain.model.OcrParsedContact
import com.example.agencyos.features.vault.domain.repository.VaultRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ProcessBackupUseCase @Inject constructor(
    private val repository: VaultRepository,
    private val dispatchers: DispatcherProvider
) {
    suspend operator fun invoke(destinationUri: String): Result<BackupMetaData> = withContext(dispatchers.io) {
        repository.createBackup(destinationUri)
    }
}

class RestoreBackupUseCase @Inject constructor(
    private val repository: VaultRepository,
    private val dispatchers: DispatcherProvider
) {
    suspend operator fun invoke(sourceUri: String): Result<Unit> = withContext(dispatchers.io) {
        repository.restoreBackup(sourceUri)
    }
}

class ScanBluetoothPrintersUseCase @Inject constructor(
    private val repository: VaultRepository
) {
    operator fun invoke(): Flow<List<BluetoothPrinter>> {
        return repository.scanForPrinters()
    }
    
    suspend fun getPairedPrinters(): List<BluetoothPrinter> {
        return repository.getPairedPrinters()
    }
}

class PrintEscPosReceiptUseCase @Inject constructor(
    private val repository: VaultRepository,
    private val dispatchers: DispatcherProvider
) {
    suspend operator fun invoke(macAddress: String, data: ByteArray): Result<Unit> = withContext(dispatchers.io) {
        repository.printData(macAddress, data)
    }
}

class ScanBusinessCardOcrUseCase @Inject constructor(
    private val repository: VaultRepository,
    private val dispatchers: DispatcherProvider
) {
    suspend operator fun invoke(imageUri: String): Result<OcrParsedContact> = withContext(dispatchers.io) {
        repository.recognizeTextFromUri(imageUri)
    }
}
