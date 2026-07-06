package com.example.agencyos.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "credentials",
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
data class CredentialEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "project_id") val projectId: Long,
    val label: String, // e.g. "Shopify Staging Admin"
    @ColumnInfo(name = "encrypted_username") val encryptedUsername: String,
    @ColumnInfo(name = "encrypted_password") val encryptedPassword: String,
    @ColumnInfo(name = "encrypted_notes") val encryptedNotes: String? = null,
    val category: String, // HOSTING, REGISTRAR, CMS, SOCIAL, CUSTOM
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
)
