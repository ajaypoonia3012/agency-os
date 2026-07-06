package com.example.agencyos.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "deliverables",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["project_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["project_id"])]
)
data class DeliverableEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "project_id") val projectId: Long,
    val title: String,
    val url: String?, // GitHub repo link or staging domain URL
    @ColumnInfo(name = "file_uri") val fileUri: String?, // File attachment
    val type: String, // SOURCE_CODE, DESIGN_FILE, DEPLOYED_SITE, DOCUMENT
    val notes: String?
)

@Entity(
    tableName = "automations",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["project_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["project_id"])]
)
data class AutomationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "project_id") val projectId: Long,
    val name: String,
    @ColumnInfo(name = "trigger_type") val triggerType: String, // CRON, EVENT
    @ColumnInfo(name = "trigger_expression") val triggerExpression: String, // Cron string or Event code
    @ColumnInfo(name = "is_active") val isActive: Boolean = true
)
