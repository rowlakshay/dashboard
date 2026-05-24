package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.RoomInstance
import com.example.data.api.GeminiService
import com.example.data.api.SheetsService
import com.example.data.local.ActivityLogEntity
import com.example.data.local.LeadEntity
import com.example.data.repository.CRMRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// User profile representation
data class UserProfile(
    val email: String,
    val name: String,
    val role: String, // "Admin" or "Team Member"
    val avatarUrl: String = ""
)

// Simple structure for notification alert
data class SmartNotification(
    val id: String,
    val title: String,
    val description: String,
    val type: NotificationType, // FOLLOWUP, UNPAID, PERFORMANCE, HOT_LEAD
    val leadId: Int? = null
)

enum class NotificationType {
    FOLLOWUP, UNPAID, PERFORMANCE, HOT_LEAD
}

class CRMViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CRMRepository
    
    // Core database flows
    val allLeads: Flow<List<LeadEntity>>
    val allActivityLogs: Flow<List<ActivityLogEntity>>

    // Search and filters State
    val searchQuery = MutableStateFlow("")
    val filterPackage = MutableStateFlow("All") // All, Starter, Growth, Enterprise
    val filterDemoStatus = MutableStateFlow("All") // All, Done, Scheduled, Pending, Not Interested
    val filterLeadStatus = MutableStateFlow("All") // All, Hot, Warm, Cold, Closed, Lost
    val filterPaymentStatus = MutableStateFlow("All") // All, Paid, Unpaid, Pending

    // Sync & loading states
    val isSyncing = MutableStateFlow(false)
    val isAIAnalyzing = MutableStateFlow(false)
    val aiInsights = MutableStateFlow("")
    val syncErrorMessage = MutableStateFlow<String?>(null)

    // User authentication
    val currentUser = MutableStateFlow<UserProfile?>(
        UserProfile(
            email = "rowlakshay@gmail.com",
            name = "Lakshay Row",
            role = "Admin"
        )
    )

    // Custom configuration parameters
    val googleSheetId = MutableStateFlow("DEMO_SHEET_ID")
    val googleSheetApiKey = MutableStateFlow("DEMO_API_KEY")
    val monthlyTargetRev = MutableStateFlow(10000.0)

    init {
        val database = RoomInstance.getDatabase(application)
        repository = CRMRepository(database.crmDao())
        allLeads = repository.allLeads
        allActivityLogs = repository.allActivityLogs

        // Pre-populate with mock data if room database is entirely empty
        viewModelScope.launch {
            allLeads.first().let { leads ->
                if (leads.isEmpty()) {
                    val defaultLeads = SheetsService.generateSimulatedMessyLeads()
                    repository.insertLeads(defaultLeads)
                    repository.insertActivityLog(
                        ActivityLogEntity(
                            leadName = "System",
                            action = "Initialized Database",
                            details = "Database auto-loaded with 10 simulated initial leads from Google Sheets schema.",
                            operator = "System Coordinator"
                        )
                    )
                }
            }
        }
    }

    // Dynamic filtered leads
    val filteredLeads: StateFlow<List<LeadEntity>> = combine(
        allLeads,
        searchQuery,
        filterPackage,
        filterDemoStatus,
        filterLeadStatus
    ) { leads, query, pkg, demo, lead ->
        leads.filter { item ->
            val matchesQuery = query.isBlank() || 
                    item.businessName.contains(query, ignoreCase = true) || 
                    item.mobileNumber.contains(query, ignoreCase = true) ||
                    item.notes.contains(query, ignoreCase = true)

            val matchesPkg = pkg == "All" || item.packageName == pkg
            val matchesDemo = demo == "All" || item.demoStatus == demo
            val matchesLead = lead == "All" || item.leadStatus == lead

            matchesQuery && matchesPkg && matchesDemo && matchesLead
        }
    }.combine(filterPaymentStatus) { filteredList, payment ->
        if (payment == "All") filteredList
        else filteredList.filter { it.paymentStatus == payment }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // List of calculated dynamic smart notification warnings
    val smartNotifications: StateFlow<List<SmartNotification>> = allLeads.map { leads ->
        val list = mutableListOf<SmartNotification>()
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        // 1. Follow-up notifications
        val followUpsDue = leads.filter { it.followUpDate == todayStr && it.leadStatus != "Closed" && it.leadStatus != "Lost" }
        followUpsDue.forEach {
            list.add(
                SmartNotification(
                    id = "followup_${it.id}",
                    title = "Follow-up Scheduled Today",
                    description = "Reach out to index ${it.businessName} (${it.mobileNumber}) to continue package talks.",
                    type = NotificationType.FOLLOWUP,
                    leadId = it.id
                )
            )
        }

        // 2. High Pending Payments
        val heavyPending = leads.filter { it.pendingPayment > 1500.0 && it.paymentStatus == "Pending" }
        heavyPending.forEach {
            list.add(
                SmartNotification(
                    id = "unpaid_${it.id}",
                    title = "Outstanding Balance: $${it.pendingPayment}",
                    description = "${it.businessName} has an unpaid pending balance on ${it.packageName} package.",
                    type = NotificationType.UNPAID,
                    leadId = it.id
                )
            )
        }

        // 3. Hot Leads waiting
        val hotLeads = leads.filter { it.leadStatus == "Hot" && it.demoStatus == "Done" && it.paymentStatus == "Unpaid" }
        hotLeads.forEach {
            list.add(
                SmartNotification(
                    id = "hot_${it.id}",
                    title = "Hot Deal Closing Opportunity",
                    description = "${it.businessName} completed demo and is marked HOT. Urge demo closer script.",
                    type = NotificationType.HOT_LEAD,
                    leadId = it.id
                )
            )
        }

        // 4. Performance Alerts
        val totalRevenue = leads.sumOf { it.revenue }
        val pct = (totalRevenue / monthlyTargetRev.value * 100).toInt()
        if (pct < 100) {
            list.add(
                SmartNotification(
                    id = "target_alert",
                    title = "Revenue Progress: $pct%",
                    description = "Current revenue is $${totalRevenue.toInt()} out of monthly SMM targets.",
                    type = NotificationType.PERFORMANCE
                )
            )
        }

        list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Core Operations ---

    fun login(email: String, name: String, role: String) {
        viewModelScope.launch {
            currentUser.value = UserProfile(email, name, role)
            repository.insertActivityLog(
                ActivityLogEntity(
                    leadName = "Session",
                    action = "User Login",
                    details = "$name logged in successfully as $role.",
                    operator = name
                )
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            val name = currentUser.value?.name ?: "User"
            repository.insertActivityLog(
                ActivityLogEntity(
                    leadName = "Session",
                    action = "User Logout",
                    details = "$name logged out.",
                    operator = name
                )
            )
            currentUser.value = null
        }
    }

    fun syncGoogleSheets() {
        viewModelScope.launch {
            isSyncing.value = true
            syncErrorMessage.value = null
            try {
                val operator = currentUser.value?.name ?: "Admin Sync"
                val rawLeads = withContext(Dispatchers.IO) {
                    SheetsService.fetchAndParseLeads(
                        spreadsheetId = googleSheetId.value,
                        apiKey = googleSheetApiKey.value
                    )
                }

                if (rawLeads.isNotEmpty()) {
                    withContext(Dispatchers.IO) {
                        repository.clearLeads()
                        repository.insertLeads(rawLeads)
                    }
                    repository.insertActivityLog(
                        ActivityLogEntity(
                            leadName = "Google Sheets",
                            action = "Sync Successful",
                            details = "Fetched spreadsheet data dynamically. Sanitized formulas, fixed #VALUE! entries, and auto-imported ${rawLeads.size} leads.",
                            operator = operator
                        )
                    )
                } else {
                    syncErrorMessage.value = "Zero leads parsed from sheet range. Check header naming."
                }
            } catch (e: Exception) {
                syncErrorMessage.value = e.localizedMessage ?: "Network Sync Failure"
            } finally {
                isSyncing.value = false
            }
        }
    }

    fun addLead(
        name: String,
        mobile: String,
        packageName: String,
        demoStatus: String,
        leadStatus: String,
        paymentStatus: String,
        revenue: Double,
        pendingPayment: Double,
        notes: String,
        followUpDate: String,
        demoSource: String
    ) {
        viewModelScope.launch {
            val lead = LeadEntity(
                businessName = name,
                mobileNumber = SheetsService.sanitizeMobile(mobile),
                packageName = packageName,
                demoStatus = demoStatus,
                leadStatus = leadStatus,
                paymentStatus = paymentStatus,
                revenue = revenue,
                pendingPayment = pendingPayment,
                notes = notes,
                followUpDate = followUpDate,
                teamMember = currentUser.value?.name ?: "Unassigned",
                demoSource = demoSource
            )
            val operator = currentUser.value?.name ?: "Operator"
            val id = repository.insertLead(lead)
            repository.insertActivityLog(
                ActivityLogEntity(
                    leadId = id.toInt(),
                    leadName = name,
                    action = "Created Lead",
                    details = "Manually created new CRM lead with status: $leadStatus and package: $packageName.",
                    operator = operator
                )
            )
        }
    }

    fun updateLead(lead: LeadEntity) {
        viewModelScope.launch {
            repository.updateLead(lead)
            val operator = currentUser.value?.name ?: "Operator"
            repository.insertActivityLog(
                ActivityLogEntity(
                    leadId = lead.id,
                    leadName = lead.businessName,
                    action = "Updated Lead",
                    details = "Field values edited. Demo: ${lead.demoStatus}, Lead Status: ${lead.leadStatus}, Payment: ${lead.paymentStatus}.",
                    operator = operator
                )
            )
        }
    }

    fun deleteLead(lead: LeadEntity) {
        viewModelScope.launch {
            repository.deleteLead(lead)
            val operator = currentUser.value?.name ?: "Operator"
            repository.insertActivityLog(
                ActivityLogEntity(
                    leadId = lead.id,
                    leadName = lead.businessName,
                    action = "Deleted Lead",
                    details = "Permanently deleted lead profile.",
                    operator = operator
                )
            )
        }
    }

    fun generateAIReport() {
        viewModelScope.launch {
            isAIAnalyzing.value = true
            try {
                // Get current filtered list
                val list = filteredLeads.value
                val report = withContext(Dispatchers.IO) {
                    GeminiService.analyzeLeads(list)
                }
                aiInsights.value = report
                
                val operator = currentUser.value?.name ?: "Operator"
                repository.insertActivityLog(
                    ActivityLogEntity(
                        leadName = "Gemini AI",
                        action = "Analysis Generated",
                        details = "Compiled smart sales likelihood predictions and pipeline suggestions.",
                        operator = operator
                    )
                )
            } catch (e: Exception) {
                aiInsights.value = "Failed to compile AI insights: ${e.localizedMessage}"
            } finally {
                isAIAnalyzing.value = false
            }
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearLeads()
            repository.clearActivityLogs()
            repository.insertActivityLog(
                ActivityLogEntity(
                    leadName = "System",
                    action = "Cleared Database",
                    details = "Admin wiped all databases record. Offline cache is cleared.",
                    operator = currentUser.value?.name ?: "Admin"
                )
            )
        }
    }
}
