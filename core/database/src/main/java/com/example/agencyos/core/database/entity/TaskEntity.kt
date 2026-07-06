package com.example.agencyos.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["project_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["project_id"]), Index(value = ["status"])]
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "project_id") val projectId: Long,
    @ColumnInfo(name = "milestone_id") val milestoneId: Long? = null,
    val title: String,
    val description: String?,
    val status: String, // TODO, IN_PROGRESS, REVIEW, DONE
    val priority: String, // LOW, MEDIUM, HIGH
    @ColumnInfo(name = "due_date") val dueDate: Long? = null,
    @ColumnInfo(name = "estimated_hours") val estimatedHours: Double = 0.0,
    @ColumnInfo(name = "actual_hours") val actualHours: Double = 0.0,
    @ColumnInfo(name = "is_timer_running") val isTimerRunning: Boolean = false,
    @ColumnInfo(name = "timer_started_at") val timerStartedAt: Long? = null,
    @ColumnInfo(name = "billable_hours") val billableHours: Double = 0.0,
    @ColumnInfo(name = "non_billable_hours") val nonBillableHours: Double = 0.0,
    @ColumnInfo(name = "started_at") val startedAt: Long? = null,
    @ColumnInfo(name = "stopped_at") val stoppedAt: Long? = null,
    @ColumnInfo(name = "completed_at") val completedAt: Long? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
)
