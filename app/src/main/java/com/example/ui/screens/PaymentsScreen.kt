package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.LeadEntity
import com.example.ui.CRMViewModel
import com.example.ui.components.GlassCard
import com.example.ui.theme.*
import java.text.NumberFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentsScreen(
    viewModel: CRMViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val leads by viewModel.allLeads.collectAsState(initial = emptyList())

    // Invoice filters state keys
    var tabSelected by remember { mutableStateOf("All Outstanding") } // All Outstanding, Pending, Unpaid

    val totalRevenue = remember(leads) { leads.sumOf { it.revenue } }
    val totalPending = remember(leads) { leads.sumOf { it.pendingPayment } }

    val collectionRate = remember(leads) {
        val totalExp = totalRevenue + totalPending
        if (totalExp > 0) {
            ((totalRevenue / totalExp) * 100).toInt()
        } else 100
    }

    val currencyFormatter = NumberFormat.getCurrencyInstance(Locale.US).apply {
        maximumFractionDigits = 0
    }

    // Filter leads with some unpaid balance
    val unpaidLeads = remember(leads, tabSelected) {
        leads.filter { item ->
            val hasBalance = item.pendingPayment > 0.0 || item.paymentStatus != "Paid"
            val matchesTab = when (tabSelected) {
                "Pending" -> item.paymentStatus == "Pending"
                "Unpaid" -> item.paymentStatus == "Unpaid"
                else -> true
            }
            hasBalance && matchesTab
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Header
        Column(modifier = Modifier.padding(bottom = 16.dp)) {
            Text(
                text = "Accounts Receivable",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Analyze unpaid client invoices, outstanding debts, and speed collections.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Financial KPI Summary Cards
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            GlassCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Total Collected", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(currencyFormatter.format(totalRevenue), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SuccessGreen)
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            GlassCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Outstanding Balance", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(currencyFormatter.format(totalPending), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AlertOrange)
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            GlassCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Collection Rate", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$collectionRate%", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // Action selectors matching specific invoice tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            val tabs = listOf("All Outstanding", "Pending", "Unpaid")
            tabs.forEach { tab ->
                val isSelected = tabSelected == tab
                Button(
                    onClick = { tabSelected = tab },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    Text(tab, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Accounts list viewport
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (unpaidLeads.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "All clean",
                                tint = SuccessGreen,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("100% Invoice Reconciliation Success!", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Zero outstanding payments on current tab.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            } else {
                items(unpaidLeads, key = { it.id }) { item ->
                    UnpaidClientCard(
                        lead = item,
                        onMarkPaid = {
                            viewModel.updateLead(
                                item.copy(
                                    paymentStatus = "Paid",
                                    revenue = item.revenue + item.pendingPayment,
                                    pendingPayment = 0.0
                                )
                            )
                        },
                        onSendRemindWhatsApp = {
                            try {
                                val text = "Hi%20${item.businessName},%20we're%20following%20up%20on%20the%20outstanding%20balance%20of%20$${item.pendingPayment.toInt()}%20for%20your%20SMM%20${item.packageName}%20package.%20Let%20us%20know%20when%20we%20can%20process%20payment.%20Thanks!"
                                val cleanNum = item.mobileNumber.replace(Regex("[^0-9]"), "")
                                val intent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://api.whatsapp.com/send?phone=$cleanNum&text=$text")
                                )
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "Cannot open WhatsApp link setup", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun UnpaidClientCard(
    lead: LeadEntity,
    onMarkPaid: () -> Unit,
    onSendRemindWhatsApp: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = lead.businessName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                        Text(lead.packageName, fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (lead.paymentStatus == "Unpaid") AlertRed.copy(alpha = 0.12f) else AlertOrange.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = lead.paymentStatus,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (lead.paymentStatus == "Unpaid") AlertRed else AlertOrange
                            )
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$${lead.pendingPayment.toInt()}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = AlertOrange
                    )
                    Text(
                        text = "Due: ${lead.followUpDate}",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Expanding Actions Details Panel
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.padding(bottom = 12.dp))
                    Text(
                        text = "Notes history: ${lead.notes.ifBlank { "No deal logs recorded yet." }}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        // Mark Paid Action button
                        FilledIconButton(
                            onClick = onMarkPaid,
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = SuccessGreen),
                            modifier = Modifier.height(34.dp).padding(end = 8.dp)
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Done, "Paid", tint = Color.Black, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reconcile Fully", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            }
                        }

                        // WhatsApp Reminder Action button
                        Button(
                            onClick = onSendRemindWhatsApp,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.SendToMobile, "Message", modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("WhatsApp Alert", fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
