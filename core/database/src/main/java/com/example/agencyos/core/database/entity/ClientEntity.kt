package com.example.agencyos.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class LeadStage {
    LEAD, QUALIFIED, PROPOSAL_SENT, NEGOTIATION, WON, ACTIVE_CLIENT, COMPLETED, RETAINER, PAUSED, INACTIVE, ARCHIVED
}

enum class ActivityType {
    CALL, EMAIL, MEETING, WHATSAPP, NOTE, SYSTEM_EVENT, PROJECT_EVENT, PAYMENT_EVENT, INVOICE_EVENT, FOLLOWUP_EVENT, DOCUMENT_EVENT, DOMAIN_EVENT, HOSTING_EVENT, CUSTOM_EVENT
}

@Entity(
    tableName = "clients",
    foreignKeys = [
        ForeignKey(
            entity = CompanyEntity::class,
            parentColumns = ["id"],
            childColumns = ["company_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["company_id"]), Index(value = ["status"])]
)
data class ClientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "company_id") val companyId: Long,
    val name: String,
    val website: String? = null,
    @ColumnInfo(name = "gst_number") val gstNumber: String? = null,
    @ColumnInfo(name = "pan_number") val panNumber: String? = null,
    val status: String, // Maps to LeadStage.name
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "leads",
    foreignKeys = [
        ForeignKey(
            entity = ClientEntity::class,
            parentColumns = ["id"],
            childColumns = ["client_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["client_id"])]
)
data class LeadEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "client_id") val clientId: Long,
    val source: String,
    @ColumnInfo(name = "estimated_value") val estimatedValue: Double? = null,
    @ColumnInfo(name = "pipeline_stage") val pipelineStage: String, // Maps to LeadStage.name
    @ColumnInfo(name = "lost_reason") val lostReason: String? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)
