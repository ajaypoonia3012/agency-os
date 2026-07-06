package com.example.agencyos.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "project_templates",
    indices = [Index("category", unique = true)]
)
data class ProjectTemplateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "category") val category: String // WEBSITE_DEV, SEO, GOOGLE_ADS, META_ADS, PHOTOGRAPHY, VIDEO_PROD, BRANDING, LOGO_DESIGN, CRM, CUSTOM
)

@Entity(
    tableName = "project_template_milestones",
    foreignKeys = [
        ForeignKey(
            entity = ProjectTemplateEntity::class,
            parentColumns = ["id"],
            childColumns = ["template_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("template_id")]
)
data class ProjectTemplateMilestoneEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "template_id") val templateId: Long,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "description") val description: String?
)

@Entity(
    tableName = "project_template_tasks",
    foreignKeys = [
        ForeignKey(
            entity = ProjectTemplateMilestoneEntity::class,
            parentColumns = ["id"],
            childColumns = ["template_milestone_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("template_milestone_id")]
)
data class ProjectTemplateTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "template_milestone_id") val templateMilestoneId: Long,
    @ColumnInfo(name = "title") val title: String,
    @ColumnInfo(name = "description") val description: String?,
    @ColumnInfo(name = "priority") val priority: String // LOW, MEDIUM, HIGH
)

@Entity(
    tableName = "project_template_checklists",
    foreignKeys = [
        ForeignKey(
            entity = ProjectTemplateTaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["template_task_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("template_task_id")]
)
data class ProjectTemplateChecklistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "template_task_id") val templateTaskId: Long,
    @ColumnInfo(name = "item_text") val itemText: String
)
