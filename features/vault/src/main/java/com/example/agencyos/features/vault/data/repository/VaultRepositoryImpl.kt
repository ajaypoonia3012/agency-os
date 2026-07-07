package com.example.agencyos.features.vault.data.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.agencyos.core.common.result.Result
import com.example.agencyos.core.common.printing.PlatformPrinter
import com.example.agencyos.core.database.AgencyOSDatabase
import com.example.agencyos.core.preferences.PreferenceRepository
import com.example.agencyos.features.vault.domain.model.BackupMetaData
import com.example.agencyos.features.vault.domain.model.BluetoothPrinter
import com.example.agencyos.features.vault.domain.model.OcrParsedContact
import com.example.agencyos.features.vault.domain.repository.VaultRepository
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.inject.Inject
import kotlin.coroutines.resume

class VaultRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val db: AgencyOSDatabase,
    private val preferences: PreferenceRepository,
    private val platformPrinter: PlatformPrinter
) : VaultRepository {

    companion object {
        private const val TAG = "VaultRepository"
    }

    override suspend fun getPairedPrinters(): List<BluetoothPrinter> {
        return platformPrinter.getPairedPrinters().map {
            BluetoothPrinter(
                name = it.name,
                macAddress = it.macAddress,
                isBonded = it.isBonded
            )
        }
    }

    override fun scanForPrinters(): Flow<List<BluetoothPrinter>> {
        return platformPrinter.scanForPrinters().map { list ->
            list.map {
                BluetoothPrinter(
                    name = it.name,
                    macAddress = it.macAddress,
                    isBonded = it.isBonded
                )
            }
        }
    }

    override suspend fun printData(macAddress: String, data: ByteArray): Result<Unit> {
        return platformPrinter.printData(macAddress, data)
    }

    override suspend fun createBackup(destinationUri: String): Result<BackupMetaData> {
        return try {
            // Checkpoint WAL contents into main DB file
            try {
                db.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(FULL)").use { it.moveToFirst() }
            } catch (e: Exception) {
                Log.w(TAG, "Checkpoint query failed, proceeding with copy", e)
            }

            val dbFile = context.getDatabasePath("agency_os.db")
            if (!dbFile.exists()) {
                return Result.Error(Exception("Database file does not exist"))
            }

            val destFile = File(destinationUri)
            destFile.parentFile?.mkdirs()

            ZipOutputStream(FileOutputStream(destFile)).use { zos ->
                zos.putNextEntry(ZipEntry(dbFile.name))
                FileInputStream(dbFile).use { fis ->
                    fis.copyTo(zos)
                }
                zos.closeEntry()
            }

            val clientCount = try {
                db.openHelper.writableDatabase.query("SELECT COUNT(*) FROM clients").use { cursor ->
                    if (cursor.moveToFirst()) cursor.getInt(0) else 0
                }
            } catch (e: Exception) {
                0
            }

            val projectCount = try {
                db.openHelper.writableDatabase.query("SELECT COUNT(*) FROM projects").use { cursor ->
                    if (cursor.moveToFirst()) cursor.getInt(0) else 0
                }
            } catch (e: Exception) {
                0
            }

            val invoiceCount = try {
                db.openHelper.writableDatabase.query("SELECT COUNT(*) FROM invoices").use { cursor ->
                    if (cursor.moveToFirst()) cursor.getInt(0) else 0
                }
            } catch (e: Exception) {
                0
            }

            Result.Success(
                BackupMetaData(
                    version = 1,
                    timestamp = System.currentTimeMillis(),
                    clientCount = clientCount,
                    projectCount = projectCount,
                    invoiceCount = invoiceCount,
                    fileSize = destFile.length()
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "Backup creation failed", e)
            Result.Error(e)
        }
    }

    override suspend fun restoreBackup(sourceUri: String): Result<Unit> {
        return try {
            val backupFile = File(sourceUri)
            if (!backupFile.exists()) {
                return Result.Error(Exception("Backup source file not found"))
            }

            db.close()

            val dbFile = context.getDatabasePath("agency_os.db")
            val walFile = context.getDatabasePath("agency_os.db-wal")
            val shmFile = context.getDatabasePath("agency_os.db-shm")

            // Delete existing files
            dbFile.delete()
            walFile.delete()
            shmFile.delete()

            ZipInputStream(FileInputStream(backupFile)).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    if (entry.name == "agency_os.db") {
                        FileOutputStream(dbFile).use { fos ->
                            zis.copyTo(fos)
                        }
                    }
                    entry = zis.nextEntry
                }
            }

            Result.Success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Restore failed", e)
            Result.Error(e)
        }
    }

    override suspend fun recognizeTextFromUri(imageUri: String): Result<OcrParsedContact> {
        return try {
            val image = InputImage.fromFilePath(context, Uri.parse(imageUri))
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

            suspendCancellableCoroutine { continuation ->
                recognizer.process(image)
                    .addOnSuccessListener { visionText ->
                        val contact = parseVisionText(visionText.text)
                        continuation.resume(Result.Success(contact))
                    }
                    .addOnFailureListener { e ->
                        continuation.resume(Result.Error(e))
                    }
            }
        } catch (e: Exception) {
            Log.e(TAG, "OCR recognition failed", e)
            Result.Error(e)
        }
    }

    private fun parseVisionText(text: String): OcrParsedContact {
        if (text.isBlank()) return OcrParsedContact()

        val emailRegex = "[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}".toRegex()
        val webRegex = "(https?://)?(www\\.)?[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}".toRegex()
        val phoneRegex = "(\\+?\\d{1,4}[-\\s]?)?\\(?\\d{3,5}\\)?[-\\s]?\\d{3,5}[-\\s]?\\d{3,5}".toRegex()

        val email = emailRegex.find(text)?.value ?: ""
        val website = webRegex.find(text)?.value ?: ""
        val phone = phoneRegex.find(text)?.value ?: ""

        val lines = text.split("\n").map { it.trim() }.filter { it.isNotBlank() }
        val name = lines.firstOrNull { line ->
            !line.contains("@") && !line.contains(".") && !line.any { it.isDigit() } && line.length > 3
        } ?: "New OCR Lead"

        return OcrParsedContact(
            clientName = name,
            phone = phone,
            email = email,
            website = website
        )
    }
}
