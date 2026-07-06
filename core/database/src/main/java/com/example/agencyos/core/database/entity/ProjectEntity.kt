package com.example.agencyos.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "projects",
    foreignKeys = [
        ForeignKey(
            entity = ClientEntity::class,
            parentColumns = ["id"],
            childColumns = ["client_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["client_id"]), Index(value = ["status"])]
)
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "client_id") val clientId: Long,
    val name: String,
    val description: String?,
    val status: String, // PLANNING, ACTIVE, COMPLETED, ON_HOLD, CANCELLED
    val budget: Double = 0.0,
    @ColumnInfo(name = "estimated_cost") val estimatedCost: Double = 0.0,
    @ColumnInfo(name = "actual_cost") val actualCost: Double = 0.0,
    @ColumnInfo(name = "estimated_revenue") val estimatedRevenue: Double = 0.0,
    @ColumnInfo(name = "actual_revenue") val actualRevenue: Double = 0.0,
    val profit: Double = 0.0,
    val margin: Double = 0.0,
    val currency: String = "INR",
    @ColumnInfo(name = "tax_rate") val taxRate: Double = 0.0,
    val discount: Double = 0.0,
    @ColumnInfo(name = "budget_remaining") val budgetRemaining: Double = 0.0,
    @ColumnInfo(name = "is_recurring") val isRecurring: Boolean = false,
    @ColumnInfo(name = "recurrence_interval") val recurrenceInterval: String? = null,
    @ColumnInfo(name = "recurrence_end_date") val recurrenceEndDate: Long? = null,
    @ColumnInfo(name = "last_recurred_at") val lastRecurredAt: Long? = null,
    @ColumnInfo(name = "start_date") val startDate: Long? = null,
    @ColumnInfo(name = "end_date") val endDate: Long? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
)
