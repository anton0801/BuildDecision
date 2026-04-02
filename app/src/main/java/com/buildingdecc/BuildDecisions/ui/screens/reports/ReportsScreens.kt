package com.buildingdecc.BuildDecisions.ui.screens.reports

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildingdecc.BuildDecisions.data.model.*
import com.buildingdecc.BuildDecisions.ui.screens.*
import com.buildingdecc.BuildDecisions.ui.theme.BDColors
import com.buildingdecc.BuildDecisions.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

// ─── Timeline Screen ──────────────────────────────────────────────────────────
@Composable
fun TimelineScreen(viewModel: MainViewModel, projectId: String, onBack: () -> Unit) {
    val allTasks by viewModel.tasks.collectAsStateWithLifecycle()
    val tasks = allTasks.filter { it.projectId == projectId }.sortedBy { it.startDate }
    val project = viewModel.getProjectById(projectId)

    Scaffold(
        topBar = { BDTopBar("Timeline", project?.name ?: "", onBack = onBack) },
        containerColor = BDColors.Background
    ) { padding ->
        if (tasks.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                EmptyState(Icons.Default.Timeline, "No Timeline Data", "Add tasks to your scenarios to see the timeline.")
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp)) {
                item {
                    Card(Modifier.fillMaxWidth(), RoundedCornerShape(14.dp),
                        CardDefaults.cardColors(BDColors.Primary.copy(0.06f)), border = BorderStroke(1.dp, BDColors.Primary.copy(0.2f))) {
                        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            val completed = tasks.count { it.status == TaskStatus.COMPLETED }
                            TimelineStat("Total", "${tasks.size}", BDColors.Primary)
                            TimelineStat("Done", "$completed", BDColors.Budget)
                            TimelineStat("Pending", "${tasks.count { it.status == TaskStatus.PENDING }}", BDColors.Warning)
                            TimelineStat("Delayed", "${tasks.count { it.status == TaskStatus.DELAYED }}", BDColors.Error)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
                itemsIndexed(tasks) { i, task ->
                    TimelineItem(task, isLast = i == tasks.size - 1)
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }
}

@Composable
fun TimelineStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = BDColors.OnSurfaceVariant)
    }
}

@Composable
fun TimelineItem(task: Task, isLast: Boolean) {
    val color = when (task.status) {
        TaskStatus.COMPLETED -> BDColors.Budget
        TaskStatus.IN_PROGRESS -> BDColors.Standard
        TaskStatus.DELAYED -> BDColors.Error
        TaskStatus.PENDING -> BDColors.Placeholder
    }
    Row(Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(32.dp)) {
            Box(Modifier.size(14.dp).background(color, CircleShape))
            if (!isLast) {
                Box(Modifier.width(2.dp).height(60.dp).background(BDColors.Divider))
            }
        }
        Spacer(Modifier.width(12.dp))
        Card(Modifier.weight(1f).padding(bottom = 8.dp), RoundedCornerShape(12.dp),
            CardDefaults.cardColors(BDColors.Surface), elevation = CardDefaults.cardElevation(1.dp)) {
            Column(Modifier.padding(12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(task.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Box(Modifier.background(color.copy(0.12f), RoundedCornerShape(20.dp)).padding(horizontal = 6.dp, vertical = 2.dp)) {
                        Text(task.status.name.replace("_"," ").lowercase().replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelSmall, color = color)
                    }
                }
                if (task.description.isNotEmpty()) Text(task.description, style = MaterialTheme.typography.bodySmall, color = BDColors.OnSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                Text(SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(task.startDate)),
                    style = MaterialTheme.typography.labelSmall, color = BDColors.Placeholder)
            }
        }
    }
}

