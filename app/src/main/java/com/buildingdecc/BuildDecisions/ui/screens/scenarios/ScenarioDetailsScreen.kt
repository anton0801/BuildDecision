package com.buildingdecc.BuildDecisions.ui.screens.scenarios

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.buildingdecc.BuildDecisions.data.model.*
import com.buildingdecc.BuildDecisions.ui.screens.*
import com.buildingdecc.BuildDecisions.ui.theme.BDColors
import com.buildingdecc.BuildDecisions.viewmodel.MainViewModel

@Composable
fun ScenarioDetailsScreen(
    viewModel: MainViewModel,
    scenarioId: String,
    onMaterials: () -> Unit,
    onTasks: () -> Unit,
    onCalculator: () -> Unit,
    onBack: () -> Unit
) {
    val scenario = viewModel.getScenarioById(scenarioId) ?: return
    val materials = viewModel.getMaterialsForScenario(scenarioId)
    val tasks = viewModel.getTasksForScenario(scenarioId)
    val totalCost = viewModel.getTotalCostForScenario(scenarioId)

    val (accentColor, bgColor) = when (scenario.tier) {
        ScenarioTier.BUDGET -> BDColors.Budget to BDColors.BudgetBg
        ScenarioTier.STANDARD -> BDColors.Standard to BDColors.StandardBg
        ScenarioTier.PREMIUM -> BDColors.Premium to BDColors.PremiumBg
        ScenarioTier.CUSTOM -> BDColors.Accent to Color(0xFFFFF8E6)
    }

    Scaffold(
        topBar = { BDTopBar(scenario.name, null, onBack = onBack) },
        containerColor = BDColors.Background
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Card
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = bgColor),
                border = BorderStroke(1.dp, accentColor.copy(0.3f))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            TierBadge(scenario.tier)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                viewModel.formatCurrency(totalCost),
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = accentColor
                            )
                            Text("Total Material Cost", style = MaterialTheme.typography.bodySmall, color = BDColors.OnSurfaceVariant)
                        }
                        Box(
                            modifier = Modifier.size(64.dp).background(accentColor.copy(0.15f), RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                when (scenario.tier) {
                                    ScenarioTier.BUDGET -> Icons.Default.Savings
                                    ScenarioTier.STANDARD -> Icons.Default.StarHalf
                                    ScenarioTier.PREMIUM -> Icons.Default.Stars
                                    ScenarioTier.CUSTOM -> Icons.Default.Tune
                                },
                                null, tint = accentColor, modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        InfoItem("Est. Days", "${scenario.estimatedDays}", Icons.Default.Schedule)
                        InfoItem("Materials", "${materials.size}", Icons.Default.Category)
                        InfoItem("Tasks", "${tasks.size}", Icons.Default.Assignment)
                    }
                    if (scenario.budget > 0) {
                        Spacer(Modifier.height(12.dp))
                        val progress = (totalCost / scenario.budget).toFloat()
                        BDProgressBar(
                            progress.coerceAtMost(1f),
                            if (progress > 1f) BDColors.Error else accentColor,
                            "Budget Used: ${viewModel.formatCurrency(totalCost)} / ${viewModel.formatCurrency(scenario.budget)}"
                        )
                    }
                    if (scenario.complexity > 0) {
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Complexity:", style = MaterialTheme.typography.bodySmall)
                            ComplexityStars(scenario.complexity)
                        }
                    }
                }
            }

            // Quick Actions
            Row(modifier = Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickActionCard("Materials", Icons.Default.Category, BDColors.Primary, Modifier.weight(1f), onMaterials)
                QuickActionCard("Calculator", Icons.Default.Calculate, BDColors.Accent, Modifier.weight(1f), onCalculator)
                QuickActionCard("Tasks", Icons.Default.Assignment, BDColors.Budget, Modifier.weight(1f), onTasks)
            }

            // Materials Preview
            if (materials.isNotEmpty()) {
                SectionHeader("Materials", "View All", onMaterials)
                materials.take(3).forEach { mat ->
                    MaterialListItem(viewModel, mat)
                }
            }

            // Tasks Preview
            if (tasks.isNotEmpty()) {
                SectionHeader("Tasks", "View All", onTasks)
                tasks.take(3).forEach { task ->
                    TaskListItem(task)
                }
            }

            if (scenario.notes.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = BDColors.SurfaceVariant)
                ) {
                    Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Notes, null, tint = BDColors.OnSurfaceVariant, modifier = Modifier.size(18.dp))
                        Text(scenario.notes, style = MaterialTheme.typography.bodyMedium, color = BDColors.OnSurfaceVariant)
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun InfoItem(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, null, modifier = Modifier.size(14.dp), tint = BDColors.OnSurfaceVariant)
        Column {
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = BDColors.Placeholder)
        }
    }
}

@Composable
fun QuickActionCard(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(0.1f)),
        border = BorderStroke(1.dp, color.copy(0.2f)),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun MaterialListItem(viewModel: MainViewModel, material: Material) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(36.dp).background(BDColors.Primary.copy(0.1f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Category, null, tint = BDColors.Primary, modifier = Modifier.size(18.dp))
            }
            Column {
                Text(material.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                Text("${material.quantity} ${material.unit}", style = MaterialTheme.typography.bodySmall, color = BDColors.OnSurfaceVariant)
            }
        }
        Text(viewModel.formatCurrency(material.computedTotal()), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = BDColors.Primary)
    }
}

@Composable
fun TaskListItem(task: Task) {
    val statusColor = when (task.status) {
        TaskStatus.COMPLETED -> BDColors.Budget
        TaskStatus.IN_PROGRESS -> BDColors.Standard
        TaskStatus.DELAYED -> BDColors.Error
        TaskStatus.PENDING -> BDColors.OnSurfaceVariant
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (task.status == TaskStatus.COMPLETED) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                null, tint = statusColor, modifier = Modifier.size(20.dp)
            )
            Text(task.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        }
        Box(modifier = Modifier.background(statusColor.copy(0.1f), RoundedCornerShape(20.dp)).padding(horizontal = 8.dp, vertical = 3.dp)) {
            Text(task.status.name.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.labelSmall, color = statusColor)
        }
    }
}
