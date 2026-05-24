package com.example.data.api

import com.example.data.local.LeadEntity
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class SheetsResponse(
    val range: String? = null,
    val majorDimension: String? = null,
    val values: List<List<String>>? = null
)

interface GoogleSheetsApi {
    @GET("v4/spreadsheets/{spreadsheetId}/values/{range}")
    suspend fun getSpreadsheetValues(
        @Path("spreadsheetId") spreadsheetId: String,
        @Path("range") range: String,
        @Query("key") apiKey: String
    ): SheetsResponse
}

object SheetsService {
    private const val BASE_URL = "https://sheets.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val api: GoogleSheetsApi = retrofit.create(GoogleSheetsApi::class.java)

    /**
     * Parse dirty financial strings (e.g. "$1,500.50", "Pending", "#VALUE!", "") into safe Double.
     */
    fun sanitizeFinancial(value: String?): Double {
        if (value == null) return 0.0
        val trimmed = value.trim()
        if (trimmed.isEmpty() || trimmed.contains("#") || trimmed.contains("VALUE") || trimmed.any { it.isLetter() }) {
            // Check if there is a number embedded inside like "Pending ($500)" or similar, or just return 0.0
            val onlyDigits = trimmed.replace(Regex("[^0-9.]"), "")
            return onlyDigits.toDoubleOrNull() ?: 0.0
        }
        val clean = trimmed.replace("[$,\\s]".toRegex(), "")
        return clean.toDoubleOrNull() ?: 0.0
    }

    /**
     * Sanitizes mobile numbers to look uniform.
     */
    fun sanitizeMobile(phone: String?): String {
        if (phone == null) return ""
        return phone.trim().replace("[-()\\s]".toRegex(), "")
    }

    /**
     * Fetches details from actual Google Sheets API or falls back to simulation with messy spreadsheet entries.
     */
    suspend fun fetchAndParseLeads(
        spreadsheetId: String,
        apiKey: String,
        range: String = "Sheet1!A2:L100"
    ): List<LeadEntity> {
        // If credentials are empty or default placeholders, compile simulated results
        if (spreadsheetId.isBlank() || apiKey.isBlank() || spreadsheetId == "DEMO_SHEET_ID" || apiKey == "DEMO_API_KEY") {
            return generateSimulatedMessyLeads()
        }

        return try {
            val response = api.getSpreadsheetValues(spreadsheetId, range, apiKey)
            val rows = response.values ?: return emptyList()
            
            rows.mapNotNull { row ->
                if (row.isEmpty() || row[0].isBlank()) return@mapNotNull null
                
                // Fields map with safety index bounds checks
                val businessName = row.getOrNull(0) ?: "Unknown Lead"
                val mobileNumber = sanitizeMobile(row.getOrNull(1))
                val packageName = row.getOrNull(2) ?: "Starter"
                val demoStatus = row.getOrNull(3) ?: "Pending"
                val leadStatus = row.getOrNull(4) ?: "Warm"
                val paymentStatus = row.getOrNull(5) ?: "Unpaid"
                val revenue = sanitizeFinancial(row.getOrNull(6))
                val pendingPayment = sanitizeFinancial(row.getOrNull(7))
                val notes = row.getOrNull(8) ?: ""
                val followUpDate = row.getOrNull(9) ?: "2026-05-30"
                val teamMember = row.getOrNull(10) ?: "Unassigned"
                val demoSource = row.getOrNull(11) ?: "Direct"

                LeadEntity(
                    businessName = businessName,
                    mobileNumber = mobileNumber,
                    packageName = packageName,
                    demoStatus = demoStatus,
                    leadStatus = leadStatus,
                    paymentStatus = paymentStatus,
                    revenue = revenue,
                    pendingPayment = pendingPayment,
                    notes = notes,
                    followUpDate = followUpDate,
                    teamMember = teamMember,
                    demoSource = demoSource
                )
            }
        } catch (e: Exception) {
            throw Exception("Failed to fetch Google Sheet: ${e.localizedMessage ?: e.message}")
        }
    }