// ─── Reports Screen ───────────────────────────────────────────────────────────
@Composable
fun ReportsScreen(viewModel: MainViewModel, projectId: String, onActivityHistory: () -> Unit, onBack: () -> Unit) {
    val project = viewModel.getProjectById(projectId) ?: return
    val stats = viewModel.getProjectStats(projectId)
    val scenarios = viewModel.getScenariosForProject(projectId)

    Scaffold(
        topBar = { BDTopBar("Reports", project.name, onBack = onBack, actions = {
            IconButton(onClick = onActivityHistory) { Icon(Icons.Default.History, null, tint = BDColors.Primary) }
        })},
        containerColor = BDColors.Background
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // Overview stats
            Row(Modifier.padding(horizontal = 16.dp).padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Rooms", "${stats.totalRooms}", Icons.Default.MeetingRoom, BDColors.Primary, Modifier.weight(1f))
                StatCard("Scenarios", "${stats.totalScenarios}", Icons.Default.Layers, BDColors.Premium, Modifier.weight(1f))
            }
            Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Tasks Done", "${stats.completedTasks}", Icons.Default.CheckCircle, BDColors.Budget, Modifier.weight(1f))
                StatCard("Shopping", "${stats.shoppingItemsPurchased}", Icons.Default.ShoppingCart, BDColors.Accent, Modifier.weight(1f))
            }

            // Cost by scenario
            if (scenarios.isNotEmpty()) {
                SectionHeader("Cost by Scenario")
                Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp), RoundedCornerShape(14.dp),
                    CardDefaults.cardColors(BDColors.Surface), elevation = CardDefaults.cardElevation(2.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val maxCost = scenarios.maxOfOrNull { viewModel.getTotalCostForScenario(it.id) } ?: 1.0
                        scenarios.forEach { s ->
                            val cost = viewModel.getTotalCostForScenario(s.id)
                            val (color, _) = com.buildingdecc.BuildDecisions.ui.screens.comparison.scenarioColors(s.tier)
                            Column {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(s.name, style = MaterialTheme.typography.bodyMedium)
                                    Text(viewModel.formatCurrency(cost), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = color)
                                }
                                Spacer(Modifier.height(3.dp))
                                BDProgressBar((cost / maxCost).toFloat(), color)
                            }
                        }
                    }
                }
            }

            // Task progress
            val totalTasks = stats.completedTasks + stats.pendingTasks
            if (totalTasks > 0) {
                SectionHeader("Task Progress")
                Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp), RoundedCornerShape(14.dp),
                    CardDefaults.cardColors(BDColors.Surface), elevation = CardDefaults.cardElevation(2.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        BDProgressBar(stats.completedTasks.toFloat() / totalTasks, BDColors.Budget, "Completed: ${stats.completedTasks}/$totalTasks")
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            LegendItem("Completed", BDColors.Budget)
                            LegendItem("Pending", BDColors.Warning)
                        }
                    }
                }
            }

            // Shopping progress
            val totalShopping = stats.shoppingItemsPurchased + stats.shoppingItemsPending
            if (totalShopping > 0) {
                SectionHeader("Shopping Progress")
                Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp), RoundedCornerShape(14.dp),
                    CardDefaults.cardColors(BDColors.Surface), elevation = CardDefaults.cardElevation(2.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        BDProgressBar(stats.shoppingItemsPurchased.toFloat() / totalShopping, BDColors.Accent,
                            "Purchased: ${stats.shoppingItemsPurchased}/$totalShopping")
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.size(8.dp).background(color, CircleShape))
        Text(label, style = MaterialTheme.typography.labelSmall, color = BDColors.OnSurfaceVariant)
    }
}

// ─── Activity History ─────────────────────────────────────────────────────────
@Composable
fun ActivityHistoryScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val activities by viewModel.activities.collectAsStateWithLifecycle()
    Scaffold(
        topBar = { BDTopBar("Activity History", "${activities.size} events", onBack = onBack) },
        containerColor = BDColors.Background
    ) { padding ->
        if (activities.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                EmptyState(Icons.Default.History, "No Activity Yet", "Your actions will appear here.")
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp)) {
                items(activities, key = { it.id }) { activity ->
                    com.buildingdecc.BuildDecisions.ui.screens.dashboard.ActivityItem(activity)
                    Divider(Modifier.padding(start = 60.dp), color = BDColors.Divider)
                }
            }
        }
    }
}

// ─── Notifications Screen ─────────────────────────────────────────────────────
@Composable
fun NotificationsScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            BDTopBar("Notifications", onBack = onBack, actions = {
                if (notifications.any { !it.isRead }) {
                    TextButton(onClick = { viewModel.markAllNotificationsRead() }) {
                        Text("Mark all read", color = BDColors.Primary, style = MaterialTheme.typography.labelMedium)
                    }
                }
            })
        },
        containerColor = BDColors.Background
    ) { padding ->
        if (notifications.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                EmptyState(Icons.Default.Notifications, "No Notifications", "You're all caught up!")
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp)) {
                items(notifications, key = { it.id }) { n ->
                    NotificationItem(n) { viewModel.markNotificationRead(n.id) }
                }
            }
        }
    }
}

