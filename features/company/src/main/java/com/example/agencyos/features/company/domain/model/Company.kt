package com.example.agencyos.features.company.domain.model

data class Company(
    val id: Long = 0,
    val name: String,
    val logoPath: String? = null,
    val phone: String,
    val email: String,
    val website: String? = null,
    val gstNumber: String? = null,
    val panNumber: String? = null,
    val address: String,
    val bankName: String? = null,
    val bankAccountNumber: String? = null,
    val bankIfsc: String? = null,
    val upiId: String? = null,
    val invoicePrefix: String = "INV-",
    val currency: String = "INR",
    val timezone: String = "Asia/Kolkata",
    val primaryColor: String = "#1A73E8",
    val secondaryColor: String = "#0D9488",
    val accentColor: String = "#F59E0B",
    val fontName: String = "SansSerif",
    val pdfTheme: String = "CLASSIC",
    val invoiceLayout: String = "STANDARD",
    val receiptLayout: String = "THERMAL_80MM",
    val termsAndConditions: String? = null
)
