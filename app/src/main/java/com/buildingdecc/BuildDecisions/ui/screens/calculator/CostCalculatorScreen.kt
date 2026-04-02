package com.buildingdecc.BuildDecisions.ui.screens.calculator

import androidx.compose.animation.core.*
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
fun CostCalculatorScreen(
    viewModel: MainViewModel,
    scenarioId: String,
    onBack: () -> Unit
) {
    val scenario = viewModel.getScenarioById(scenarioId) ?: return
    val materials = viewModel.getMaterialsForScenario(scenarioId)
    val totalMaterials = materials.sumOf { it.computedTotal() }

    // Additional cost inputs
    var laborRate by remember { mutableStateOf("") }
    var laborDays by remember { mutableStateOf(scenario.estimatedDays.toString()) }
    var contingency by remember { mutableStateOf("10") }
    var designFee by remember { mutableStateOf("") }
    var transportCost by remember { mutableStateOf("") }

    val laborCost = (laborRate.toDoubleOrNull() ?: 0.0) * (laborDays.toDoubleOrNull() ?: 0.0)
    val contingencyPct = (contingency.toDoubleOrNull() ?: 0.0) / 100.0
    val designCost = designFee.toDoubleOrNull() ?: 0.0
    val transport = transportCost.toDoubleOrNull() ?: 0.0
    val subtotal = totalMaterials + laborCost + designCost + transport
    val contingencyAmount = subtotal * contingencyPct
    val grandTotal = subtotal + contingencyAmount

    val animatedTotal by animateFloatAsState(
        targetValue = grandTotal.toFloat(),
        animationSpec = tween(600, easing = EaseOut),
        label = "total"
    )

    Scaffold(
        topBar = { BDTopBar("Cost Calculator", scenario.name, onBack = onBack) },
        containerColor = BDColors.Background
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Total Hero
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = BDColors.Primary)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Total Estimated Cost", style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(0.8f))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        viewModel.formatCurrency(animatedTotal.toDouble()),
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    if (scenario.budget > 0) {
                        Spacer(Modifier.height(8.dp))
                        val diff = grandTotal - scenario.budget
                        Text(
                            if (diff > 0) "Over budget by ${viewModel.formatCurrency(diff)}"
                            else "Under budget by ${viewModel.formatCurrency(-diff)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (diff > 0) Color(0xFFFFCDD2) else Color(0xFFC8E6C9)
                        )
                    }
                }
            }

            // Cost Breakdown
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BDColors.Surface),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Cost Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Divider(color = BDColors.Divider)

                    CostRow("Materials", totalMaterials, viewModel, BDColors.Primary, isSubtotal = false)

                    // Labor inputs
                    Text("Labor", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = BDColors.OnSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        BDTextField(laborRate, { laborRate = it }, "Rate/day", keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal, modifier = Modifier.weight(1f))
                        BDTextField(laborDays, { laborDays = it }, "Days", keyboardType = androidx.compose.ui.text.input.KeyboardType.Number, modifier = Modifier.weight(1f))
                    }
                    if (laborCost > 0) CostRow("Labor Total", laborCost, viewModel, BDColors.Standard, false)

                    BDTextField(designFee, { designFee = it }, "Design Fee", leadingIcon = Icons.Default.DesignServices, keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal)
                    BDTextField(transportCost, { transportCost = it }, "Transport/Delivery", leadingIcon = Icons.Default.LocalShipping, keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal)

                    Divider(color = BDColors.Divider)
                    CostRow("Subtotal", subtotal, viewModel, BDColors.OnSurface, false)

                    // Contingency
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Contingency %:", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        BDTextField(contingency, { contingency = it }, "", keyboardType = androidx.compose.ui.text.input.KeyboardType.Number, modifier = Modifier.width(80.dp))
                    }
                    if (contingencyAmount > 0) CostRow("Contingency", contingencyAmount, viewModel, BDColors.Warning, false)

                    Divider(thickness = 2.dp, color = BDColors.Primary.copy(0.3f))
                    CostRow("GRAND TOTAL", grandTotal, viewModel, BDColors.Primary, true)
                }
            }

            // Material breakdown by category
            if (materials.isNotEmpty()) {
                val grouped = materials.groupBy { it.category }
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BDColors.Surface),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Materials by Category", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Divider(color = BDColors.Divider)
                        grouped.forEach { (cat, items) ->
                            val catTotal = items.sumOf { it.computedTotal() }
                            val pct = if (totalMaterials > 0) catTotal / totalMaterials else 0.0
                            Column {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(
                                        cat.name.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() },
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(viewModel.formatCurrency(catTotal), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                }
                                Spacer(Modifier.height(3.dp))
                                BDProgressBar(pct.toFloat(), BDColors.PrimaryLight)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun CostRow(label: String, amount: Double, viewModel: MainViewModel, color: Color, isSubtotal: Boolean) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label,
            style = if (isSubtotal) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (isSubtotal) FontWeight.Bold else FontWeight.Normal
        )
        Text(viewModel.formatCurrency(amount),
            style = if (isSubtotal) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (isSubtotal) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = color
        )
    }
}
