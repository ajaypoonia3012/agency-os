package com.example.agencyos.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.agencyos.core.database.dao.AuditLogDao
import com.example.agencyos.core.database.dao.CompanyDao
import com.example.agencyos.core.database.dao.UserDao
import com.example.agencyos.core.database.entity.AuditLogEntity
import com.example.agencyos.core.database.entity.CompanyEntity
import com.example.agencyos.core.database.entity.UserEntity

@Database(
    entities = [
        CompanyEntity::class,
        UserEntity::class,
        AuditLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AgencyOSDatabase : RoomDatabase() {

    abstract fun companyDao(): CompanyDao
    abstract fun userDao(): UserDao
    abstract fun auditLogDao(): AuditLogDao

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
