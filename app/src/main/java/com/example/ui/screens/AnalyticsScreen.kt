package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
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
import com.example.ui.CRMViewModel
import com.example.ui.components.GlassCard
import com.example.ui.theme.AlertOrange
import com.example.ui.theme.SecondaryMint
import com.example.ui.theme.TertiaryMint
import java.text.NumberFormat
import java.util.Locale

@Composable
fun AnalyticsScreen(
    viewModel: CRMViewModel,
    modifier: Modifier = Modifier
) {
    val leads by viewModel.allLeads.collectAsState(initial = emptyList())

    val totalCount = leads.size
    val demosDone = remember(leads) { leads.count { it.demoStatus == "Done" } }
    val demosScheduled = remember(leads) { leads.count { it.demoStatus == "Scheduled" || it.demoStatus == "Done" } }
    val closedWon = remember(leads) { leads.count { it.leadStatus == "Closed" } }

    val currencyFormatter = NumberFormat.getCurrencyInstance(Locale.US).apply {
        maximumFractionDigits = 0
    }

    // Funnel conversions percentages
    val demoScheduledPct = if (totalCount > 0) (demosScheduled.toFloat() / totalCount.toFloat() * 100).toInt() else 0
    val demoDonePct = if (totalCount > 0) (demosDone.toFloat() / totalCount.toFloat() * 100).toInt() else 0
    val closedPct = if (totalCount > 0) (closedWon.toFloat() / totalCount.toFloat() * 100).toInt() else 0

    // Package Distribution Metrics calculations
    val starterLeads = remember(leads) { leads.filter { it.packageName == "Starter" } }
    val growthLeads = remember(leads) { leads.filter { it.packageName == "Growth" } }
    val enterpriseLeads = remember(leads) { leads.filter { it.packageName == "Enterprise" } }

    val starterRev = remember(leads) { starterLeads.sumOf { it.revenue } }
    val growthRev = remember(leads) { growthLeads.sumOf { it.revenue } }
    val enterpriseRev = remember(leads) { enterpriseLeads.sumOf { it.revenue } }

    // Revenue forecasting computation (assuming 35% closing rate of Active warm/hot leads)
    val activePipelineValue = remember(leads) {
        leads.filter { it.leadStatus == "Hot" || it.leadStatus == "Warm" }.sumOf { it.pendingPayment }
    }
    val anticipatedClosureVal = activePipelineValue * 0.35 // 35% conversion multiplier

    BoxWithConstraints(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        val isTablet = maxWidth > 650.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Screen Header
            Column(modifier = Modifier.padding(bottom = 20.dp)) {
                Text(
                    text = "Lead & Funnel Analytics",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Review conversion friction points, tier distribution, and cash projections.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Funnel Overview Panel
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                GlassCard(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("SMM Corporate Sales Funnel Efficiency", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text("Measures lead progression through the outreach lifecycle.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 14.dp))

                        // Funnel Steps Rendering
                        FunnelBarItem("1. Total Inbounded Deals", "$totalCount Leads", 100, MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(10.dp))
                        FunnelBarItem("2. Demos Scheduled/Engaged", "$demosScheduled Scheduled ($demoScheduledPct%)", demoScheduledPct, TertiaryMint)
                        Spacer(modifier = Modifier.height(10.dp))
                        FunnelBarItem("3. Demos Finished", "$demosDone Finished ($demoDonePct%)", demoDonePct, SecondaryMint)
                        Spacer(modifier = Modifier.height(10.dp))
                        FunnelBarItem("4. Closed Won Signups", "$closedWon Closed ($closedPct%)", closedPct, Color(0xFF10B981))
                    }
                }
            }

            // Dual Grid - Dynamic Responsive Flow
            if (isTablet) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    // Package Tier Contribution
                    GlassCard(modifier = Modifier.weight(1.2f).height(320.dp)) {
                        PackageTierContributionPanel(
                            starterRev = starterRev,
                            growthRev = growthRev,
                            enterpriseRev = enterpriseRev,
                            starterCount = starterLeads.size,
                            growthCount = growthLeads.size,
                            enterpriseCount = enterpriseLeads.size,
                            currencyFormatter = currencyFormatter
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    // Pipeline Forecasting
                    GlassCard(modifier = Modifier.weight(1f).height(320.dp)) {
                        ForecastingPanel(
                            activePipelineValue = activePipelineValue,
                            anticipatedClosureVal = anticipatedClosureVal,
                            currencyFormatter = currencyFormatter
                        )
                    }
                }
            } else {
                GlassCard(modifier = Modifier.fillMaxWidth().height(300.dp).padding(bottom = 16.dp)) {
                    PackageTierContributionPanel(
                        starterRev = starterRev,
                        growthRev = growthRev,
                        enterpriseRev = enterpriseRev,
                        starterCount = starterLeads.size,
                        growthCount = growthLeads.size,
                        enterpriseCount = enterpriseLeads.size,
                        currencyFormatter = currencyFormatter
                    )
                }

                GlassCard(modifier = Modifier.fillMaxWidth().height(300.dp)) {
                    ForecastingPanel(
                        activePipelineValue = activePipelineValue,
                        anticipatedClosureVal = anticipatedClosureVal,
                        currencyFormatter = currencyFormatter
                    )
                }
            }
        }
    }
}

@Composable
fun FunnelBarItem(
    title: String,
    stat: String,
    pct: Int,
    barColor: Color
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Text(stat, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = barColor)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { pct.toFloat() / 100f },
            color = barColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth().height(10.dp).background(Color.Transparent, RoundedCornerShape(4.dp))
        )
    }
}

@Composable
fun PackageTierContributionPanel(
    starterRev: Double,
    growthRev: Double,
    enterpriseRev: Double,
    starterCount: Int,
    growthCount: Int,
    enterpriseCount: Int,
    currencyFormatter: NumberFormat
) {
    Column(modifier = Modifier.padding(16.dp).fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        Column {
            Text("SMM Sells Contribution", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text("Analyzes revenue performance breakdown per corporate SMM package tier.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TierPerformanceRow("Starter Tier Bundle", starterCount, starterRev, currencyFormatter, Color(0xFF10B981))
            TierPerformanceRow("Growth Multiplier", growthCount, growthRev, currencyFormatter, TertiaryMint)
            TierPerformanceRow("Enterprise Corporate Premium", enterpriseCount, enterpriseRev, currencyFormatter, MaterialTheme.colorScheme.primary)
        }
        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
fun TierPerformanceRow(
    title: String,
    counts: Int,
    revenue: Double,
    currencyFormatter: NumberFormat,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(8.dp).background(color, RoundedCornerShape(2.dp)))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(title, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text("$counts Active subscriptions", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Text(currencyFormatter.format(revenue), fontSize = 12.sp, fontWeight = FontWeight.Black, color = color)
    }
}

@Composable
fun ForecastingPanel(
    activePipelineValue: Double,
    anticipatedClosureVal: Double,
    currencyFormatter: NumberFormat
) {
    Column(modifier = Modifier.padding(16.dp).fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        Column {
            Text("30-Day Pipeline Forecasting", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text("Statistical predictions using a consistent 35% closing multiplier model.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Column {
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Text("Outstanding Pipeline Volume", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(currencyFormatter.format(activePipelineValue), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = AlertOrange)
            }

            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Text("AI Expected Closed Revenue (35% probability)", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(currencyFormatter.format(anticipatedClosureVal), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = SecondaryMint)
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, "Info", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Close deals by checking weak follow-up areas highlighted on SMM CRM AI Analytics Panel.",
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
