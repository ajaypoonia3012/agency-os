package com.example.agencyos.core.database

interface PlatformDatabaseFactory {
    fun createDatabase(): AgencyOSDatabase
}
