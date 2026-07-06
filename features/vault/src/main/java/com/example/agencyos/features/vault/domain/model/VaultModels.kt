package com.example.agencyos.features.vault.domain.model

data class BluetoothPrinter(
    val name: String,
    val macAddress: String,
    val isBonded: Boolean
)

data class OcrParsedContact(
    val clientName: String = "",
    val phone: String = "",
    val email: String = "",
    val website: String = ""
)

data class BackupMetaData(
    val version: Int,
    val timestamp: Long,
    val clientCount: Int,
    val projectCount: Int,
    val invoiceCount: Int,
    val fileSize: Long
)
