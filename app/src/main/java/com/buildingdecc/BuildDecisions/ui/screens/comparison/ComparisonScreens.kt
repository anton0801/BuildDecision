package com.buildingdecc.BuildDecisions.ui.screens.comparison

import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.buildingdecc.BuildDecisions.data.model.*
import com.buildingdecc.BuildDecisions.ui.screens.*
import com.buildingdecc.BuildDecisions.ui.theme.BDColors
import com.buildingdecc.BuildDecisions.viewmodel.MainViewModel

// ─── Comparison Screen ────────────────────────────────────────────────────────
@Composable
fun ComparisonScreen(
    viewModel: MainViewModel,
    roomId: String,
    onVisualCompare: () -> Unit,
    onDecision: () -> Unit,
    onBack: () -> Unit
) {
    val scenarios = viewModel.getScenariosForRoom(roomId)
    val room = viewModel.getRoomById(roomId)

    Scaffold(
        topBar = {
            BDTopBar("Comparison", room?.name ?: "", onBack = onBack, actions = {
                IconButton(onClick = onDecision) {
                    Icon(Icons.Default.EmojiEvents, null, tint = BDColors.Accent)
                }
            })
        },
        containerColor = BDColors.Background
    ) { padding ->
        if (scenarios.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                EmptyState(Icons.Default.CompareArrows, "Nothing to Compare", "Add at least 2 scenarios to compare them.")
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Visual Compare Banner
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = BDColors.Accent.copy(0.1f)),
                        border = BorderStroke(1.dp, BDColors.Accent.copy(0.3f)),
                        onClick = onVisualCompare
                    ) {
                        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ViewSidebar, null, tint = BDColors.Accent)
                                Text("Visual Side-by-Side Compare", style = MaterialTheme.typography.bodyMedium, color = BDColors.Accent, fontWeight = FontWeight.SemiBold)
                            }
                            Icon(Icons.Default.ChevronRight, null, tint = BDColors.Accent)
                        }
                    }
                }

                // Cost comparison
                item { ComparisonSection("Cost Comparison", Icons.Default.AttachMoney) }
                item {
                    CostComparisonChart(viewModel, scenarios)
                }

                // Timeline comparison
                item { ComparisonSection("Timeline Comparison", Icons.Default.Schedule) }
                item {
                    TimelineComparisonChart(viewModel, scenarios)
                }

                // Materials comparison
                item { ComparisonSection("Material Count", Icons.Default.Category) }
                item {
                    MaterialsComparisonChart(viewModel, scenarios)
                }

                // Complexity
                item { ComparisonSection("Complexity", Icons.Default.BarChart) }
                item {
                    ComplexityComparisonChart(scenarios)
                }

                // Detailed table
                item { ComparisonSection("Detailed Table", Icons.Default.TableChart) }
                item {
                    ComparisonTable(viewModel, scenarios)
                }

                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }
}

@Composable
fun ComparisonSection(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = BDColors.Primary, modifier = Modifier.size(18.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun CostComparisonChart(viewModel: MainViewModel, scenarios: List<Scenario>) {
    val costs = scenarios.map { viewModel.getTotalCostForScenario(it.id) }
    val maxCost = costs.maxOrNull() ?: 1.0

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = BDColors.Surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            scenarios.forEachIndexed { i, scenario ->
                val cost = costs[i]
                val progress by animateFloatAsState(
                    targetValue = if (maxCost > 0) (cost / maxCost).toFloat() else 0f,
                    animationSpec = tween(800, delayMillis = i * 150, easing = EaseOut),
                    label = "cost_bar_$i"
                )
                val (color, _) = scenarioColors(scenario.tier)
                Column {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            TierBadge(scenario.tier)
                            Text(scenario.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        }
                        Text(viewModel.formatCurrency(cost), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = color)
                    }
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                        color = color,
                        trackColor = color.copy(0.12f)
                    )
                }
            }
        }
    }
}

@Composable
fun TimelineComparisonChart(viewModel: MainViewModel, scenarios: List<Scenario>) {
    val maxDays = scenarios.maxOfOrNull { it.estimatedDays }?.toFloat() ?: 1f

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = BDColors.Surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            scenarios.forEachIndexed { i, scenario ->
                val (color, _) = scenarioColors(scenario.tier)
                val progress by animateFloatAsState(
                    targetValue = if (maxDays > 0) scenario.estimatedDays / maxDays else 0f,
                    animationSpec = tween(800, delayMillis = i * 150, easing = EaseOut),
                    label = "days_bar_$i"
                )
                Column {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(scenario.name, style = MaterialTheme.typography.bodyMedium)
                        Text("${scenario.estimatedDays} days", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = color)
                    }
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                        color = color, trackColor = color.copy(0.12f)
                    )
                }
            }
        }
    }
}

