package com.example.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [LeadEntity::class, ActivityLogEntity::class], version = 1, exportSchema = false)
abstract class CRMDatabase : RoomDatabase() {
    abstract fun crmDao(): CRMDao
}