@Composable
fun NotificationItem(notification: AppNotification, onRead: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = if (!notification.isRead) BDColors.Primary.copy(0.05f) else BDColors.Surface),
        elevation = CardDefaults.cardElevation(if (!notification.isRead) 2.dp else 0.dp),
        onClick = onRead
    ) {
        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
            Box(
                Modifier.size(36.dp).background(BDColors.Primary.copy(0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Notifications, null, tint = BDColors.Primary, modifier = Modifier.size(18.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(notification.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text(notification.message, style = MaterialTheme.typography.bodySmall, color = BDColors.OnSurfaceVariant)
                Text(com.buildingdecc.BuildDecisions.ui.screens.dashboard.formatTime(notification.createdAt),
                    style = MaterialTheme.typography.labelSmall, color = BDColors.Placeholder)
            }
            if (!notification.isRead) {
                Box(Modifier.size(8.dp).background(BDColors.Primary, CircleShape))
            }
        }
    }
}

// ─── Profile Screen ───────────────────────────────────────────────────────────
@Composable
fun ProfileScreen(viewModel: MainViewModel, onLogout: () -> Unit, onSettings: () -> Unit, onBack: () -> Unit) {
    val user = viewModel.getCurrentUser()
    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val scenarios by viewModel.scenarios.collectAsStateWithLifecycle()
    var showLogoutDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Scaffold(
        topBar = { BDTopBar("Profile", onBack = onBack) },
        containerColor = BDColors.Background
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
            // Profile Hero
            Box(
                modifier = Modifier.fillMaxWidth().background(BDColors.GradientPrimary).padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier.size(80.dp).background(Color.White.copy(0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            user?.name?.firstOrNull()?.toString()?.uppercase() ?: "U",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(user?.name ?: "User", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(user?.email ?: "", style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(0.8f))
                }
            }

            Spacer(Modifier.height(16.dp))

            // Stats
            Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Projects", "${projects.size}", Icons.Default.Folder, BDColors.Primary, Modifier.weight(1f))
                StatCard("Scenarios", "${scenarios.size}", Icons.Default.Layers, BDColors.Premium, Modifier.weight(1f))
            }

            Spacer(Modifier.height(16.dp))

            // Menu items
            Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp), RoundedCornerShape(16.dp),
                CardDefaults.cardColors(BDColors.Surface), elevation = CardDefaults.cardElevation(2.dp)) {
                Column {
                    ProfileMenuItem(Icons.Default.Settings, "Settings", BDColors.Primary, onClick = onSettings)
                    Divider(Modifier.padding(start = 56.dp), color = BDColors.Divider)
                    ProfileMenuItem(Icons.Default.Info, "Privacy Policy", BDColors.Standard, onClick = {
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://buillddecisions.com/privacy-policy.html")
                        )
                        context.startActivity(intent)
                    })
                    Divider(Modifier.padding(start = 56.dp), color = BDColors.Divider)
                    ProfileMenuItem(Icons.Default.ExitToApp, "Log Out", BDColors.Error, onClick = { showLogoutDialog = true })
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            icon = { Icon(Icons.Default.ExitToApp, null, tint = BDColors.Error) },
            title = { Text("Log Out?", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to log out?") },
            confirmButton = {
                Button(onClick = { viewModel.logout(); onLogout() }, colors = ButtonDefaults.buttonColors(containerColor = BDColors.Error)) { Text("Log Out") }
            },
            dismissButton = { TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel") } },
            shape = RoundedCornerShape(20.dp)
        )
    }
}

@Composable
fun ProfileMenuItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, color: Color, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(Modifier.size(40.dp).background(color.copy(0.1f), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = color, modifier = Modifier.size(22.dp))
        }
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Icon(Icons.Default.ChevronRight, null, tint = BDColors.Placeholder)
    }
}

// ─── Settings Screen ──────────────────────────────────────────────────────────
@Composable
fun SettingsScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { BDTopBar("Settings", onBack = onBack) },
        containerColor = BDColors.Background
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            SectionHeader("Units")
            Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp), RoundedCornerShape(14.dp),
                CardDefaults.cardColors(BDColors.Surface), elevation = CardDefaults.cardElevation(2.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Area Unit", style = MaterialTheme.typography.titleSmall, color = BDColors.OnSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AreaUnit.values().forEach { u ->
                            val isSelected = settings.areaUnit == u
                            FilterChip(selected = isSelected, onClick = { viewModel.updateSettings(settings.copy(areaUnit = u)) },
                                label = { Text(if (u == AreaUnit.SQUARE_METERS) "m²" else "ft²") },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = BDColors.Primary, selectedLabelColor = Color.White))
                        }
                    }
                }
            }

            SectionHeader("Currency")
            Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp), RoundedCornerShape(14.dp),
                CardDefaults.cardColors(BDColors.Surface), elevation = CardDefaults.cardElevation(2.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        CurrencyEnum.values().forEach { c ->
                            val isSelected = settings.currencyEnum == c
                            FilterChip(selected = isSelected, onClick = { viewModel.updateSettings(settings.copy(currencyEnum = c)) },
                                label = { Text(c.name) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = BDColors.Primary, selectedLabelColor = Color.White))
                        }
                    }
                }
            }

            SectionHeader("Notifications")
            Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp), RoundedCornerShape(14.dp),
                CardDefaults.cardColors(BDColors.Surface), elevation = CardDefaults.cardElevation(2.dp)) {
                Row(Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.Notifications, null, tint = BDColors.Primary)
                        Text("Enable Notifications", style = MaterialTheme.typography.bodyLarge)
                    }
                    Switch(checked = settings.notificationsEnabled, onCheckedChange = { viewModel.updateSettings(settings.copy(notificationsEnabled = it)) },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = BDColors.Primary))
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
