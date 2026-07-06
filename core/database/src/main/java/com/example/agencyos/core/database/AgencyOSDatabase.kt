package com.example.agencyos.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.agencyos.core.database.dao.AuditLogDao
import com.example.agencyos.core.database.dao.CompanyDao
import com.example.agencyos.core.database.dao.UserDao
import com.example.agencyos.core.database.dao.ClientDao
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
        DocumentCategoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AgencyOSDatabase : RoomDatabase() {

    abstract fun companyDao(): CompanyDao
    abstract fun userDao(): UserDao
    abstract fun auditLogDao(): AuditLogDao
    abstract fun clientDao(): ClientDao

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
