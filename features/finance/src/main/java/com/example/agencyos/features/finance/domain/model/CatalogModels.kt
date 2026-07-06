package com.example.agencyos.features.finance.domain.model

data class ServiceCategory(
    val id: Long = 0,
    val name: String,
    val description: String?
)

data class Service(
    val id: Long = 0,
    val categoryId: Long,
    val name: String,
    val description: String?,
    val hsnSac: String?,
    val defaultPrice: Double,
    val defaultTax: Double,
    val unit: String,
    val duration: String?,
    val status: String,
    val defaultNotes: String?,
    val defaultDeliverables: String?,
    val defaultTimeline: String?,
    val imageIcon: String? = null
)

data class Package(
    val id: Long = 0,
    val name: String,
    val description: String?,
    val isActive: Boolean = true,
    val items: List<PackageItem> = emptyList(),
    val pricing: PackagePricing? = null
)

data class PackageItem(
    val id: Long = 0,
    val packageId: Long = 0,
    val serviceId: Long,
    val serviceName: String = "",
    val quantity: Double = 1.0,
    val customRate: Double? = null
)

data class PackagePricing(
    val id: Long = 0,
    val packageId: Long,
    val standardPrice: Double,
    val offerPrice: Double,
    val costPrice: Double,
    val minimumPrice: Double,
    val maxDiscount: Double,
    val validFrom: Long?,
    val validTo: Long?
)
