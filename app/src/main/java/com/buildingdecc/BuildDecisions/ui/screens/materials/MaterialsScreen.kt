package com.buildingdecc.BuildDecisions.ui.screens.materials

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
fun MaterialsScreen(
    viewModel: MainViewModel,
    scenarioId: String,
    onAddMaterial: () -> Unit,
    onEditMaterial: (String) -> Unit,
    onBack: () -> Unit
) {
    val scenario = viewModel.getScenarioById(scenarioId)
    val allMaterials by viewModel.materials.collectAsStateWithLifecycle()
    val materials = allMaterials.filter { it.scenarioId == scenarioId }
    val totalCost = materials.sumOf { it.computedTotal() }
    var deleteTarget by remember { mutableStateOf<Material?>(null) }

    Scaffold(
        topBar = {
            BDTopBar(
                "Materials",
                scenario?.name ?: "Scenario",
                onBack = onBack,
                actions = {
                    if (materials.isNotEmpty()) {
                        Box(modifier = Modifier.padding(end = 8.dp)
                            .background(BDColors.Primary.copy(0.1f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                viewModel.formatCurrency(totalCost),
                                style = MaterialTheme.typography.labelLarge,
                                color = BDColors.Primary, fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = { BDFAB(onAddMaterial) },
        containerColor = BDColors.Background
    ) { padding ->
        if (materials.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                EmptyState(
                    Icons.Default.Category, "No Materials Yet",
                    "Add flooring, paint, tiles and other materials to calculate costs.",
                    action = { BDButton("Add Material", onAddMaterial) }
                )
            }
        } else {
            // Group by category
            val grouped = materials.groupBy { it.category }
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                grouped.forEach { (category, items) ->
                    item {
                        val categoryTotal = items.sumOf { it.computedTotal() }
                        CategoryHeader(category, viewModel.formatCurrency(categoryTotal))
                    }
                    items(items, key = { it.id }) { material ->
                        MaterialCard(viewModel, material,
                            onEdit = { onEditMaterial(material.id) },
                            onDelete = { deleteTarget = material }
                        )
                    }
                }
                item {
                    // Total Summary
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = BDColors.Primary.copy(0.08f)),
                        border = BorderStroke(1.dp, BDColors.Primary.copy(0.25f))
                    ) {
                        Row(
                            Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Total", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(viewModel.formatCurrency(totalCost), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = BDColors.Primary)
                        }
                    }
                }
            }
        }
    }

    deleteTarget?.let { mat ->
        DeleteConfirmDialog(
            "Delete Material", "Remove '${mat.name}' from this scenario?",
            onConfirm = { viewModel.deleteMaterial(mat.id); deleteTarget = null },
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
fun CategoryHeader(category: MaterialCategory, total: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(28.dp).background(BDColors.Primary.copy(0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(categoryIcon(category), null, tint = BDColors.Primary, modifier = Modifier.size(14.dp))
            }
            Text(
                category.name.replace("_", " ").lowercase().split(" ").joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } },
                style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold
            )
        }
        Text(total, style = MaterialTheme.typography.bodySmall, color = BDColors.Primary, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun MaterialCard(viewModel: MainViewModel, material: Material, onEdit: () -> Unit, onDelete: () -> Unit) {
    var menuExpanded by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BDColors.Surface),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier.size(42.dp).background(BDColors.SurfaceVariant, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(categoryIcon(material.category), null, tint = BDColors.Primary, modifier = Modifier.size(20.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(material.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    if (material.brand.isNotEmpty()) {
                        Text(material.brand, style = MaterialTheme.typography.bodySmall, color = BDColors.OnSurfaceVariant)
                    }
                    Text(
                        "${material.quantity} ${material.unit} × ${viewModel.formatCurrency(material.pricePerUnit)}",
                        style = MaterialTheme.typography.bodySmall, color = BDColors.Placeholder
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(viewModel.formatCurrency(material.computedTotal()), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = BDColors.Primary)
                Box {
                    IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.MoreVert, null, tint = BDColors.Placeholder, modifier = Modifier.size(18.dp))
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        DropdownMenuItem(text = { Text("Edit") }, onClick = { onEdit(); menuExpanded = false }, leadingIcon = { Icon(Icons.Default.Edit, null) })
                        DropdownMenuItem(text = { Text("Delete", color = BDColors.Error) }, onClick = { onDelete(); menuExpanded = false }, leadingIcon = { Icon(Icons.Default.Delete, null, tint = BDColors.Error) })
                    }
                }
            }
        }
    }
}

fun categoryIcon(category: MaterialCategory): androidx.compose.ui.graphics.vector.ImageVector = when (category) {
    MaterialCategory.FLOORING -> Icons.Default.GridOn
    MaterialCategory.WALL_COVERING -> Icons.Default.TableRows
    MaterialCategory.CEILING -> Icons.Default.Layers
    MaterialCategory.PLUMBING -> Icons.Default.WaterDrop
    MaterialCategory.ELECTRICAL -> Icons.Default.ElectricBolt
    MaterialCategory.FURNITURE -> Icons.Default.Chair
    MaterialCategory.LIGHTING -> Icons.Default.LightMode
    MaterialCategory.DOORS_WINDOWS -> Icons.Default.DoorFront
    MaterialCategory.PAINT -> Icons.Default.FormatPaint
    MaterialCategory.TILES -> Icons.Default.GridView
    MaterialCategory.OTHER -> Icons.Default.Category
}

// ─── Add/Edit Material ────────────────────────────────────────────────────────
@Composable
fun AddMaterialScreen(
    viewModel: MainViewModel,
    scenarioId: String,
    materialId: String? = null,
    onSaved: () -> Unit,
    onBack: () -> Unit
) {
    val existing = materialId?.takeIf { it.isNotEmpty() }?.let { id -> viewModel.materials.value.find { it.id == id } }
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var brand by remember { mutableStateOf(existing?.brand ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: MaterialCategory.OTHER) }
    var unit by remember { mutableStateOf(existing?.unit ?: "m²") }
    var quantity by remember { mutableStateOf(if (existing != null) existing.quantity.toString() else "") }
    var price by remember { mutableStateOf(if (existing != null) existing.pricePerUnit.toString() else "") }
    var supplier by remember { mutableStateOf(existing?.supplier ?: "") }
    var nameError by remember { mutableStateOf("") }

    Scaffold(
        topBar = { BDTopBar(if (existing != null) "Edit Material" else "Add Material", onBack = onBack) },
        containerColor = BDColors.Background
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = BDColors.Surface), elevation = CardDefaults.cardElevation(4.dp)) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    BDTextField(name, { name = it; nameError = "" }, "Material Name", leadingIcon = Icons.Default.Category, isError = nameError.isNotEmpty(), errorMessage = nameError)
                    BDTextField(brand, { brand = it }, "Brand (optional)", leadingIcon = Icons.Default.Verified)
                    Text("Category", style = MaterialTheme.typography.titleSmall, color = BDColors.OnSurfaceVariant)
                    CategorySelector(category) { category = it }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        BDTextField(quantity, { quantity = it }, "Quantity", keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal, modifier = Modifier.weight(1f))
                        UnitDropdown(unit, { unit = it }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        BDTextField(price, { price = it }, "Price/Unit", leadingIcon = Icons.Default.AttachMoney,
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal, modifier = Modifier.weight(1f))
                        val qty = quantity.toDoubleOrNull() ?: 0.0
                        val prc = price.toDoubleOrNull() ?: 0.0
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Text("Total", style = MaterialTheme.typography.bodySmall, color = BDColors.OnSurfaceVariant)
                            Text(viewModel.formatCurrency(qty * prc), style = MaterialTheme.typography.titleMedium, color = BDColors.Primary, fontWeight = FontWeight.Bold)
                        }
                    }
                    BDTextField(supplier, { supplier = it }, "Supplier (optional)", leadingIcon = Icons.Default.Store)
                }
            }
            Spacer(Modifier.height(8.dp))
            BDButton(
                if (existing != null) "Save Changes" else "Add Material",
                onClick = {
                    if (name.isBlank()) { nameError = "Name is required" } else {
                        if (existing != null) {
                            viewModel.updateMaterial(existing.copy(name = name, brand = brand, category = category,
                                unit = unit, quantity = quantity.toDoubleOrNull() ?: 0.0,
                                pricePerUnit = price.toDoubleOrNull() ?: 0.0, supplier = supplier))
                        } else {
                            viewModel.addMaterial(scenarioId, name.trim(), category, brand, unit,
                                quantity.toDoubleOrNull() ?: 0.0, price.toDoubleOrNull() ?: 0.0, supplier)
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
fun CategorySelector(selected: MaterialCategory, onSelect: (MaterialCategory) -> Unit) {
    val categories = MaterialCategory.values().toList()
    val rows = categories.chunked(4)
    rows.forEach { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            row.forEach { cat ->
                val isSelected = selected == cat
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = if (isSelected) BDColors.Primary.copy(0.1f) else BDColors.SurfaceVariant),
                    border = if (isSelected) BorderStroke(1.5.dp, BDColors.Primary) else null,
                    onClick = { onSelect(cat) }
                ) {
                    Column(Modifier.padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(categoryIcon(cat), null, tint = if (isSelected) BDColors.Primary else BDColors.Placeholder, modifier = Modifier.size(18.dp))
                        Text(
                            cat.name.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }.take(8),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) BDColors.Primary else BDColors.OnSurfaceVariant
                        )
                    }
                }
            }
            repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
        }
        Spacer(Modifier.height(6.dp))
    }
}

@Composable
fun UnitDropdown(unit: String, onUnitChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val units = listOf("m²", "m³", "m", "pcs", "kg", "L", "roll", "box", "set")
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, BDColors.Divider)
        ) {
            Text("Unit: $unit", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Default.ArrowDropDown, null)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            units.forEach { u ->
                DropdownMenuItem(text = { Text(u) }, onClick = { onUnitChange(u); expanded = false })
            }
        }
    }
}
