package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "leads")
data class LeadEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val businessName: String,
    val mobileNumber: String,
    val packageName: String, // Starter, Growth, Enterprise
    val demoStatus: String,    // Done, Scheduled, Pending, Not Interested
    val leadStatus: String,    // Hot, Warm, Cold, Closed, Lost
    val paymentStatus: String, // Paid, Unpaid, Pending
    val revenue: Double,
    val pendingPayment: Double,
    val notes: String,
    val followUpDate: String,  // YYYY-MM-DD
    val teamMember: String,    // Lakshay Row, Admin, Rajeev Kumar
    val demoSource: String,    // Instagram, Facebook, LinkedIn, Referral, Cold Call
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
