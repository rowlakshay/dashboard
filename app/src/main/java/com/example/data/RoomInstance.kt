package com.example.data

import android.content.Context
import androidx.room.Room
import com.example.data.local.CRMDatabase

object RoomInstance {
    @Volatile
    private var INSTANCE: CRMDatabase? = null

    fun getDatabase(context: Context): CRMDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                CRMDatabase::class.java,
                "smm_crm_database"
            )
            .fallbackToDestructiveMigration()
            .build()
            INSTANCE = instance
            instance
        }
    }
}
