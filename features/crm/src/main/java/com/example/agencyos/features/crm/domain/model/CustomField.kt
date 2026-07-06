package com.example.agencyos.features.crm.domain.model

data class CustomField(
    val id: Long = 0,
    val fieldName: String,
    val fieldType: String, // TEXT, NUMBER, BOOLEAN, DATE
    val isRequired: Boolean = false
)

data class CustomFieldValue(
    val id: Long = 0,
    val clientId: Long,
    val fieldId: Long,
    val fieldValue: String
)
