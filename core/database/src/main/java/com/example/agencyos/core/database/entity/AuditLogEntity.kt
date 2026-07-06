package com.example.agencyos.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "user_id") val userId: Long?,
    @ColumnInfo(name = "username") val username: String?,
    val action: String, // e.g. "CREATE_INVOICE", "VIEW_CREDENTIALS", etc.
    val details: String,
    val timestamp: Long = System.currentTimeMillis()
)
