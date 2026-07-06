package com.example.agencyos.features.crm.domain.model

enum class ActivityType {
    CALL, EMAIL, MEETING, WHATSAPP, NOTE, SYSTEM_EVENT, PROJECT_EVENT, PAYMENT_EVENT, INVOICE_EVENT, FOLLOWUP_EVENT, DOCUMENT_EVENT, DOMAIN_EVENT, HOSTING_EVENT, CUSTOM_EVENT;

    companion object {
        fun fromString(value: String): ActivityType {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: NOTE
        }
    }
}

data class Activity(
    val id: Long = 0,
    val clientId: Long,
    val userId: Long,
    val type: ActivityType,
    val content: String,
    val nextFollowUpDate: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)
