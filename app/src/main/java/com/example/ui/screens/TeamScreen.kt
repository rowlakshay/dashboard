package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.LeadEntity
import com.example.ui.CRMViewModel
import com.example.ui.components.GlassCard
import com.example.ui.theme.SecondaryMint
import com.example.ui.theme.TertiaryMint
import java.text.NumberFormat
import java.util.Locale

// Simple model representing sales metrics per closer
data class CloserPerformance(
    val name: String,
    val totalDealsAssigned: Int,
    val closedWonDeals: Int,
    val revenueWon: Double,
    val activeHotDeals: Int,
    val targetGoal: Double = 5000.0
)

@Composable
fun TeamScreen(
    viewModel: CRMViewModel,
    modifier: Modifier = Modifier
) {
    val leads by viewModel.allLeads.collectAsState(initial = emptyList())

    val currencyFormatter = NumberFormat.getCurrencyInstance(Locale.US).apply {
        maximumFractionDigits = 0
    }

    // List of SMM CRM Closer personnel
    val closersNameList = listOf("Lakshay Row", "Rajeev Kumar", "Meera Sen")

    // Aggregate performance dynamically based on actual leads database
    val teamPerformanceList = remember(leads) {
        closersNameList.map { name ->
            val assignedLeads = leads.filter { it.teamMember.equals(name, ignoreCase = true) }
            CloserPerformance(
                name = name,
                totalDealsAssigned = assignedLeads.size,
                closedWonDeals = assignedLeads.count { it.leadStatus == "Closed" },
                revenueWon = assignedLeads.sumOf { it.revenue },
                activeHotDeals = assignedLeads.count { it.leadStatus == "Hot" }
            )
        }.sortedByDescending { it.revenueWon } // Sort by Leaderboard Revenue!
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Upper section header
        Column(modifier = Modifier.padding(bottom = 20.dp)) {
            Text(
                text = "Closer Metrics & Leaderboard",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Track team won revenue, sales target milestones, and deal volumes.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Leaderboard Main Trophy Spot card
        if (teamPerformanceList.isNotEmpty()) {
            val topCloser = teamPerformanceList.first()
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                borderAlpha = 0.2f
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(SecondaryMint.copy(alpha = 0.12f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.EmojiEvents, "Trophy", tint = SecondaryMint, modifier = Modifier.size(24.dp))
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Current SMM Sales MVP", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(topCloser.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "Generated ${currencyFormatter.format(topCloser.revenueWon)} won revenue from ${topCloser.closedWonDeals} closed deals.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }

        // Performance List scroll
        Text("Active Closer Target Standings", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(bottom = 12.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            teamPerformanceList.forEachIndexed { index, closer ->
                val progressPct = (closer.revenueWon / closer.targetGoal * 100).toInt().coerceIn(0, 100)
                
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(
                                            color = when(index) {
                                                0 -> SecondaryMint.copy(alpha = 0.12f)
                                                1 -> TertiaryMint.copy(alpha = 0.12f)
                                                else -> MaterialTheme.colorScheme.surfaceVariant
                                            },
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (index < 2) SecondaryMint else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(closer.name, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text("Deals: ${closer.closedWonDeals} won | ${closer.totalDealsAssigned} assigned", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(currencyFormatter.format(closer.revenueWon), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text("Goal: ${currencyFormatter.format(closer.targetGoal)} ($progressPct%)", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Target milestone progress slider indicator
                        LinearProgressIndicator(
                            progress = { closer.revenueWon.toFloat() / closer.targetGoal.toFloat() },
                            modifier = Modifier.fillMaxWidth().height(6.dp),
                            color = if (progressPct >= 100) SecondaryMint else TertiaryMint,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Secondary attributes block
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, "Hot", tint = Color(0xFFEF4444), modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("${closer.activeHotDeals} active Hot opportunities in pipeline", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            // Success ratio calculating
                            val ratio = if (closer.totalDealsAssigned > 0) ((closer.closedWonDeals.toFloat() / closer.totalDealsAssigned.toFloat()) * 100).toInt() else 0
                            Text("Conversion Win Ratio: $ratio%", fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}
