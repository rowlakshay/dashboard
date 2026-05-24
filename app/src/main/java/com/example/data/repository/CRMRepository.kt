package com.example.data.repository

import com.example.data.local.CRMDao
import com.example.data.local.LeadEntity
import com.example.data.local.ActivityLogEntity
import kotlinx.coroutines.flow.Flow

class CRMRepository(private val crmDao: CRMDao) {

    val allLeads: Flow<List<LeadEntity>> = crmDao.getAllLeads()
    val allActivityLogs: Flow<List<ActivityLogEntity>> = crmDao.getAllActivityLogs()

    suspend fun getLeadById(id: Int): LeadEntity? {
        return crmDao.getLeadById(id)
    }

    suspend fun insertLead(lead: LeadEntity): Long {
        return crmDao.insertLead(lead)
    }

    suspend fun insertLeads(leads: List<LeadEntity>) {
        crmDao.insertLeads(leads)
    }

    suspend fun updateLead(lead: LeadEntity) {
        crmDao.updateLead(lead)
    }

    suspend fun deleteLead(lead: LeadEntity) {
        crmDao.deleteLead(lead)
    }

    suspend fun deleteLeadById(id: Int) {
        crmDao.deleteLeadById(id)
    }

    suspend fun clearLeads() {
        crmDao.clearLeads()
    }

    suspend fun insertActivityLog(log: ActivityLogEntity): Long {
        return crmDao.insertActivityLog(log)
    }

    suspend fun clearActivityLogs() {
        crmDao.clearActivityLogs()
    }
}
