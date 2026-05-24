package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.api.SheetsService
import com.example.ui.CRMViewModel
import com.example.ui.components.GlassCard
import com.example.ui.theme.AlertRed
import com.example.ui.theme.SecondaryMint
import com.example.ui.theme.SuccessGreen

@Composable
fun SettingsScreen(
    viewModel: CRMViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sheetId by viewModel.googleSheetId.collectAsState()
    val apiKey by viewModel.googleSheetApiKey.collectAsState()
    val monthlyTarget by viewModel.monthlyTargetRev.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    var showWipeConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Upper section header
        Column(modifier = Modifier.padding(bottom = 20.dp)) {
            Text(
                text = "System Settings",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Map custom Google Sheets, overwrite corporate revenue metrics, and wipe databases.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Panel 1: Spreadsheet configuration mapping
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("1. Google Sheets Connectivity", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("Synchronize with your sales team's online workbook database.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 12.dp))

                    OutlinedTextField(
                        value = sheetId,
                        onValueChange = { viewModel.googleSheetId.value = it },
                        label = { Text("Google Spreadsheet ID") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp).testTag("sheet_id_input"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = apiKey,
                        onValueChange = { viewModel.googleSheetApiKey.value = it },
                        label = { Text("Google Cloud Sheets API v4 Key") },
                        modifier = Modifier.fillMaxWidth().testTag("api_key_input"),
                        singleLine = true
                    )
                }
            }

            // Panel 2: SMM metrics management configuration
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("2. Target Quotas Adjustment", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("Adjust monthly team SMM revenue goals to update the metrics percentages dynamically.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 12.dp))

                    OutlinedTextField(
                        value = monthlyTarget.toInt().toString(),
                        onValueChange = { 
                            val num = it.toDoubleOrNull() ?: 0.0
                            viewModel.monthlyTargetRev.value = num
                        },
                        label = { Text("Monthly Revenue Target ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }

            // Panel 3: Instructions how to format Spreadsheet columns accurately
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("3. Layout Requirements & Header Setup", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("Verify columns format in your synced sheets to bypass index-offset calculations crashes.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 12.dp))

                    Column(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "To ensure proper auto-sorting and formula parsing without #VALUE! errors, design your Google Sheet starting at Cell A1 across 12 Columns as following:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        listOf(
                            "Col A (1): Business Name (e.g. Pixel Craft)",
                            "Col B (2): Mobile Number (e.g. +919988776655)",
                            "Col C (3): Package (Starter, Growth, Enterprise)",
                            "Col D (4): Demo Status (Done, Scheduled, Pending, Not Interested)",
                            "Col E (5): Lead Status (Hot, Warm, Cold, Closed, Lost)",
                            "Col F (6): Payment Status (Paid, Pending, Unpaid)",
                            "Col G (7): Revenue ($1500 or formula sums)",
                            "Col H (8): Pending Payment (outstanding balances)",
                            "Col I (9): Notes (historical closer logs)",
                            "Col J (10): Follow-up Date (e.g. 2026-05-30)",
                            "Col K (11): Team Member (Lakshay Row, Rajeev Kumar)",
                            "Col L (12): Demo Source (LinkedIn, Instagram)"
                        ).forEach { colText ->
                            Text(text = "• $colText", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // Panel 4: Security wipes actions (Admin Authorized privileges limit)
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("4. Authorized Administration Controls", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AlertRed)
                    Text("Wipe local persistent SQLite databases and cache memory.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 12.dp))

                    val role = currentUser?.role ?: ""
                    val isAdmin = role.equals("Admin", ignoreCase = true)

                    if (!isAdmin) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(AlertRed.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Lock, "Lock", tint = AlertRed, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Database wipes are locked. Current operator is authenticated as a Restricted Closer, not an Admin.", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AlertRed)
                        }
                    } else {
                        // Admin overrides enabled
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { 
                                    // Prepopulates
                                    viewModel.clearAllData()
                                    viewModel.syncGoogleSheets() 
                                    Toast.makeText(context, "Database pre-populated with standard SMM Sheet Leads", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Load SMM Demo Data", fontSize = 11.sp)
                            }
                            
                            Spacer(modifier = Modifier.width(12.dp))

                            Button(
                                onClick = { showWipeConfirm = true },
                                colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).testTag("wipe_db_button")
                            ) {
                                Icon(Icons.Default.DeleteForever, "Trash", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Wipe SQL DB", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    // Confirmation dialog wipe data
    if (showWipeConfirm) {
        AlertDialog(
            onDismissRequest = { showWipeConfirm = false },
            title = { Text("Confirm Database Wipe", color = AlertRed, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = { Text("This will permanently clear all leads, payment rosters, and timeline history logs. This action is irreversible.", fontSize = 12.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearAllData()
                        showWipeConfirm = false
                        Toast.makeText(context, "CRM database purged fully.", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlertRed)
                ) {
                    Text("Confirm Purge")
                }
            },
            dismissButton = {
                TextButton(onClick = { showWipeConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
