package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.Dp
import com.example.data.local.LeadEntity
import com.example.ui.CRMViewModel
import com.example.ui.components.GlassCard
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeadsScreen(
    viewModel: CRMViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val leads by viewModel.filteredLeads.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var showFilterSection by remember { mutableStateOf(false) }

    // Search and filter binds
    val searchQuery by viewModel.searchQuery.collectAsState()
    val filterPkg by viewModel.filterPackage.collectAsState()
    val filterDemo by viewModel.filterDemoStatus.collectAsState()
    val filterLead by viewModel.filterLeadStatus.collectAsState()
    val filterPayment by viewModel.filterPaymentStatus.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Upper section header and search workspace bar
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "CRM Workspace",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Table of active corporate leads with real-time inline status controls.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("create_lead_button")
            ) {
                Icon(Icons.Default.Add, "Add Lead")
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Lead", fontSize = 12.sp)
            }
        }

        // Search & Filter Trigger Controllers Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.searchQuery.value = it },
                placeholder = { Text("Search by name, mobile, notes...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, "Search") },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("search_leads_input"),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary
                )
            )

            Spacer(modifier = Modifier.width(10.dp))

            // Expand filters drawer control button
            IconButton(
                onClick = { showFilterSection = !showFilterSection },
                modifier = Modifier
                    .background(
                        color = if (showFilterSection) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .size(52.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.FilterList,
                    contentDescription = "Filter Toggle",
                    tint = if (showFilterSection) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Expanded Advanced Filters sections
        AnimatedVisibility(
            visible = showFilterSection,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Advanced Search Filters", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(
                        "Reset",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SecondaryMint,
                        modifier = Modifier.clickable {
                            viewModel.filterPackage.value = "All"
                            viewModel.filterDemoStatus.value = "All"
                            viewModel.filterLeadStatus.value = "All"
                            viewModel.filterPaymentStatus.value = "All"
                        }
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    // Package selector dropdown
                    FilterDropdownSelector(
                        label = "SMM Package",
                        selectedValue = filterPkg,
                        options = listOf("All", "Starter", "Growth", "Enterprise"),
                        modifier = Modifier.weight(1f)
                    ) { viewModel.filterPackage.value = it }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Temp Status selector
                    FilterDropdownSelector(
                        label = "Closer Status",
                        selectedValue = filterLead,
                        options = listOf("All", "Hot", "Warm", "Cold", "Closed", "Lost"),
                        modifier = Modifier.weight(1f)
                    ) { viewModel.filterLeadStatus.value = it }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    // Demo status selector
                    FilterDropdownSelector(
                        label = "Demo Status",
                        selectedValue = filterDemo,
                        options = listOf("All", "Done", "Scheduled", "Pending", "Not Interested"),
                        modifier = Modifier.weight(1f)
                    ) { viewModel.filterDemoStatus.value = it }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Payment status selector
                    FilterDropdownSelector(
                        label = "Payment Status",
                        selectedValue = filterPayment,
                        options = listOf("All", "Paid", "Pending", "Unpaid"),
                        modifier = Modifier.weight(1f)
                    ) { viewModel.filterPaymentStatus.value = it }
                }
            }
        }

        // Active CRM Table viewport containing columns
        GlassCard(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                if (leads.isEmpty()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Leaderboard, "No leads", modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Zero match results found", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Try refining your sliders, search parameters, or sync Google Sheet.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    // Horizontal scroll viewport for full columns grid
                    val horizontalScrollState = rememberScrollState()
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Headers Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(horizontalScrollState)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(vertical = 12.dp, horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TableHeaderCell("Client (Business Name)", width = 160.dp)
                            TableHeaderCell("WhatsApp & Contact", width = 130.dp)
                            TableHeaderCell("Target Package", width = 110.dp)
                            TableHeaderCell("Lead Status", width = 110.dp)
                            TableHeaderCell("Demo Session", width = 110.dp)
                            TableHeaderCell("Invoice Status", width = 110.dp)
                            TableHeaderCell("Finance Revenue", width = 90.dp)
                            TableHeaderCell("Finance Outstanding", width = 90.dp)
                            TableHeaderCell("Next Audit Contact", width = 110.dp)
                            TableHeaderCell("Quick Actions", width = 100.dp)
                        }

                        // Data list contents
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                        ) {
                            leads.forEach { leadItem ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(horizontalScrollState)
                                        .padding(vertical = 10.dp, horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Name cell
                                    TableCell(leadItem.businessName, width = 160.dp, bold = true)

                                    // Contacts row cell
                                    Row(
                                        modifier = Modifier.width(130.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = leadItem.mobileNumber,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        // WhatsApp launcher
                                        Icon(
                                            imageVector = Icons.Default.Chat,
                                            contentDescription = "WhatsApp Chat",
                                            tint = SuccessGreen,
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clickable {
                                                    try {
                                                        val cleanNum = leadItem.mobileNumber.replace(Regex("[^0-9]"), "")
                                                        val intent = Intent(
                                                            Intent.ACTION_VIEW,
                                                            Uri.parse("https://api.whatsapp.com/send?phone=$cleanNum&text=Hi%20${leadItem.businessName},%20this%20is%20regarding%20our%20SMM%20proposals...")
                                                        )
                                                        context.startActivity(intent)
                                                    } catch (e: Exception) {
                                                        Toast.makeText(context, "Cannot open WhatsApp link setup", Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                                .padding(3.dp)
                                        )
                                    }

                                    // Package cell
                                    TableInlineDropdown(
                                        selectedValue = leadItem.packageName,
                                        options = listOf("Starter", "Growth", "Enterprise"),
                                        width = 110.dp
                                    ) { newPkg ->
                                        viewModel.updateLead(leadItem.copy(packageName = newPkg))
                                    }

                                    // Temperature Status dropdown cell
                                    TableInlineDropdown(
                                        selectedValue = leadItem.leadStatus,
                                        options = listOf("Hot", "Warm", "Cold", "Closed", "Lost"),
                                        width = 110.dp,
                                        colorCoder = {
                                            when (it) {
                                                "Closed" -> SuccessGreen
                                                "Hot" -> AlertRed
                                                "Warm" -> AlertOrange
                                                "Cold" -> Color(0xFF3B82F6)
                                                else -> Color.Gray
                                            }
                                        }
                                    ) { newStatus ->
                                        viewModel.updateLead(leadItem.copy(leadStatus = newStatus))
                                    }

                                    // Demo Status cell
                                    TableInlineDropdown(
                                        selectedValue = leadItem.demoStatus,
                                        options = listOf("Done", "Scheduled", "Pending", "Not Interested"),
                                        width = 110.dp,
                                        colorCoder = {
                                            when (it) {
                                                "Done" -> SuccessGreen
                                                "Scheduled" -> SecondaryMint
                                                "Pending" -> AlertOrange
                                                else -> Color.Gray
                                            }
                                        }
                                    ) { newDemo ->
                                        val rev = if (newDemo == "Not Interested") 0.0 else leadItem.revenue
                                        viewModel.updateLead(leadItem.copy(demoStatus = newDemo, revenue = rev))
                                    }

                                    // Payment Invoice Cell dropdown list matches statuses
                                    TableInlineDropdown(
                                        selectedValue = leadItem.paymentStatus,
                                        options = listOf("Paid", "Pending", "Unpaid"),
                                        width = 110.dp,
                                        colorCoder = {
                                            when (it) {
                                                "Paid" -> SuccessGreen
                                                "Pending" -> AlertOrange
                                                else -> AlertRed
                                            }
                                        }
                                    ) { newPay ->
                                        val pending = if (newPay == "Paid") 0.0 else leadItem.pendingPayment
                                        viewModel.updateLead(leadItem.copy(paymentStatus = newPay, pendingPayment = pending))
                                    }

                                    // Finances cell text
                                    TableCell("$${leadItem.revenue.toInt()}", width = 90.dp)
                                    TableCell("$${leadItem.pendingPayment.toInt()}", width = 90.dp)

                                    // Call date schedule text
                                    TableCell(leadItem.followUpDate, width = 110.dp)

                                    // Fast Actions Call, Delete buttons Column
                                    Row(
                                        modifier = Modifier.width(100.dp),
                                        horizontalArrangement = Arrangement.SpaceAround,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Quick dial dialer launch action representation
                                        IconButton(
                                            onClick = {
                                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${leadItem.mobileNumber}"))
                                                context.startActivity(intent)
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Default.Phone, "Call", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                        }

                                        // Wipes lead
                                        IconButton(
                                            onClick = { viewModel.deleteLead(leadItem) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, "Delete", tint = AlertRed, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                                Divider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 0.5.dp)
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal dialog pops up allowing to compile and build a new Lead profiles
    if (showAddDialog) {
        AddLeadDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, mobile, pkg, demo, leadStatus, payment, rev, pending, notes, date, source ->
                viewModel.addLead(name, mobile, pkg, demo, leadStatus, payment, rev, pending, notes, date, source)
                showAddDialog = false
            }
        )
    }
}

// Compact helper header cells visual matching Layout Grid Columns text label
@Composable
fun TableHeaderCell(title: String, width: Dp) {
    Text(
        text = title,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.width(width),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

// Primary standard data text table cell content
@Composable
fun TableCell(text: String, width: Dp, bold: Boolean = false) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.width(width),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

// Clean selectors inside table coordinates
@Composable
fun TableInlineDropdown(
    selectedValue: String,
    options: List<String>,
    width: Dp,
    colorCoder: @Composable (String) -> Color = { MaterialTheme.colorScheme.primary },
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.width(width)) {
        AssistChip(
            onClick = { expanded = true },
            label = { 
                Text(
                    text = selectedValue, 
                    fontSize = 10.sp, 
                    fontWeight = FontWeight.Bold,
                    color = colorCoder(selectedValue)
                ) 
            },
            modifier = Modifier.height(28.dp),
            colors = AssistChipDefaults.assistChipColors(
                containerColor = colorCoder(selectedValue).copy(alpha = 0.08f),
                labelColor = colorCoder(selectedValue)
            )
        )

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, fontSize = 11.sp) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun FilterDropdownSelector(
    label: String,
    selectedValue: String,
    options: List<String>,
    modifier: Modifier = Modifier,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Box(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
            OutlinedCard(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(selectedValue, fontSize = 11.sp)
                    Icon(Icons.Default.ArrowDropDown, "Open Dropdown", modifier = Modifier.size(16.dp))
                }
            }

            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.fillMaxWidth(0.9f)) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option, fontSize = 11.sp) },
                        onClick = {
                            onSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

// Dialog input box layout
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddLeadDialog(
    onDismiss: () -> Unit,
    onConfirm: (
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
    ) -> Unit
) {
    var businessName by remember { mutableStateOf("") }
    var mobileNumber by remember { mutableStateOf("") }
    var packageName by remember { mutableStateOf("Starter") }
    var demoStatus by remember { mutableStateOf("Pending") }
    var leadStatus by remember { mutableStateOf("Warm") }
    var paymentStatus by remember { mutableStateOf("Unpaid") }
    var revenue by remember { mutableStateOf("") }
    var pendingPayment by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var followUpDate by remember { mutableStateOf("2026-05-30") }
    var demoSource by remember { mutableStateOf("Instagram") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Compile New SMM Corporate Lead", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = businessName,
                    onValueChange = { businessName = it },
                    label = { Text("Corporate / Business Name") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp).testTag("dialog_business_input")
                )

                OutlinedTextField(
                    value = mobileNumber,
                    onValueChange = { mobileNumber = it },
                    label = { Text("Mobile Contact / WhatsApp") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp).testTag("dialog_mobile_input")
                )

                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                    FilterDropdownSelector(
                        label = "SMM Service Level Package",
                        selectedValue = packageName,
                        options = listOf("Starter", "Growth", "Enterprise"),
                        modifier = Modifier.weight(1f)
                    ) { packageName = it }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    FilterDropdownSelector(
                        label = "Lead Temperature",
                        selectedValue = leadStatus,
                        options = listOf("Hot", "Warm", "Cold", "Closed", "Lost"),
                        modifier = Modifier.weight(1f)
                    ) { leadStatus = it }
                }

                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                    FilterDropdownSelector(
                        label = "Demo Status",
                        selectedValue = demoStatus,
                        options = listOf("Done", "Scheduled", "Pending", "Not Interested"),
                        modifier = Modifier.weight(1f)
                    ) { demoStatus = it }

                    Spacer(modifier = Modifier.width(8.dp))

                    FilterDropdownSelector(
                        label = "Channel Source",
                        selectedValue = demoSource,
                        options = listOf("LinkedIn", "Instagram", "Facebook", "Referral", "Cold Call"),
                        modifier = Modifier.weight(1f)
                    ) { demoSource = it }
                }

                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                    OutlinedTextField(
                        value = revenue,
                        onValueChange = { revenue = it },
                        label = { Text("Revenue ($)") },
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedTextField(
                        value = pendingPayment,
                        onValueChange = { pendingPayment = it },
                        label = { Text("Outstandings ($)") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                    FilterDropdownSelector(
                        label = "Invoice Status",
                        selectedValue = paymentStatus,
                        options = listOf("Paid", "Pending", "Unpaid"),
                        modifier = Modifier.weight(1f)
                    ) { paymentStatus = it }

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedTextField(
                        value = followUpDate,
                        onValueChange = { followUpDate = it },
                        label = { Text("Follow-up Date") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Deal Notes / Historical Context") },
                    modifier = Modifier.fillMaxWidth().height(80.dp),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (businessName.isNotBlank() && mobileNumber.isNotBlank()) {
                        val revVal = revenue.toDoubleOrNull() ?: 0.0
                        val pendingVal = pendingPayment.toDoubleOrNull() ?: 0.0
                        onConfirm(
                            businessName, mobileNumber, packageName, demoStatus,
                            leadStatus, paymentStatus, revVal, pendingVal, notes, followUpDate, demoSource
                        )
                    }
                }
            ) {
                Text("Confirm Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
