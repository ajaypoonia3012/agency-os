package com.example.agencyos.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "project_files",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["project_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["task_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("project_id"), Index("task_id")]
)
data class ProjectFileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "project_id") val projectId: Long,
    @ColumnInfo(name = "task_id") val taskId: Long?,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "file_uri") val fileUri: String,
    @ColumnInfo(name = "category") val category: String, // LOGO, DESIGN, SOURCE_CODE, APK, AAB, INVOICE, QUOTATION, RECEIPT, AGREEMENT, CONTRACT, VIDEO, IMAGE, PDF, ZIP, SPREADSHEET, PRESENTATION, OTHER
    @ColumnInfo(name = "file_size") val fileSize: Long,
    @ColumnInfo(name = "uploaded_at") val uploadedAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "is_client_visible") val isClientVisible: Boolean = false
)
