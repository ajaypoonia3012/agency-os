package com.example.agencyos.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "hosting_configs",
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
data class HostingConfigEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "project_id") val projectId: Long,
    @ColumnInfo(name = "provider_name") val providerName: String,
    @ColumnInfo(name = "ip_address") val ipAddress: String?,
    @ColumnInfo(name = "control_panel_url") val controlPanelUrl: String?,
    @ColumnInfo(name = "renewal_date") val renewalDate: Long?,
    @ColumnInfo(name = "monthly_cost") val monthlyCost: Double = 0.0
)

@Entity(
    tableName = "domains",
    foreignKeys = [
        ForeignKey(
            entity = ClientEntity::class,
            parentColumns = ["id"],
            childColumns = ["client_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["client_id"])]
)
data class DomainEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "client_id") val clientId: Long,
    @ColumnInfo(name = "domain_name") val domainName: String,
    @ColumnInfo(name = "registrar_name") val registrarName: String?,
    @ColumnInfo(name = "expiry_date") val expiryDate: Long?,
    @ColumnInfo(name = "auto_renew_enabled") val autoRenewEnabled: Boolean = false,
    @ColumnInfo(name = "ssl_status") val sslStatus: String? = null
)