@Composable
fun MaterialsComparisonChart(viewModel: MainViewModel, scenarios: List<Scenario>) {
    val counts = scenarios.map { viewModel.getMaterialsForScenario(it.id).size }
    val max = counts.maxOrNull()?.toFloat() ?: 1f
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = BDColors.Surface), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            scenarios.forEachIndexed { i, scenario ->
                val (color, _) = scenarioColors(scenario.tier)
                val progress by animateFloatAsState(
                    targetValue = if (max > 0) counts[i] / max else 0f,
                    animationSpec = tween(800, delayMillis = i * 150, easing = EaseOut), label = "mat_$i"
                )
                Column {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(scenario.name, style = MaterialTheme.typography.bodyMedium)
                        Text("${counts[i]} items", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = color)
                    }
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)), color = color, trackColor = color.copy(0.12f))
                }
            }
        }
    }
}

@Composable
fun ComplexityComparisonChart(scenarios: List<Scenario>) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = BDColors.Surface), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            scenarios.forEach { scenario ->
                val (color, _) = scenarioColors(scenario.tier)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(scenario.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    ComplexityStars(scenario.complexity)
                    Spacer(Modifier.width(8.dp))
                    Text("${scenario.complexity}/5", style = MaterialTheme.typography.labelMedium, color = color, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ComparisonTable(viewModel: MainViewModel, scenarios: List<Scenario>) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = BDColors.Surface), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header row
            Row(Modifier.fillMaxWidth()) {
                Text("", modifier = Modifier.weight(1.2f))
                scenarios.forEach { s ->
                    val (color, _) = scenarioColors(s.tier)
                    Text(s.name.take(8), modifier = Modifier.weight(1f), textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
                }
            }
            Divider(Modifier.padding(vertical = 8.dp), color = BDColors.Divider)
            val rows = listOf(
                "Cost" to scenarios.map { viewModel.formatCurrency(viewModel.getTotalCostForScenario(it.id)) },
                "Days" to scenarios.map { "${it.estimatedDays}d" },
                "Budget" to scenarios.map { if (it.budget > 0) viewModel.formatCurrency(it.budget) else "—" },
                "Complexity" to scenarios.map { "${it.complexity}/5" },
                "Materials" to scenarios.map { "${viewModel.getMaterialsForScenario(it.id).size}" }
            )
            rows.forEachIndexed { i, (label, values) ->
                Row(
                    Modifier.fillMaxWidth().background(if (i % 2 == 0) BDColors.SurfaceVariant else Color.Transparent, RoundedCornerShape(6.dp)).padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1.2f), color = BDColors.OnSurfaceVariant)
                    values.forEachIndexed { j, v ->
                        Text(v, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

fun scenarioColors(tier: ScenarioTier): Pair<Color, Color> = when (tier) {
    ScenarioTier.BUDGET -> BDColors.Budget to BDColors.BudgetBg
    ScenarioTier.STANDARD -> BDColors.Standard to BDColors.StandardBg
    ScenarioTier.PREMIUM -> BDColors.Premium to BDColors.PremiumBg
    ScenarioTier.CUSTOM -> BDColors.Accent to Color(0xFFFFF8E6)
}

// ─── Visual Compare Screen ────────────────────────────────────────────────────
@Composable
fun VisualCompareScreen(
    viewModel: MainViewModel,
    roomId: String,
    onDecision: () -> Unit,
    onBack: () -> Unit
) {
    val scenarios = viewModel.getScenariosForRoom(roomId)
    Scaffold(
        topBar = { BDTopBar("Visual Compare", "Side by side", onBack = onBack, actions = {
            IconButton(onClick = onDecision) { Icon(Icons.Default.EmojiEvents, null, tint = BDColors.Accent) }
        })},
        containerColor = BDColors.Background
    ) { padding ->
        LazyRow(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(scenarios) { scenario ->
                VisualScenarioCard(viewModel, scenario, modifier = Modifier.width(280.dp).fillMaxHeight())
            }
        }
    }
}

@Composable
fun VisualScenarioCard(viewModel: MainViewModel, scenario: Scenario, modifier: Modifier = Modifier) {
    val materials = viewModel.getMaterialsForScenario(scenario.id)
    val tasks = viewModel.getTasksForScenario(scenario.id)
    val cost = viewModel.getTotalCostForScenario(scenario.id)
    val (accentColor, bgColor) = scenarioColors(scenario.tier)

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = BDColors.Surface),
        elevation = CardDefaults.cardElevation(4.dp),
        border = BorderStroke(1.5.dp, accentColor.copy(0.4f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
        ) {
            // Card Header
            Box(
                modifier = Modifier.fillMaxWidth().background(bgColor).padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    TierBadge(scenario.tier)
                    Spacer(Modifier.height(8.dp))
                    Text(scenario.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(12.dp))
                    Text(viewModel.formatCurrency(cost), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black, color = accentColor)
                    Text("Total Cost", style = MaterialTheme.typography.bodySmall, color = BDColors.OnSurfaceVariant)
                }
            }

            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Key stats
                VisualStat("Estimated Days", "${scenario.estimatedDays}", Icons.Default.Schedule, accentColor)
                VisualStat("Materials", "${materials.size}", Icons.Default.Category, accentColor)
                VisualStat("Tasks", "${tasks.size}", Icons.Default.Assignment, accentColor)
                if (scenario.budget > 0) {
                    VisualStat("Budget", viewModel.formatCurrency(scenario.budget), Icons.Default.AccountBalance, accentColor)
                }

                Divider(color = BDColors.Divider)

                // Complexity
                Column {
                    Text("Complexity", style = MaterialTheme.typography.bodySmall, color = BDColors.OnSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    ComplexityStars(scenario.complexity)
                }

                if (scenario.budget > 0) {
                    val pct = (cost / scenario.budget).toFloat()
                    BDProgressBar(pct.coerceAtMost(1f), if (pct > 1f) BDColors.Error else accentColor, "Budget Used")
                }

                // Top materials
                if (materials.isNotEmpty()) {
                    Divider(color = BDColors.Divider)
                    Text("Top Materials", style = MaterialTheme.typography.labelMedium, color = BDColors.OnSurfaceVariant)
                    materials.sortedByDescending { it.computedTotal() }.take(3).forEach { mat ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(mat.name, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            Text(viewModel.formatCurrency(mat.computedTotal()), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = accentColor)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VisualStat(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = color, modifier = Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.bodySmall, color = BDColors.OnSurfaceVariant)
        }
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

// ─── Decision Helper ──────────────────────────────────────────────────────────
@Composable
fun DecisionHelperScreen(
    viewModel: MainViewModel,
    roomId: String,
    onBack: () -> Unit
) {
    val scenarios = viewModel.getScenariosForRoom(roomId)
    val bestScenario = viewModel.getBestScenario(roomId)
    val room = viewModel.getRoomById(roomId)

    Scaffold(
        topBar = { BDTopBar("Decision Helper", room?.name ?: "", onBack = onBack) },
        containerColor = BDColors.Background
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (bestScenario != null) {
                val (accentColor, bgColor) = scenarioColors(bestScenario.tier)
                // Winner announcement
                var revealScale by remember { mutableFloatStateOf(0f) }
                LaunchedEffect(Unit) { revealScale = 1f }
                val animScale by animateFloatAsState(
                    targetValue = revealScale,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
                    label = "reveal"
                )

                Card(
                    modifier = Modifier.fillMaxWidth().padding(16.dp).scale(animScale),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = bgColor),
                    border = BorderStroke(2.dp, accentColor),
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.EmojiEvents, null, tint = BDColors.Accent, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Best Recommendation", style = MaterialTheme.typography.labelLarge, color = BDColors.OnSurfaceVariant, letterSpacing = 2.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(bestScenario.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(4.dp))
                        TierBadge(bestScenario.tier)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            viewModel.formatCurrency(viewModel.getTotalCostForScenario(bestScenario.id)),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Black,
                            color = accentColor
                        )
                        Text("Estimated Cost", style = MaterialTheme.typography.bodySmall, color = BDColors.OnSurfaceVariant)
                    }
                }

                // Why this scenario
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BDColors.Surface),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lightbulb, null, tint = BDColors.Accent, modifier = Modifier.size(20.dp))
                            Text("Why This Option?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        ReasonItem("Best cost-to-value ratio", "Optimized balance between materials and budget", BDColors.Budget)
                        ReasonItem("Manageable complexity", "Complexity level ${bestScenario.complexity}/5 is achievable", BDColors.Standard)
                        ReasonItem("Reasonable timeline", "${bestScenario.estimatedDays} days to complete", BDColors.Primary)
                    }
                }

                // Score table for all scenarios
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BDColors.Surface),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("All Options Ranked", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Divider(color = BDColors.Divider)
                        scenarios.sortedBy { s ->
                            val cost = viewModel.getTotalCostForScenario(s.id)
                            cost * 0.5 + s.complexity * 1000 + s.estimatedDays * 50
                        }.forEachIndexed { i, scenario ->
                            val isBest = scenario.id == bestScenario.id
                            val (c, bg) = scenarioColors(scenario.tier)
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .background(if (isBest) bg else Color.Transparent, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "#${i + 1}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isBest) c else BDColors.Placeholder
                                    )
                                    Column {
                                        Text(scenario.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        TierBadge(scenario.tier)
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(viewModel.formatCurrency(viewModel.getTotalCostForScenario(scenario.id)), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = c)
                                    if (isBest) {
                                        Text("✓ Recommended", style = MaterialTheme.typography.labelSmall, color = c)
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    EmptyState(Icons.Default.EmojiEvents, "No Scenarios Yet", "Add scenarios to get a recommendation.")
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
fun ReasonItem(title: String, description: String, color: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier.size(8.dp).offset(y = 6.dp).background(color, CircleShape)
        )
        Column {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(description, style = MaterialTheme.typography.bodySmall, color = BDColors.OnSurfaceVariant)
        }
    }
}
