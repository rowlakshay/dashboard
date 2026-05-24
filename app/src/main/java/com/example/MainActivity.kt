package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.example.ui.CRMViewModel
import com.example.ui.UserProfile
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.PrimaryMint
import com.example.ui.theme.SecondaryMint
import com.example.ui.theme.TertiaryMint

class MainActivity : ComponentActivity() {
    private val viewModel: CRMViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppContent(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContent(viewModel: CRMViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val navController = rememberNavController()

    // Monitor current backstack route
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "dashboard"

    // Notifications state
    val notifications by viewModel.smartNotifications.collectAsState()
    var showNotifDropdown by remember { mutableStateOf(false) }

    if (currentUser == null) {
        LoginScreen(
            viewModel = viewModel,
            onLoginSuccess = {
                navController.navigate("dashboard") {
                    popUpTo(0) { inclusive = true }
                }
            }
        )
    } else {
        // Main Responsive Shell containing Side Rail or Bottom Nav
        BoxWithConstraints(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            val isTablet = maxWidth > 720.dp

            Scaffold(
                topBar = {
                    // Top unified operational header
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Security,
                                    contentDescription = "CRM Secure Logo",
                                    tint = SecondaryMint,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "SMM CRM Brain",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        },
                        actions = {
                            // User Rank state badge
                            UserProfileBadge(profile = currentUser)

                            Spacer(modifier = Modifier.width(8.dp))

                            // Smart Actionable Notifications alert
                            Box {
                                IconButton(onClick = { showNotifDropdown = !showNotifDropdown }) {
                                    BadgedBox(
                                        badge = {
                                            if (notifications.isNotEmpty()) {
                                                Badge(containerColor = Color.Red) {
                                                    Text(notifications.size.toString(), color = Color.White, fontSize = 9.sp)
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Default.Notifications, "Notifications")
                                    }
                                }

                                // Interactive alerts list dropdown dialogue
                                DropdownMenu(
                                    expanded = showNotifDropdown,
                                    onDismissRequest = { showNotifDropdown = false },
                                    modifier = Modifier.width(280.dp).padding(8.dp)
                                ) {
                                    Text(
                                        "Actionable Revenue Alerts",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        modifier = Modifier.padding(8.dp),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    HorizontalDivider()
                                    
                                    if (notifications.isEmpty()) {
                                        DropdownMenuItem(
                                            text = { Text("Zero pipeline warnings today.", fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                                            onClick = { showNotifDropdown = false }
                                        )
                                    } else {
                                        notifications.take(4).forEach { item ->
                                            DropdownMenuItem(
                                                text = {
                                                    Column {
                                                        Text(item.title, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                        Text(item.description, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    }
                                                },
                                                onClick = {
                                                    showNotifDropdown = false
                                                    navController.navigate("leads")
                                                }
                                            )
                                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 0.5.dp)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(4.dp))

                            // Admin control quick Sheet Sync triggering button
                            IconButton(onClick = { viewModel.syncGoogleSheets() }) {
                                Icon(Icons.Default.CloudSync, "Sync Sheet", tint = SecondaryMint)
                            }

                            Spacer(modifier = Modifier.width(4.dp))

                            // Logout
                            IconButton(onClick = { viewModel.logout() }) {
                                Icon(Icons.Default.Logout, "Logout", tint = MaterialTheme.colorScheme.error)
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                },
                bottomBar = {
                    if (!isTablet) {
                        BottomBarLayout(navController, currentRoute)
                    }
                }
            ) { paddingValues ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    if (isTablet) {
                        SidebarRailLayout(navController, currentRoute)
                    }

                    // Master host container viewport
                    Box(modifier = Modifier.weight(1f)) {
                        NavHost(
                            navController = navController,
                            startDestination = "dashboard",
                            modifier = Modifier.fillMaxSize()
                        ) {
                            composable("dashboard") { DashboardScreen(viewModel) }
                            composable("leads") { LeadsScreen(viewModel) }
                            composable("payments") { PaymentsScreen(viewModel) }
                            composable("analytics") { AnalyticsScreen(viewModel) }
                            composable("aianalytics") { AIAnalyticsScreen(viewModel) }
                            composable("team") { TeamScreen(viewModel) }
                            composable("settings") { SettingsScreen(viewModel) }
                        }
                    }
                }
            }
        }
    }
}

// Sidebar widget rendering for tablets
@Composable
fun SidebarRailLayout(
    navController: NavHostController,
    currentRoute: String
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        header = {
            Spacer(modifier = Modifier.height(12.dp))
        },
        modifier = Modifier.fillMaxHeight().width(80.dp)
    ) {
        val menuItems = listOf(
            NavigationItem("dashboard", Icons.Default.Dashboard, "Overview"),
            NavigationItem("leads", Icons.Default.Leaderboard, "CRM"),
            NavigationItem("payments", Icons.Default.CreditCard, "Payments"),
            NavigationItem("analytics", Icons.Default.BarChart, "Funnel"),
            NavigationItem("aianalytics", Icons.Default.AutoAwesome, "AI Brain"),
            NavigationItem("team", Icons.Default.People, "Team"),
            NavigationItem("settings", Icons.Default.Settings, "Settings")
        )

        menuItems.forEach { item ->
            NavigationRailItem(
                selected = currentRoute == item.route,
                onClick = { navController.navigate(item.route) { launchSingleTop = true } },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label, fontSize = 9.sp, fontWeight = FontWeight.SemiBold) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = Color.Black,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = SecondaryMint
                )
            )
        }
    }
}

// Bottom bar rendering for mobile handheld sizes
@Composable
fun BottomBarLayout(
    navController: NavHostController,
    currentRoute: String
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        val menuItems = listOf(
            NavigationItem("dashboard", Icons.Default.Dashboard, "Overview"),
            NavigationItem("leads", Icons.Default.Leaderboard, "CRM"),
            NavigationItem("payments", Icons.Default.CreditCard, "Invoices"),
            NavigationItem("aianalytics", Icons.Default.AutoAwesome, "AI Brain"),
            NavigationItem("settings", Icons.Default.Settings, "Config")
        )

        menuItems.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = { navController.navigate(item.route) { launchSingleTop = true } },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label, fontSize = 9.sp, fontWeight = FontWeight.Bold) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.Black,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = SecondaryMint
                )
            )
        }
    }
}

data class NavigationItem(
    val route: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val label: String
)

@Composable
fun UserProfileBadge(profile: UserProfile?) {
    val role = profile?.role ?: "Restricted Closer"
    val isSystemAdmin = role.equals("Admin", ignoreCase = true)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .background(
                    color = if (isSystemAdmin) SecondaryMint else TertiaryMint,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = (profile?.name?.take(1) ?: "U").uppercase(),
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        Column {
            Text(profile?.name ?: "Operator", fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Box(
                modifier = Modifier
                    .background(
                        color = if (isSystemAdmin) SuccessGreen.copy(alpha = 0.12f) else Color.Blue.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(4.dp)
                    )
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(
                    text = role.uppercase(),
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSystemAdmin) SuccessGreen else Color.Blue
                )
            }
        }
    }
}

val SuccessGreen = Color(0xFF10B981)
