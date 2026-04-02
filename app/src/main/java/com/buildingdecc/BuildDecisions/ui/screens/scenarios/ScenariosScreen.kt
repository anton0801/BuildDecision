package com.buildingdecc.BuildDecisions.ui.screens.scenarios

import androidx.compose.animation.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildingdecc.BuildDecisions.data.model.*
import com.buildingdecc.BuildDecisions.ui.screens.*
import com.buildingdecc.BuildDecisions.ui.theme.BDColors
import com.buildingdecc.BuildDecisions.viewmodel.MainViewModel

@Composable
fun ScenariosScreen(
    viewModel: MainViewModel,
    roomId: String,
    projectId: String,
    onAddScenario: () -> Unit,
    onOpenDetails: (String) -> Unit,
    onCompare: () -> Unit,
    onDecision: () -> Unit,
    onBack: () -> Unit
) {
    val room = viewModel.getRoomById(roomId)
    val allScenarios by viewModel.scenarios.collectAsStateWithLifecycle()
    val scenarios = allScenarios.filter { it.roomId == roomId }
    var deleteTarget by remember { mutableStateOf<Scenario?>(null) }

    Scaffold(
        topBar = {
            BDTopBar(room?.name ?: "Scenarios", "${scenarios.size} scenarios", onBack = onBack,
                actions = {
                    if (scenarios.size >= 2) {
                        IconButton(onClick = onCompare) {
                            Icon(Icons.Default.CompareArrows, null, tint = BDColors.Primary)
                        }
                        IconButton(onClick = onDecision) {
                            Icon(Icons.Default.EmojiEvents, null, tint = BDColors.Accent)
                        }
                    }
                })
        },
        floatingActionButton = { BDFAB(onAddScenario) },
        containerColor = BDColors.Background
    ) { padding ->
        if (scenarios.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                EmptyState(
                    Icons.Default.Layers, "No Scenarios Yet",
                    "Create Budget, Standard, and Premium scenarios to compare options.",
                    action = { BDButton("Add Scenario", onAddScenario) }
                )
            }
        } else {
            Column(Modifier.fillMaxSize().padding(padding)) {
                if (scenarios.size >= 2) {
                    // Quick compare banner
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = BDColors.Primary.copy(0.08f)),
                        border = BorderStroke(1.dp, BDColors.Primary.copy(0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.Lightbulb, null, tint = BDColors.Accent, modifier = Modifier.size(20.dp))
                                Text("Ready to compare ${scenarios.size} scenarios", style = MaterialTheme.typography.bodySmall, color = BDColors.Primary)
                            }
                            TextButton(onClick = onCompare) {
                                Text("Compare", color = BDColors.Primary, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(scenarios, key = { it.id }) { scenario ->
                        ScenarioCard(viewModel, scenario,
                            onOpen = { onOpenDetails(scenario.id) },
                            onDelete = { deleteTarget = scenario }
                        )
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }

    deleteTarget?.let { s ->
        DeleteConfirmDialog(
            "Delete Scenario", "Delete '${s.name}'? Materials and tasks will be removed.",
            onConfirm = { viewModel.deleteScenario(s.id); deleteTarget = null },
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
fun ScenarioCard(
    viewModel: MainViewModel,
    scenario: Scenario,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    val cost = viewModel.getTotalCostForScenario(scenario.id)
    val materials = viewModel.getMaterialsForScenario(scenario.id)
    val tasks = viewModel.getTasksForScenario(scenario.id)
    var menuExpanded by remember { mutableStateOf(false) }

    val (accentColor, bgColor) = when (scenario.tier) {
        ScenarioTier.BUDGET -> BDColors.Budget to BDColors.BudgetBg
        ScenarioTier.STANDARD -> BDColors.Standard to BDColors.StandardBg
        ScenarioTier.PREMIUM -> BDColors.Premium to BDColors.PremiumBg
        ScenarioTier.CUSTOM -> BDColors.Accent to Color(0xFFFFF8E6)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = BDColors.Surface),
        elevation = CardDefaults.cardElevation(3.dp),
        onClick = onOpen
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(50.dp).background(bgColor, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            when (scenario.tier) {
                                ScenarioTier.BUDGET -> Icons.Default.Savings
                                ScenarioTier.STANDARD -> Icons.Default.StarHalf
                                ScenarioTier.PREMIUM -> Icons.Default.Stars
                                ScenarioTier.CUSTOM -> Icons.Default.Tune
                            },
                            null, tint = accentColor, modifier = Modifier.size(26.dp)
                        )
                    }
                    Column {
                        Text(scenario.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        TierBadge(scenario.tier)
                    }
                }
                Box {
                    IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.MoreVert, null, tint = BDColors.OnSurfaceVariant)
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        DropdownMenuItem(text = { Text("Open") }, onClick = { onOpen(); menuExpanded = false }, leadingIcon = { Icon(Icons.Default.OpenInNew, null) })
                        DropdownMenuItem(text = { Text("Delete", color = BDColors.Error) }, onClick = { onDelete(); menuExpanded = false }, leadingIcon = { Icon(Icons.Default.Delete, null, tint = BDColors.Error) })
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                ScenarioStat("Cost", viewModel.formatCurrency(cost), accentColor)
                ScenarioStat("Days", "${scenario.estimatedDays}", BDColors.OnSurfaceVariant)
                ScenarioStat("Materials", "${materials.size}", BDColors.OnSurfaceVariant)
                ScenarioStat("Tasks", "${tasks.size}", BDColors.OnSurfaceVariant)
            }
            if (scenario.budget > 0) {
                Spacer(Modifier.height(10.dp))
                val budgetUsed = if (scenario.budget > 0) (cost / scenario.budget).toFloat() else 0f
                BDProgressBar(
                    budgetUsed,
                    if (budgetUsed > 1f) BDColors.Error else accentColor,
                    "Budget: ${viewModel.formatCurrency(cost)} / ${viewModel.formatCurrency(scenario.budget)}"
                )
            }
            if (scenario.complexity > 0) {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Complexity:", style = MaterialTheme.typography.bodySmall, color = BDColors.OnSurfaceVariant)
                    ComplexityStars(scenario.complexity)
                }
            }
        }
    }
}

@Composable
fun ScenarioStat(label: String, value: String, valueColor: Color) {
    Column {
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = valueColor)
        Text(label, style = MaterialTheme.typography.labelSmall, color = BDColors.Placeholder)
    }
}

// ─── Add Scenario ─────────────────────────────────────────────────────────────
@Composable
fun AddScenarioScreen(
    viewModel: MainViewModel,
    roomId: String,
    projectId: String,
    scenarioId: String? = null,
    onSaved: () -> Unit,
    onBack: () -> Unit
) {
    val existing = scenarioId?.takeIf { it.isNotEmpty() }?.let { viewModel.getScenarioById(it) }
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var budget by remember { mutableStateOf(if (existing != null) existing.budget.toString() else "") }
    var days by remember { mutableStateOf(if (existing != null) existing.estimatedDays.toString() else "") }
    var complexity by remember { mutableIntStateOf(existing?.complexity ?: 3) }
    var tier by remember { mutableStateOf(existing?.tier ?: ScenarioTier.STANDARD) }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    var nameError by remember { mutableStateOf("") }

    Scaffold(
        topBar = { BDTopBar(if (existing != null) "Edit Scenario" else "New Scenario", onBack = onBack) },
        containerColor = BDColors.Background
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = BDColors.Surface),
                elevation = CardDefaults.cardElevation(4.dp)) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    BDTextField(name, { name = it; nameError = "" }, "Scenario Name", leadingIcon = Icons.Default.Layers,
                        isError = nameError.isNotEmpty(), errorMessage = nameError)

                    Text("Tier", style = MaterialTheme.typography.titleSmall, color = BDColors.OnSurfaceVariant)
                    TierSelector(tier) { tier = it }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        BDTextField(budget, { budget = it }, "Budget", leadingIcon = Icons.Default.AttachMoney,
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal, modifier = Modifier.weight(1f))
                        BDTextField(days, { days = it }, "Est. Days", leadingIcon = Icons.Default.CalendarToday,
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Number, modifier = Modifier.weight(1f))
                    }

                    Text("Complexity: $complexity/5", style = MaterialTheme.typography.titleSmall, color = BDColors.OnSurfaceVariant)
                    Slider(
                        value = complexity.toFloat(), onValueChange = { complexity = it.toInt() },
                        valueRange = 1f..5f, steps = 3,
                        colors = SliderDefaults.colors(thumbColor = BDColors.Primary, activeTrackColor = BDColors.Primary)
                    )

                    BDTextField(notes, { notes = it }, "Notes (optional)", leadingIcon = Icons.Default.Notes, singleLine = false)
                }
            }
            Spacer(Modifier.height(8.dp))
            BDButton(
                if (existing != null) "Save Changes" else "Create Scenario",
                onClick = {
                    if (name.isBlank()) { nameError = "Name is required" } else {
                        if (existing != null) {
                            viewModel.updateScenario(existing.copy(name = name, tier = tier,
                                budget = budget.toDoubleOrNull() ?: 0.0,
                                estimatedDays = days.toIntOrNull() ?: 0,
                                complexity = complexity, notes = notes))
                        } else {
                            viewModel.addScenario(roomId, projectId, name.trim(), tier,
                                budget.toDoubleOrNull() ?: 0.0,
                                days.toIntOrNull() ?: 0, complexity)
                        }
                        onSaved()
                    }
                },
                modifier = Modifier.fillMaxWidth(), icon = Icons.Default.Check
            )
        }
    }
}

@Composable
fun TierSelector(selected: ScenarioTier, onSelect: (ScenarioTier) -> Unit) {
    val tiers = listOf(ScenarioTier.BUDGET, ScenarioTier.STANDARD, ScenarioTier.PREMIUM, ScenarioTier.CUSTOM)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        tiers.forEach { t ->
            val isSelected = selected == t
            val (color, bg) = when (t) {
                ScenarioTier.BUDGET -> BDColors.Budget to BDColors.BudgetBg
                ScenarioTier.STANDARD -> BDColors.Standard to BDColors.StandardBg
                ScenarioTier.PREMIUM -> BDColors.Premium to BDColors.PremiumBg
                ScenarioTier.CUSTOM -> BDColors.Accent to Color(0xFFFFF8E6)
            }
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = if (isSelected) bg else BDColors.SurfaceVariant),
                border = if (isSelected) BorderStroke(1.5.dp, color) else null,
                onClick = { onSelect(t) }
            ) {
                Column(modifier = Modifier.padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        t.name.lowercase().replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) color else BDColors.OnSurfaceVariant,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}
