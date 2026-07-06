package com.example.agencyos.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "event_logs")
data class EventLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "client_id") val clientId: Long,
    @ColumnInfo(name = "project_id") val projectId: Long?,
    @ColumnInfo(name = "event_type") val eventType: String,
    val payload: String,
    val timestamp: Long = System.currentTimeMillis()
)
