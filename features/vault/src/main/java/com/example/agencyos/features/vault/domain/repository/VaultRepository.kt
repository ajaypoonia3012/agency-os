package com.example.agencyos.features.vault.domain.repository

import com.example.agencyos.core.common.result.Result
import com.example.agencyos.features.vault.domain.model.BackupMetaData
import com.example.agencyos.features.vault.domain.model.BluetoothPrinter
import com.example.agencyos.features.vault.domain.model.OcrParsedContact
import kotlinx.coroutines.flow.Flow

interface VaultRepository {
    // Bluetooth printing
    suspend fun getPairedPrinters(): List<BluetoothPrinter>
    fun scanForPrinters(): Flow<List<BluetoothPrinter>>
    suspend fun printData(macAddress: String, data: ByteArray): Result<Unit>

    // Backup & Restore
    suspend fun createBackup(destinationUri: String): Result<BackupMetaData>
    suspend fun restoreBackup(sourceUri: String): Result<Unit>

    // OCR
    suspend fun recognizeTextFromUri(imageUri: String): Result<OcrParsedContact>
}
