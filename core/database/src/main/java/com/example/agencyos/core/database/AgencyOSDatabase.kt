package com.example.agencyos.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.agencyos.core.database.dao.AuditLogDao
import com.example.agencyos.core.database.dao.CompanyDao
import com.example.agencyos.core.database.dao.UserDao
import com.example.agencyos.core.database.dao.ClientDao
import com.example.agencyos.core.database.dao.ProjectDao
import com.example.agencyos.core.database.entity.AuditLogEntity
import com.example.agencyos.core.database.entity.CompanyEntity
import com.example.agencyos.core.database.entity.UserEntity
import com.example.agencyos.core.database.entity.ClientEntity
import com.example.agencyos.core.database.entity.LeadEntity
import com.example.agencyos.core.database.entity.ClientContactEntity
import com.example.agencyos.core.database.entity.ActivityEntity
import com.example.agencyos.core.database.entity.TagEntity
import com.example.agencyos.core.database.entity.ClientTagCrossRef
import com.example.agencyos.core.database.entity.CustomFieldEntity
import com.example.agencyos.core.database.entity.CustomFieldValueEntity
import com.example.agencyos.core.database.entity.FollowUpEntity
import com.example.agencyos.core.database.entity.DocumentCategoryEntity
import com.example.agencyos.core.database.entity.ProjectEntity
import com.example.agencyos.core.database.entity.MilestoneEntity
import com.example.agencyos.core.database.entity.TaskEntity
import com.example.agencyos.core.database.entity.CredentialEntity
import com.example.agencyos.core.database.entity.HostingConfigEntity
import com.example.agencyos.core.database.entity.DomainEntity
import com.example.agencyos.core.database.entity.DeliverableEntity
import com.example.agencyos.core.database.entity.AutomationEntity
import com.example.agencyos.core.database.entity.EventLogEntity
import com.example.agencyos.core.database.entity.ProjectTemplateEntity
import com.example.agencyos.core.database.entity.ProjectTemplateMilestoneEntity
import com.example.agencyos.core.database.entity.ProjectTemplateTaskEntity
import com.example.agencyos.core.database.entity.ProjectTemplateChecklistEntity
import com.example.agencyos.core.database.entity.TimeLogEntity
import com.example.agencyos.core.database.entity.ProjectFileEntity
import com.example.agencyos.core.database.entity.TaskDependencyEntity
import com.example.agencyos.core.database.entity.WorkflowRuleEntity
import com.example.agencyos.core.database.entity.CredentialTypeEntity

@Database(
    entities = [
        CompanyEntity::class,
        UserEntity::class,
        AuditLogEntity::class,
        ClientEntity::class,
        LeadEntity::class,
        ClientContactEntity::class,
        ActivityEntity::class,
        TagEntity::class,
        ClientTagCrossRef::class,
        CustomFieldEntity::class,
        CustomFieldValueEntity::class,
        FollowUpEntity::class,
        DocumentCategoryEntity::class,
        ProjectEntity::class,
        MilestoneEntity::class,
        TaskEntity::class,
        CredentialEntity::class,
        HostingConfigEntity::class,
        DomainEntity::class,
        DeliverableEntity::class,
        AutomationEntity::class,
        EventLogEntity::class,
        ProjectTemplateEntity::class,
        ProjectTemplateMilestoneEntity::class,
        ProjectTemplateTaskEntity::class,
        ProjectTemplateChecklistEntity::class,
        TimeLogEntity::class,
        ProjectFileEntity::class,
        TaskDependencyEntity::class,
        WorkflowRuleEntity::class,
        CredentialTypeEntity::class,
        
        // Finance Entities
        com.example.agencyos.core.database.entity.QuotationEntity::class,
        com.example.agencyos.core.database.entity.QuotationItemEntity::class,
        com.example.agencyos.core.database.entity.InvoiceEntity::class,
        com.example.agencyos.core.database.entity.InvoiceItemEntity::class,
        com.example.agencyos.core.database.entity.PaymentEntity::class,
        com.example.agencyos.core.database.entity.PaymentAllocationEntity::class,
        com.example.agencyos.core.database.entity.ReceiptEntity::class,
        com.example.agencyos.core.database.entity.EstimateEntity::class,
        com.example.agencyos.core.database.entity.CreditNoteEntity::class,
        com.example.agencyos.core.database.entity.RecurringInvoiceEntity::class,
        com.example.agencyos.core.database.entity.ReminderEntity::class,
        com.example.agencyos.core.database.entity.DocumentSequenceEntity::class,
        com.example.agencyos.core.database.entity.FinancialTransactionEntity::class,
        com.example.agencyos.core.database.entity.RefundEntity::class,
        com.example.agencyos.core.database.entity.CurrencyEntity::class,

        // Catalog Entities
        com.example.agencyos.core.database.entity.ServiceCategoryEntity::class,
        com.example.agencyos.core.database.entity.ServiceEntity::class,
        com.example.agencyos.core.database.entity.PackageEntity::class,
        com.example.agencyos.core.database.entity.PackageItemEntity::class,
        com.example.agencyos.core.database.entity.PackagePricingEntity::class,
        com.example.agencyos.core.database.entity.PackageDiscountEntity::class,
        com.example.agencyos.core.database.entity.PackageTemplateEntity::class,
        com.example.agencyos.core.database.entity.PackageVersionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AgencyOSDatabase : RoomDatabase() {

    abstract fun companyDao(): CompanyDao
    abstract fun userDao(): UserDao
    abstract fun auditLogDao(): AuditLogDao
    abstract fun clientDao(): ClientDao
    abstract fun projectDao(): ProjectDao
    abstract fun financeDao(): com.example.agencyos.core.database.dao.FinanceDao
    abstract fun catalogDao(): com.example.agencyos.core.database.dao.CatalogDao

    companion object {
        private const val DATABASE_NAME = "agency_os_db"

        @Volatile
        private var INSTANCE: AgencyOSDatabase? = null

        fun getDatabase(context: Context): AgencyOSDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AgencyOSDatabase::class.java,
                    DATABASE_NAME
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
