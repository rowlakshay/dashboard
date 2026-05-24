package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ActivityLogEntity
import com.example.data.local.LeadEntity
import com.example.ui.CRMViewModel
import com.example.ui.components.AnimatedBarGraph
import com.example.ui.components.AnimatedLineChart
import com.example.ui.components.AnimatedPieChart
import com.example.ui.components.GlassCard
import com.example.ui.theme.*
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    viewModel: CRMViewModel,
    modifier: Modifier = Modifier
) {
    val leads by viewModel.allLeads.collectAsState(initial = emptyList())
    val logs by viewModel.allActivityLogs.collectAsState(initial = emptyList())

    // Financial accumulations
    val totalRevenue = remember(leads) { leads.sumOf { it.revenue } }
    val pendingPayments = remember(leads) { leads.sumOf { it.pendingPayment } }
    
    // Status counts
    val totalLeadsCount = leads.size
    val hotLeadsCount = remember(leads) { leads.count { it.leadStatus == "Hot" } }
    val closedLeadsCount = remember(leads) { leads.count { it.leadStatus == "Closed" } }
    val lostLeadsCount = remember(leads) { leads.count { it.leadStatus == "Lost" } }
    val demosDoneCount = remember(leads) { leads.count { it.demoStatus == "Done" } }

    val conversionRate = remember(leads) {
        if (totalLeadsCount > 0) {
            (closedLeadsCount.toFloat() / totalLeadsCount.toFloat() * 100).toInt()
        } else 0
    }

    // Chart parameters parsing
    val revenueChartData = remember(leads) {
        if (leads.isEmpty()) listOf(0.0)
        else leads.take(8).map { it.revenue }.reversed()
    }
    val revenueChartLabels = remember(leads) {
        if (leads.isEmpty()) listOf("No Leads")
        else leads.take(8).map { it.businessName.take(6) }.reversed()
    }

    // Pie chart mapping
    val pieValues = remember(leads) {
        listOf(
            leads.count { it.leadStatus == "Hot" }.toFloat(),
            leads.count { it.leadStatus == "Warm" }.toFloat(),
            leads.count { it.leadStatus == "Cold" }.toFloat(),
            leads.count { it.leadStatus == "Closed" }.toFloat(),
            leads.count { it.leadStatus == "Lost" }.toFloat()
        )
    }
    val pieColors = listOf(Color(0xFFEF4444), Color(0xFFF97316), Color(0xFF3B82F6), Color(0xFF10B981), Color(0xFF64748B))
    val pieLabels = listOf("Hot", "Warm", "Cold", "Closed", "Lost")

    // Bar chart mapping (lead counts by demo source)
    val barSources = listOf("LinkedIn", "Instagram", "Facebook", "Referral", "Cold Call")
    val barValues = remember(leads) {
        barSources.map { source ->
            leads.count { it.demoSource == source }.toFloat()
        }
    }

    val currencyFormatter = NumberFormat.getCurrencyInstance(Locale.US).apply {
        maximumFractionDigits = 0
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        val width = maxWidth
        val isTablet = width > 720.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Header panel welcoming user
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Dashboard Overview",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Real-time summary of sales closures, operations, and cash collection.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = { viewModel.syncGoogleSheets() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Refresh, "Sync", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sync Sheet", fontSize = 12.sp)
                }
            }

            // Sync loading feedback indicator
            val syncActive by viewModel.isSyncing.collectAsState()
            if (syncActive) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    color = SecondaryMint,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            // KPI Grid
            if (isTablet) {
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                    KpiCardItem(Modifier.weight(1f), "Total Revenue", currencyFormatter.format(totalRevenue), Icons.Default.MonetizationOn, SuccessGreen)
                    Spacer(modifier = Modifier.width(12.dp))
                    KpiCardItem(Modifier.weight(1f), "Pending Outstandings", currencyFormatter.format(pendingPayments), Icons.Default.PendingActions, AlertOrange)
                    Spacer(modifier = Modifier.width(12.dp))
                    KpiCardItem(Modifier.weight(1f), "Conversion Rate", "$conversionRate%", Icons.Default.TrendingUp, SecondaryMint)
                    Spacer(modifier = Modifier.width(12.dp))
                    KpiCardItem(Modifier.weight(1f), "Demos Done", "$demosDoneCount", Icons.Default.OndemandVideo, SuccessGreen)
                }
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)) {
                    KpiCardItem(Modifier.weight(1f), "Hot Active Leads", "$hotLeadsCount", Icons.Default.LocalFireDepartment, AlertRed)
                    Spacer(modifier = Modifier.width(12.dp))
                    KpiCardItem(Modifier.weight(1f), "Total Leads", "$totalLeadsCount", Icons.Default.People, TertiaryMint)
                    Spacer(modifier = Modifier.width(12.dp))
                    KpiCardItem(Modifier.weight(1f), "Closed Clients", "$closedLeadsCount", Icons.Default.DoneAll, SecondaryMint)
                    Spacer(modifier = Modifier.width(12.dp))
                    KpiCardItem(Modifier.weight(1f), "Lost Leads", "$lostLeadsCount", Icons.Default.DoNotDisturbOn, Color.Gray)
                }
            } else {
                // Stack layout on phone
                Column(modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                        KpiCardItem(Modifier.weight(1f), "Revenue", currencyFormatter.format(totalRevenue), Icons.Default.MonetizationOn, SuccessGreen)
                        Spacer(modifier = Modifier.width(10.dp))
                        KpiCardItem(Modifier.weight(1f), "Pending", currencyFormatter.format(pendingPayments), Icons.Default.PendingActions, AlertOrange)
                    }
                    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                        KpiCardItem(Modifier.weight(1f), "Hot Leads", "$hotLeadsCount", Icons.Default.LocalFireDepartment, AlertRed)
                        Spacer(modifier = Modifier.width(10.dp))
                        KpiCardItem(Modifier.weight(1f), "Conv %", "$conversionRate%", Icons.Default.TrendingUp, SecondaryMint)
                    }
                    Row(modifier = Modifier.fillMaxWidth()) {
                        KpiCardItem(Modifier.weight(1f), "Demos Due", "$demosDoneCount Done", Icons.Default.OndemandVideo, SuccessGreen)
                        Spacer(modifier = Modifier.width(10.dp))
                        KpiCardItem(Modifier.weight(1f), "Active Deals", "$totalLeadsCount Leads", Icons.Default.People, TertiaryMint)
                    }
                }
            }

            // Charts Grid Section
            if (isTablet) {
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)) {
                    GlassCard(modifier = Modifier.weight(1.5f).height(300.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Revenue Forecast & Intake Tracking", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(16.dp))
                            AnimatedLineChart(
                                data = revenueChartData,
                                labels = revenueChartLabels,
                                modifier = Modifier.weight(1f).fillMaxWidth()
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    GlassCard(modifier = Modifier.weight(1f).height(300.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Lead Status Temperature", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(16.dp))
                            AnimatedPieChart(
                                values = pieValues,
                                colors = pieColors,
                                labels = pieLabels,
                                modifier = Modifier.weight(1f).fillMaxWidth()
                            )
                        }
                    }
                }
            } else {
                // Linear stack for mobile phones
                GlassCard(modifier = Modifier.fillMaxWidth().height(260.dp).padding(bottom = 16.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Revenue Per Lead", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        AnimatedLineChart(
                            data = revenueChartData,
                            labels = revenueChartLabels,
                            modifier = Modifier.weight(1f).fillMaxWidth()
                        )
                    }
                }
                GlassCard(modifier = Modifier.fillMaxWidth().height(240.dp).padding(bottom = 16.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Lead Status Temperature", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        AnimatedPieChart(
                            values = pieValues,
                            colors = pieColors,
                            labels = pieLabels,
                            modifier = Modifier.weight(1f).fillMaxWidth()
                        )
                    }
                }
            }

            // Lead Source Channels Graph and Activities Log panels
            if (isTablet) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    GlassCard(modifier = Modifier.weight(1.2f).height(280.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Lead Volumes by Demo Channels", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(16.dp))
                            AnimatedBarGraph(
                                values = barValues,
                                labels = barSources,
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                barColor = PrimaryMint
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    GlassCard(modifier = Modifier.weight(1.5f).height(280.dp)) {
                        ActivityLogsFeed(logs = logs)
                    }
                }
            } else {
                GlassCard(modifier = Modifier.fillMaxWidth().height(260.dp).padding(bottom = 16.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Lead Volumes by Demo Channels", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        AnimatedBarGraph(
                            values = barValues,
                            labels = barSources,
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            barColor = PrimaryMint
                        )
                    }
                }
                GlassCard(modifier = Modifier.fillMaxWidth().height(280.dp)) {
                    ActivityLogsFeed(logs = logs)
                }
            }
        }
    }
}

@Composable
fun KpiCardItem(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    icon: ImageVector,
    iconColor: Color
) {
    GlassCard(modifier = modifier) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(iconColor.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = iconColor, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = title, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
fun ActivityLogsFeed(
    logs: List<ActivityLogEntity>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(16.dp)) {
        Text("Activity Timeline Feed", fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Text("Recent modifications, sheet synchronizations, and system alerts.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(14.dp))

        if (logs.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("No recent notifications logged", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                logs.take(5).forEachIndexed { index, log ->
                    Row(
                        modifier = Modifier.padding(bottom = 12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        // Colored status bullet indicator
                        Box(
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .size(8.dp)
                                .background(
                                    color = when (log.action) {
                                        "Sync Successful" -> SuccessGreen
                                        "Created Lead" -> SecondaryMint
                                        "Deleted Lead" -> AlertRed
                                        else -> TertiaryMint
                                    },
                                    shape = CircleShape
                                )
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${log.action}: ${log.leadName}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = log.operator,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = log.details,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
