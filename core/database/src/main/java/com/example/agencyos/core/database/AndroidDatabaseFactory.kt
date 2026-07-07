package com.example.agencyos.core.database

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidDatabaseFactory @Inject constructor(
    @ApplicationContext private val context: Context
) : PlatformDatabaseFactory {

    override fun createDatabase(): AgencyOSDatabase {
        return AgencyOSDatabase.getDatabase(context)
    }
}
