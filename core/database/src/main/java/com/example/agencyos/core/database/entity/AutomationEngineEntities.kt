package com.example.agencyos.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "workflow_rules",
    indices = [Index("is_active")]
)
data class WorkflowRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "trigger_type") val triggerType: String, // INVOICE_PAID, HOSTING_EXPIRING, PROJECT_COMPLETED, PAYMENT_OVERDUE
    @ColumnInfo(name = "condition_expression") val conditionExpression: String?, // e.g. "project.budget > 1000"
    @ColumnInfo(name = "action_type") val actionType: String, // ACTIVATE_PROJECT, EMAIL_REMINDER, SYSTEM_NOTIFICATION, GENERATE_COMPLETION_CERTIFICATE
    @ColumnInfo(name = "action_payload") val actionPayload: String?, // JSON parameters
    @ColumnInfo(name = "is_active") val isActive: Boolean = true
)
