package com.example.agencyos.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "custom_fields")
data class CustomFieldEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "field_name") val fieldName: String,
    @ColumnInfo(name = "field_type") val fieldType: String, // TEXT, NUMBER, BOOLEAN, DATE
    @ColumnInfo(name = "is_required") val isRequired: Boolean = false
)

@Entity(
    tableName = "custom_field_values",
    foreignKeys = [
        ForeignKey(
            entity = ClientEntity::class,
            parentColumns = ["id"],
            childColumns = ["client_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = CustomFieldEntity::class,
            parentColumns = ["id"],
            childColumns = ["field_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["client_id"]), Index(value = ["field_id"])]
)
data class CustomFieldValueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "client_id") val clientId: Long,
    @ColumnInfo(name = "field_id") val fieldId: Long,
    @ColumnInfo(name = "field_value") val fieldValue: String
)
