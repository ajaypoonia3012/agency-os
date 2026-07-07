package com.example.agencyos.features.vault.data.printing

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.util.Log
import com.example.agencyos.core.common.result.Result
import com.example.agencyos.core.common.printing.PlatformPrinter
import com.example.agencyos.core.common.printing.PlatformBluetoothPrinter
import com.example.agencyos.core.preferences.PreferenceRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidPlatformPrinter @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferences: PreferenceRepository
) : PlatformPrinter {

    companion object {
        private const val TAG = "AndroidPlatformPrinter"
        private val SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    }

    private val bluetoothManager: BluetoothManager? by lazy {
        context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    }

    private val bluetoothAdapter: BluetoothAdapter? by lazy {
        bluetoothManager?.adapter
    }

    @SuppressLint("MissingPermission")
    override suspend fun getPairedPrinters(): List<PlatformBluetoothPrinter> {
        return try {
            val bondedDevices = bluetoothAdapter?.bondedDevices
            bondedDevices?.map { device ->
                PlatformBluetoothPrinter(
                    name = device.name ?: "Unknown",
                    macAddress = device.address,
                    isBonded = true
                )
            } ?: emptyList()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get paired printers", e)
            emptyList()
        }
    }

    override fun scanForPrinters(): Flow<List<PlatformBluetoothPrinter>> = flow {
        emit(getPairedPrinters())
    }

    @SuppressLint("MissingPermission")
    override suspend fun printData(macAddress: String, data: ByteArray): Result<Unit> {
        val isMock = preferences.mockPrinterEnabled.first()
        if (isMock) {
            val content = String(data, Charsets.UTF_8)
            Log.d("MockThermalPrinter", "\n=== PRINT START ===\n$content\n=== PRINT END ===\n")
            return Result.Success(Unit)
        }

        if (bluetoothAdapter == null || !bluetoothAdapter!!.isEnabled) {
            return Result.Error(Exception("Bluetooth is disabled or unavailable"))
        }

        return try {
            val device = bluetoothAdapter!!.getRemoteDevice(macAddress)
            val socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
            socket.connect()
            socket.outputStream.write(data)
            socket.outputStream.flush()
            socket.close()
            Result.Success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Printing failed", e)
            Result.Error(e)
        }
    }
}
