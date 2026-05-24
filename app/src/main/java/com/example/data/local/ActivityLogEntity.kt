package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val leadId: Int = 0,
    val leadName: String,
    val action: String, // Created, Updated, Payment Paid, etc.
    val details: String,
    val timestamp: Long = System.currentTimeMillis(),
    val operator: String
)
