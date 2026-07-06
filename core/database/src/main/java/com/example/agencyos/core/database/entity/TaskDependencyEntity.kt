package com.example.agencyos.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "task_dependencies",
    primaryKeys = ["predecessor_task_id", "successor_task_id"],
    foreignKeys = [
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["predecessor_task_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["successor_task_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("predecessor_task_id"),
        Index("successor_task_id")
    ]
)
data class TaskDependencyEntity(
    @ColumnInfo(name = "predecessor_task_id") val predecessorTaskId: Long,
    @ColumnInfo(name = "successor_task_id") val successorTaskId: Long
)
