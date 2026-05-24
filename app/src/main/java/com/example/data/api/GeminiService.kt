package com.example.data.api

import com.example.BuildConfig
import com.example.data.local.LeadEntity
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface GeminiApi {
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiService {
    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val api: GeminiApi = retrofit.create(GeminiApi::class.java)

    suspend fun analyzeLeads(leads: List<LeadEntity>): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "AI Key is not configured. Please add your GEMINI_API_KEY in the Secrets panel or .env file to enable live AI predictions."
        }

        if (leads.isEmpty()) {
            return "No leads available for analysis. Add or sync some leads to generate AI predictions."
        }

        // Format lead data efficiently for the prompt
        val leadsSummary = leads.joinToString("\n") { lead ->
            "- ${lead.businessName} | Mobile: ${lead.mobileNumber} | Pkg: ${lead.packageName} | Demo: ${lead.demoStatus} | Status: ${lead.leadStatus} | Pay: ${lead.paymentStatus} | Rev: $${lead.revenue} | Pend: $${lead.pendingPayment} | Source: ${lead.demoSource} | Follow-up: ${lead.followUpDate}"
        }

        val prompt = """
            You are "SMM CRM Brain", an expert AI corporate Sales Coach and CRM Optimization engine designed like Zoho/HubSpot analytics.
            
            Based on the following active lead database:
            $leadsSummary
            
            Analyze the data in depth and provide a highly practical, professional, action-oriented intelligence report containing the following exact headers (use double asterisks or clean headers):
            
            1. **🌟 Lead Closing Likelihood**
               - Auto-classify who is most likely to close (identify 1 or 2 specific leads with justification).
               - Auto-predict closing probability range (e.g. 85%) for those leads.
            
            2. **⚠️ Critical Collection Alerts**
               - List 1-2 clients who have outstanding pending payments with an urgent warning and clear follow-up suggestion.
            
            3. **⚡ High-Yield Demo Channels**
               - Analyze which lead sources/demo sources (Instagram, Facebook, LinkedIn, Cold Call, Referral) yield the best results.
            
            4. **🔍 Weak Spot Diagnostic**
               - Spot critical follow-up neglect, date mismatch issues, or cold demo completion statistics.
            
            5. **💡 Practical Script Recommendations**
               - Give 2 short, direct conversation templates/scripts (e.g., WhatsApp messages) to contact these hot leads immediately.
            
            Keep the response highly strategic, professional, well-spaced, and easy to read. Since this is rendered in an Android text panel, use bullet points and bold headers clearly.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    parts = listOf(
                        GeminiPart(text = prompt)
                    )
                )
            ),
            generationConfig = GeminiGenerationConfig(temperature = 0.4)
        )

        return try {
            val response = api.generateContent(MODEL_NAME, apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "Failed to parse AI Response content. Please try again."
        } catch (e: Exception) {
            "An error occurred while communicating with Gemini API: ${e.localizedMessage ?: e.message}"
        }
    }
}
