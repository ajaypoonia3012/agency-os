package com.example.agencyos.features.crm.domain.model

enum class LeadStage {
    LEAD, QUALIFIED, PROPOSAL_SENT, NEGOTIATION, WON, ACTIVE_CLIENT, COMPLETED, RETAINER, PAUSED, INACTIVE, ARCHIVED;

    companion object {
        fun fromString(value: String): LeadStage {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: LEAD
        }
    }
}

data class Client(
    val id: Long = 0,
    val companyId: Long,
    val name: String,
    val website: String? = null,
    val gstNumber: String? = null,
    val panNumber: String? = null,
    val status: LeadStage = LeadStage.LEAD,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val leadSource: String? = null,
    val estimatedValue: Double? = null,
    val lostReason: String? = null
)
