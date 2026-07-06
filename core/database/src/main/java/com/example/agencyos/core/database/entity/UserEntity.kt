package com.example.agencyos.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    foreignKeys = [
        ForeignKey(
            entity = CompanyEntity::class,
            parentColumns = ["id"],
            childColumns = ["company_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["username"], unique = true),
        Index(value = ["company_id"])
    ]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "company_id") val companyId: Long,
    val username: String,
    @ColumnInfo(name = "password_hash") val passwordHash: String,
    val role: String, // SUPER_ADMIN, ADMIN, SALES, ACCOUNTS, PM
    @ColumnInfo(name = "display_name") val displayName: String,
    @ColumnInfo(name = "is_active") val isActive: Boolean = true
)
