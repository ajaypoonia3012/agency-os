package com.example.agencyos.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "companies")
data class CompanyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    @ColumnInfo(name = "logo_path") val logoPath: String? = null,
    val phone: String,
    val email: String,
    val address: String,
    @ColumnInfo(name = "gst_number") val gstNumber: String? = null,
    val website: String? = null,
    @ColumnInfo(name = "bank_name") val bankName: String? = null,
    @ColumnInfo(name = "bank_account_number") val bankAccountNumber: String? = null,
    @ColumnInfo(name = "bank_ifsc") val bankIfsc: String? = null,
    @ColumnInfo(name = "upi_id") val upiId: String? = null,
    @ColumnInfo(name = "pan_number") val panNumber: String? = null,
    @ColumnInfo(name = "invoice_prefix") val invoicePrefix: String = "INV-",
    val currency: String = "INR",
    val timezone: String = "Asia/Kolkata",
    @ColumnInfo(name = "primary_color") val primaryColor: String = "#1A73E8",
    @ColumnInfo(name = "secondary_color") val secondaryColor: String = "#0D9488",
    @ColumnInfo(name = "accent_color") val accentColor: String = "#F59E0B",
    @ColumnInfo(name = "font_name") val fontName: String = "SansSerif",
    @ColumnInfo(name = "pdf_theme") val pdfTheme: String = "CLASSIC",
    @ColumnInfo(name = "invoice_layout") val invoiceLayout: String = "STANDARD",
    @ColumnInfo(name = "receipt_layout") val receiptLayout: String = "THERMAL_80MM",
    @ColumnInfo(name = "terms_and_conditions") val termsAndConditions: String? = null
)
