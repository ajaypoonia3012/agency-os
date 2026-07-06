package com.example.agencyos.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "service_categories",
    indices = [Index(value = ["name"], unique = true)]
)
data class ServiceCategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String?
)

@Entity(
    tableName = "services",
    foreignKeys = [
        ForeignKey(
            entity = ServiceCategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["category_id"])]
)
data class ServiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "category_id") val categoryId: Long,
    val name: String,
    val description: String?,
    @ColumnInfo(name = "hsn_sac") val hsnSac: String?,
    @ColumnInfo(name = "default_price") val defaultPrice: Double = 0.0,
    @ColumnInfo(name = "default_tax") val defaultTax: Double = 0.0, // Percentage, e.g., 18.0
    val unit: String = "Qty", // Qty, Hours, Months, Pages
    val duration: String?, // Default delivery duration, e.g., "7 days", "1 month"
    val status: String = "ACTIVE", // ACTIVE, INACTIVE, ARCHIVED
    @ColumnInfo(name = "default_notes") val defaultNotes: String?,
    @ColumnInfo(name = "default_deliverables") val defaultDeliverables: String?,
    @ColumnInfo(name = "default_timeline") val defaultTimeline: String?,
    @ColumnInfo(name = "image_icon") val imageIcon: String? = null
)

@Entity(tableName = "packages")
data class PackageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String?,
    @ColumnInfo(name = "is_active") val isActive: Boolean = true
)

@Entity(
    tableName = "package_items",
    foreignKeys = [
        ForeignKey(
            entity = PackageEntity::class,
            parentColumns = ["id"],
            childColumns = ["package_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ServiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["service_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["package_id"]), Index(value = ["service_id"])]
)
data class PackageItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "package_id") val packageId: Long,
    @ColumnInfo(name = "service_id") val serviceId: Long,
    val quantity: Double = 1.0,
    @ColumnInfo(name = "custom_rate") val customRate: Double? = null
)

@Entity(
    tableName = "package_pricings",
    foreignKeys = [
        ForeignKey(
            entity = PackageEntity::class,
            parentColumns = ["id"],
            childColumns = ["package_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["package_id"])]
)
data class PackagePricingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "package_id") val packageId: Long,
    @ColumnInfo(name = "standard_price") val standardPrice: Double = 0.0,
    @ColumnInfo(name = "offer_price") val offerPrice: Double = 0.0,
    @ColumnInfo(name = "cost_price") val costPrice: Double = 0.0,
    @ColumnInfo(name = "minimum_price") val minimumPrice: Double = 0.0,
    @ColumnInfo(name = "max_discount") val maxDiscount: Double = 0.0,
    @ColumnInfo(name = "valid_from") val validFrom: Long? = null,
    @ColumnInfo(name = "valid_to") val validTo: Long? = null
)

@Entity(
    tableName = "package_discounts",
    foreignKeys = [
        ForeignKey(
            entity = PackageEntity::class,
            parentColumns = ["id"],
            childColumns = ["package_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["package_id"])]
)
data class PackageDiscountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "package_id") val packageId: Long,
    @ColumnInfo(name = "discount_type") val discountType: String, // FLAT, PERCENTAGE
    val value: Double = 0.0,
    @ColumnInfo(name = "valid_from") val validFrom: Long? = null,
    @ColumnInfo(name = "valid_to") val validTo: Long? = null
)

@Entity(tableName = "package_templates")
data class PackageTemplateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String?,
    val category: String
)

@Entity(
    tableName = "package_versions",
    foreignKeys = [
        ForeignKey(
            entity = PackageEntity::class,
            parentColumns = ["id"],
            childColumns = ["package_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["package_id"])]
)
data class PackageVersionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "package_id") val packageId: Long,
    @ColumnInfo(name = "version_code") val versionCode: Int = 1,
    val notes: String?,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)
