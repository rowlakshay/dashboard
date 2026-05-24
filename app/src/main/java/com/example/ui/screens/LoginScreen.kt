package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.CRMViewModel
import com.example.ui.components.GlassCard
import com.example.ui.theme.PrimaryMint
import com.example.ui.theme.SecondaryMint

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: CRMViewModel,
    onLoginSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("rowlakshay@gmail.com") }
    var name by remember { mutableStateOf("Lakshay Row") }
    var password by remember { mutableStateOf("admin123") }
    var selectedRole by remember { mutableStateOf("Admin") } // Admin / Team Member
    var authError by remember { mutableStateOf<String?>(null) }

    val gradientBg = Brush.verticalGradient(
        colors = listOf(PrimaryMint, Color(0xFF021511))
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(gradientBg),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top App Brand logo
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = "CRM Secure Logo",
                    tint = SecondaryMint,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "SMM CRM Brain",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Text(
                text = "Secure Corporate Sales & Analytics Platform",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.6f),
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
            )

            // Authentication Credentials Panel
            GlassCard(
                modifier = Modifier.fillMaxWidth().testTag("login_card"),
                borderAlpha = 0.2f,
                elevation = 8.dp
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Authorized Access Only",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Choose your access credentials to authenticate session.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp, bottom = 20.dp)
                    )

                    // Role Picker segments
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 20.dp)
                            .background(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        val roles = listOf("Admin", "Team Member")
                        roles.forEach { role ->
                            val isSelected = selectedRole == role
                            Button(
                                onClick = { 
                                    selectedRole = role
                                    if (role == "Admin") {
                                        email = "rowlakshay@gmail.com"
                                        name = "Lakshay Row"
                                        password = "admin123"
                                    } else {
                                        email = "rajeev@smm.com"
                                        name = "Rajeev Kumar"
                                        password = "sales123"
                                    }
                                    authError = null
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                Text(role, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Email Field
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; authError = null },
                        label = { Text("Email/Username") },
                        leadingIcon = { Icon(Icons.Default.Email, "Email", tint = MaterialTheme.colorScheme.primary) },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("username_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )

                    // Operator Name Field
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; authError = null },
                        label = { Text("Sales Person Name") },
                        leadingIcon = { Icon(Icons.Default.Person, "Name", tint = MaterialTheme.colorScheme.primary) },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )

                    // Corporate Security Password field
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; authError = null },
                        label = { Text("Security Access Secret") },
                        leadingIcon = { Icon(Icons.Default.Lock, "Lock", tint = MaterialTheme.colorScheme.primary) },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("password_input"),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )

                    // Trigger authentication errors UI block
                    AnimatedVisibility(visible = authError != null) {
                        Text(
                            text = authError ?: "",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    // Execution validation Button login
                    Button(
                        onClick = {
                            if (email.isBlank() || name.isBlank() || password.isBlank()) {
                                authError = "Complete all security profile fields before requesting access."
                            } else {
                                // Authenticate successfully!
                                viewModel.login(email, name, selectedRole)
                                onLoginSuccess()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("submit_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "Authenticate Secure Access",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// Custom simple helper for mutable state flows
@Composable
fun <T> rememberScrollStateOf(initialValue: T) = remember { mutableStateOf(initialValue) }

@Composable
fun rememberStateOf(initialValue: String) = remember { mutableStateOf(initialValue) }

@Composable
fun <T> mutableStateFlowOf(initialValue: T) = remember { mutableStateOf(initialValue) }
