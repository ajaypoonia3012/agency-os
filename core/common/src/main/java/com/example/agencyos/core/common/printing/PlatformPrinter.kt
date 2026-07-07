package com.example.agencyos.core.common.printing

import kotlinx.coroutines.flow.Flow
import com.example.agencyos.core.common.result.Result

data class PlatformBluetoothPrinter(
    val name: String,
    val macAddress: String,
    val isBonded: Boolean
)

interface PlatformPrinter {
    suspend fun getPairedPrinters(): List<PlatformBluetoothPrinter>
    fun scanForPrinters(): Flow<List<PlatformBluetoothPrinter>>
    suspend fun printData(macAddress: String, data: ByteArray): Result<Unit>
}
