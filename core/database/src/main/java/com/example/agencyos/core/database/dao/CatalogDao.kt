package com.example.agencyos.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.agencyos.core.database.entity.ServiceCategoryEntity
import com.example.agencyos.core.database.entity.ServiceEntity
import com.example.agencyos.core.database.entity.PackageEntity
import com.example.agencyos.core.database.entity.PackageItemEntity
import com.example.agencyos.core.database.entity.PackagePricingEntity
import com.example.agencyos.core.database.entity.PackageDiscountEntity
import com.example.agencyos.core.database.entity.PackageTemplateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CatalogDao {

    // --- Service Categories ---
    @Query("SELECT * FROM service_categories ORDER BY name ASC")
    fun getCategoriesFlow(): Flow<List<ServiceCategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: ServiceCategoryEntity): Long

    // --- Services ---
    @Query("SELECT * FROM services WHERE category_id = :categoryId ORDER BY name ASC")
    fun getServicesByCategoryFlow(categoryId: Long): Flow<List<ServiceEntity>>

    @Query("SELECT * FROM services ORDER BY name ASC")
    fun getAllServicesFlow(): Flow<List<ServiceEntity>>

    @Query("SELECT * FROM services WHERE id = :id")
    suspend fun getServiceById(id: Long): ServiceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertService(service: ServiceEntity): Long

    @Update
    suspend fun updateService(service: ServiceEntity)

    @Delete
    suspend fun deleteService(service: ServiceEntity)

    // --- Packages ---
    @Query("SELECT * FROM packages ORDER BY name ASC")
    fun getPackagesFlow(): Flow<List<PackageEntity>>

    @Query("SELECT * FROM packages WHERE id = :id")
    suspend fun getPackageById(id: Long): PackageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPackage(pkg: PackageEntity): Long

    @Update
    suspend fun updatePackage(pkg: PackageEntity)

    // --- Package Items ---
    @Query("SELECT * FROM package_items WHERE package_id = :packageId")
    suspend fun getPackageItems(packageId: Long): List<PackageItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPackageItems(items: List<PackageItemEntity>)

    @Query("DELETE FROM package_items WHERE package_id = :packageId")
    suspend fun deletePackageItems(packageId: Long)

    // --- Package Pricing ---
    @Query("SELECT * FROM package_pricings WHERE package_id = :packageId")
    suspend fun getPackagePricing(packageId: Long): PackagePricingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPackagePricing(pricing: PackagePricingEntity): Long

    // --- Package Templates ---
    @Query("SELECT * FROM package_templates ORDER BY name ASC")
    fun getPackageTemplatesFlow(): Flow<List<PackageTemplateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPackageTemplate(template: PackageTemplateEntity): Long
}
