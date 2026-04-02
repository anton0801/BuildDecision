package com.buildingdecc.BuildDecisions.ui.screens.dashboard

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildingdecc.BuildDecisions.data.model.*
import com.buildingdecc.BuildDecisions.ui.screens.*
import com.buildingdecc.BuildDecisions.ui.theme.BDColors
import com.buildingdecc.BuildDecisions.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onProjectsClick: () -> Unit,
    onRoomsClick: (String) -> Unit,
    onScenariosClick: (String, String) -> Unit,
    onNotifications: () -> Unit,
    onProfile: () -> Unit
) {
    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val scenarios by viewModel.scenarios.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val activities by viewModel.activities.collectAsStateWithLifecycle()
    val user = viewModel.getCurrentUser()
    val activeProject = projects.firstOrNull { it.isActive }
    val unreadCount = viewModel.getUnreadCount()

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(BDColors.Background),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // Header
        item {
            Box(
                modifier = Modifier.fillMaxWidth()
                    .background(BDColors.GradientPrimary)
                    .padding(horizontal = 20.dp)
                    .padding(top = 48.dp, bottom = 28.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Good ${getGreeting()},",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Text(
                            user?.name?.split(" ")?.firstOrNull() ?: "Builder",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BadgedBox(
                            badge = {
                                if (unreadCount > 0) {
                                    Badge(containerColor = BDColors.Accent) {
                                        Text("$unreadCount", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        ) {
                            IconButton(onClick = onNotifications) {
                                Icon(Icons.Outlined.Notifications, null, tint = Color.White)
                            }
                        }
                        IconButton(onClick = onProfile) {
                            Box(
                                modifier = Modifier.size(36.dp).background(Color.White.copy(alpha = 0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }

        // Quick Stats
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BDColors.GradientPrimary)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val activeScenarios = if (activeProject != null) viewModel.getScenariosForProject(activeProject.id).size else 0
                val pendingTasks = tasks.count { it.status == TaskStatus.PENDING }

                MiniStatCard("Projects", "${projects.size}", Icons.Default.Folder, BDColors.AccentLight, Modifier.weight(1f))
                MiniStatCard("Scenarios", "$activeScenarios", Icons.Default.Layers, Color(0xFFADD8E6), Modifier.weight(1f))
                MiniStatCard("Tasks", "$pendingTasks", Icons.Default.Assignment, Color(0xFFFFD700), Modifier.weight(1f))
            }
        }

        // Active Project Card
        item {
            SectionHeader("Active Project", "All Projects", onProjectsClick)
            if (activeProject != null) {
                ActiveProjectCard(viewModel, activeProject, onRoomsClick)
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BDColors.Surface)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Add, null, tint = BDColors.Primary, modifier = Modifier.size(32.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("No active project", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Create your first project to get started", style = MaterialTheme.typography.bodySmall, color = BDColors.OnSurfaceVariant)
                        Spacer(Modifier.height(12.dp))
                        BDButton("Create Project", onProjectsClick, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }

        // Scenarios Overview
        if (activeProject != null) {
            val projectScenarios = viewModel.getScenariosForProject(activeProject.id)
            if (projectScenarios.isNotEmpty()) {
                item { SectionHeader("Scenarios", "View All") }
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(projectScenarios) { scenario ->
                            ScenarioSummaryCard(viewModel, scenario)
                        }
                    }
                }
            }
        }

        // Recent Activity
        if (activities.isNotEmpty()) {
            item {
                SectionHeader("Recent Activity")
                activities.take(5).forEach { activity ->
                    ActivityItem(activity)
                }
            }
        }
    }
}

@Composable
fun ActiveProjectCard(viewModel: MainViewModel, project: Project, onRoomsClick: (String) -> Unit) {
    val rooms = viewModel.getRoomsForProject(project.id)
    val stats = viewModel.getProjectStats(project.id)

    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = BDColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        onClick = { onRoomsClick(project.id) }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(BDColors.GradientCard, RoundedCornerShape(20.dp))
                .padding(20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(project.name, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(project.type.name.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f))
                    }
                    Box(
                        modifier = Modifier.size(44.dp).background(Color.White.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.HomeWork, null, tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    ProjectStat("${rooms.size}", "Rooms", Color.White)
                    ProjectStat("${stats.totalScenarios}", "Scenarios", Color.White)
                    ProjectStat(viewModel.formatCurrency(stats.totalMaterialCost), "Est. Cost", BDColors.AccentLight)
                }
                Spacer(Modifier.height(12.dp))
                val taskProgress = if (stats.completedTasks + stats.pendingTasks > 0)
                    stats.completedTasks.toFloat() / (stats.completedTasks + stats.pendingTasks)
                else 0f
                BDProgressBar(taskProgress, Color.White.copy(alpha = 0.9f), "Task Progress")
            }
        }
    }
}

@Composable
fun ProjectStat(value: String, label: String, color: Color) {
    Column {
        Text(value, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f))
    }
}

@Composable
fun ScenarioSummaryCard(viewModel: MainViewModel, scenario: Scenario) {
    val cost = viewModel.getTotalCostForScenario(scenario.id)
    val (bgColor, textColor) = when (scenario.tier) {
        ScenarioTier.BUDGET -> BDColors.BudgetBg to BDColors.Budget
        ScenarioTier.STANDARD -> BDColors.StandardBg to BDColors.Standard
        ScenarioTier.PREMIUM -> BDColors.PremiumBg to BDColors.Premium
        ScenarioTier.CUSTOM -> Color(0xFFFFF8E6) to BDColors.Accent
    }

    Card(
        modifier = Modifier.width(160.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BDColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(modifier = Modifier.fillMaxWidth().background(bgColor, RoundedCornerShape(10.dp)).padding(10.dp),
                contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Layers, null, tint = textColor, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(scenario.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
            Spacer(Modifier.height(4.dp))
            Text(viewModel.formatCurrency(cost), style = MaterialTheme.typography.bodyMedium, color = textColor, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            TierBadge(scenario.tier)
        }
    }
}

@Composable
fun MiniStatCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, modifier: Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f))
    ) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
        }
    }
}

@Composable
fun ActivityItem(activity: ActivityRecord) {
    val icon = when (activity.type) {
        ActivityType.PROJECT_CREATED -> Icons.Default.FolderOpen
        ActivityType.ROOM_ADDED -> Icons.Default.MeetingRoom
        ActivityType.SCENARIO_CREATED -> Icons.Default.Layers
        ActivityType.MATERIAL_ADDED -> Icons.Default.Category
        ActivityType.TASK_COMPLETED -> Icons.Default.CheckCircle
        else -> Icons.Default.Info
    }
    val color = when (activity.type) {
        ActivityType.TASK_COMPLETED -> BDColors.Budget
        ActivityType.PROJECT_CREATED -> BDColors.Primary
        ActivityType.SCENARIO_CREATED -> BDColors.Premium
        else -> BDColors.Standard
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier.size(36.dp).background(color.copy(alpha = 0.12f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(activity.description, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
            Text(
                formatTime(activity.timestamp),
                style = MaterialTheme.typography.labelSmall,
                color = BDColors.Placeholder
            )
        }
    }
}

fun getGreeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> "morning"
        hour < 17 -> "afternoon"
        else -> "evening"
    }
}

fun formatTime(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    return when {
        diff < 60_000 -> "Just now"
        diff < 3_600_000 -> "${diff / 60_000}m ago"
        diff < 86_400_000 -> "${diff / 3_600_000}h ago"
        else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timestamp))
    }
}