    /**
     * Generates extremely realistic CRM sheets records including unformatted numbers,
     * calculation discrepancies, formulas, empty blocks, and #VALUE! entries to demonstrate our cleaning capabilities.
     */
    fun generateSimulatedMessyLeads(): List<LeadEntity> {
        val rawMockData = listOf(
            // Row components: [Name, Mobile, Package, DemoStatus, LeadStatus, PayStatus, Revenue, Pending, Notes, FollowUp, Team, Source]
            listOf("Vertex Agency", "+91 99887 76655", "Enterprise", "Done", "Hot", "Paid", "$ 3,500.00", "0.00", "Client loved the custom automated reporting. Paid full amount up front.", "2026-05-24", "Lakshay Row", "LinkedIn"),
            listOf("Pixel Craft Digital", "98765-43210", "Growth", "Done", "Hot", "Pending", "$ 1,500", "$ 1,500.00", "Awaiting official purchase order. Hot reminder sent.", "2026-05-23", "Rajeev Kumar", "Instagram"),
            listOf("Bloom Commerce", "888-999-1234", "Starter", "Done", "Closed", "Paid", " #VALUE! ", "0.00", "Enrolled in 1-month test campaign. Formulas broke inside Google Sheet with #VALUE! but we parse it.", "2026-05-28", "Meera Sen", "Facebook"),
            listOf("Nova Consulting", "+1 (555) 0192", "Enterprise", "Scheduled", "Warm", "Unpaid", "0.00", "$ 5,000", "Demo scheduled at 3 PM Monday. Setup custom quote.", "2026-05-25", "Lakshay Row", "Referral"),
            listOf("Zeta Logistics", "7766554433", "Growth", "Done", "Closed", "Paid", "$2,000.00", "0", "Retainer paid for SMM content support.", "2026-06-02", "Rajeev Kumar", "LinkedIn"),
            listOf("Aero Fitness Studio", "9900881122", "Starter", "Pending", "Cold", "Unpaid", "0.00", " - ", "No pick up on WhatsApp calls. Will follow up next week.", "2026-05-30", "Meera Sen", "Instagram"),
            listOf("Pinnacle Legal Care", "+91-90000-11111", "Growth", "Done", "Lost", "Unpaid", "$ 0.00", "$0.00", "Client had budget issues. Decided to do in-house marketing.", "2026-05-22", "Rajeev Kumar", "Cold Call"),
            listOf("Golden Grain Cafe", "9123456789", "Starter", "Done", "Warm", "Pending", "$ 800", " #VALUE! ", "Demo done. Client requested a payment link for $800 pending.", "2026-05-24", "Meera Sen", "Instagram"),
            listOf("Starlight Co-Working", "+91-88888-77777", "Enterprise", "Done", "Hot", "Pending", " $2500.00 ", "$ 1,500.00", "Partial advance is paid. Outstanding $1500 to be collected.", "2026-05-23", "Lakshay Row", "LinkedIn"),
            listOf("Green Valley Goods", "011-223344", "Starter", "Done", "Warm", "Unpaid", "0.0", " $ 1,000.00 ", "Demo done. Decision Maker is assessing the proposal.", "2026-05-29", "Lakshay Row", "Facebook")
        )

        return rawMockData.map { row ->
            val businessName = row[0]
            val mobileNumber = sanitizeMobile(row[1])
            val packageName = row[2]
            val demoStatus = row[3]
            val leadStatus = row[4]
            val paymentStatus = row[5]
            val revenue = sanitizeFinancial(row[6])
            val pendingPayment = sanitizeFinancial(row[7])
            val notes = row[8]
            val followUpDate = row[9]
            val teamMember = row[10]
            val demoSource = row[11]

            LeadEntity(
                businessName = businessName,
                mobileNumber = mobileNumber,
                packageName = packageName,
                demoStatus = demoStatus,
                leadStatus = leadStatus,
                paymentStatus = paymentStatus,
                revenue = revenue,
                pendingPayment = pendingPayment,
                notes = notes,
                followUpDate = followUpDate,
                teamMember = teamMember,
                demoSource = demoSource
            )
        }
    }
}
