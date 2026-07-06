package com.example.agencyos.features.company.data.mapper

import com.example.agencyos.core.database.entity.CompanyEntity
import com.example.agencyos.features.company.domain.model.Company

fun CompanyEntity.toDomain(): Company {
    return Company(
        id = id,
        name = name,
        logoPath = logoPath,
        phone = phone,
        email = email,
        website = website,
        gstNumber = gstNumber,
        panNumber = panNumber,
        address = address,
        bankName = bankName,
        bankAccountNumber = bankAccountNumber,
        bankIfsc = bankIfsc,
        upiId = upiId,
        invoicePrefix = invoicePrefix,
        currency = currency,
        timezone = timezone,
        primaryColor = primaryColor,
        secondaryColor = secondaryColor,
        accentColor = accentColor,
        fontName = fontName,
        pdfTheme = pdfTheme,
        invoiceLayout = invoiceLayout,
        receiptLayout = receiptLayout,
        termsAndConditions = termsAndConditions
    )
}

fun Company.toEntity(): CompanyEntity {
    return CompanyEntity(
        id = id,
        name = name,
        logoPath = logoPath,
        phone = phone,
        email = email,
        address = address,
        gstNumber = gstNumber,
        website = website,
        bankName = bankName,
        bankAccountNumber = bankAccountNumber,
        bankIfsc = bankIfsc,
        upiId = upiId,
        panNumber = panNumber,
        invoicePrefix = invoicePrefix,
        currency = currency,
        timezone = timezone,
        primaryColor = primaryColor,
        secondaryColor = secondaryColor,
        accentColor = accentColor,
        fontName = fontName,
        pdfTheme = pdfTheme,
        invoiceLayout = invoiceLayout,
        receiptLayout = receiptLayout,
        termsAndConditions = termsAndConditions
    )
}
