package com.buildingdecc.BuildDecisions.ui.screens.shopping

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildingdecc.BuildDecisions.data.model.*
import com.buildingdecc.BuildDecisions.ui.screens.*
import com.buildingdecc.BuildDecisions.ui.theme.BDColors
import com.buildingdecc.BuildDecisions.viewmodel.MainViewModel

@Composable
fun ShoppingScreen(
    viewModel: MainViewModel,
    projectId: String,
    onAddItem: () -> Unit,
    onEditItem: (String) -> Unit,
    onBack: () -> Unit
) {
    val allShopping by viewModel.shopping.collectAsStateWithLifecycle()
    val items = allShopping.filter { it.projectId == projectId }
    val purchased = items.filter { it.isPurchased }
    val pending = items.filter { !it.isPurchased }
    val totalEstimated = items.sumOf { it.estimatedPrice * it.quantity }
    var deleteTarget by remember { mutableStateOf<ShoppingItem?>(null) }
    var showPurchased by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            BDTopBar("Shopping List", "${purchased.size}/${items.size} purchased", onBack = onBack,
                actions = {
                    if (items.isNotEmpty()) {
                        Box(modifier = Modifier.padding(end = 8.dp)
                            .background(BDColors.Budget.copy(0.12f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(viewModel.formatCurrency(totalEstimated),
                                style = MaterialTheme.typography.labelLarge, color = BDColors.Budget, fontWeight = FontWeight.Bold)
                        }
                    }
                })
        },
        floatingActionButton = { BDFAB(onAddItem, Icons.Default.AddShoppingCart) },
        containerColor = BDColors.Background
    ) { padding ->
        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                EmptyState(Icons.Default.ShoppingCart, "Shopping List Empty",
                    "Add materials and items you need to purchase for your renovation.",
                    action = { BDButton("Add Item", onAddItem, icon = Icons.Default.Add) })
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Progress summary
                item {
                    val progress = if (items.isNotEmpty()) purchased.size.toFloat() / items.size else 0f
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = BDColors.Surface),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Shopping Progress", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text("${(progress * 100).toInt()}%", color = BDColors.Budget, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(8.dp))
                            BDProgressBar(progress, BDColors.Budget)
                            Spacer(Modifier.height(4.dp))
                            Text("${purchased.size} of ${items.size} items purchased",
                                style = MaterialTheme.typography.bodySmall, color = BDColors.OnSurfaceVariant)
                        }
                    }
                }

                // Pending items
                if (pending.isNotEmpty()) {
                    item { SectionHeader("To Buy (${pending.size})") }
                    items(pending, key = { it.id }) { item ->
                        ShoppingItemCard(viewModel, item,
                            onToggle = { viewModel.toggleShoppingItemPurchased(item) },
                            onEdit = { onEditItem(item.id) },
                            onDelete = { deleteTarget = item }
                        )
                    }
                }

                // Purchased items
                if (purchased.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { showPurchased = !showPurchased }.padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Purchased (${purchased.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = BDColors.Budget)
                            Icon(if (showPurchased) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null, tint = BDColors.OnSurfaceVariant)
                        }
                    }
                    if (showPurchased) {
                        items(purchased, key = { it.id }) { item ->
                            ShoppingItemCard(viewModel, item,
                                onToggle = { viewModel.toggleShoppingItemPurchased(item) },
                                onEdit = { onEditItem(item.id) },
                                onDelete = { deleteTarget = item }
                            )
                        }
                    }
                }

                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }

    deleteTarget?.let { item ->
        DeleteConfirmDialog(
            "Remove Item", "Remove '${item.name}' from shopping list?",
            onConfirm = { viewModel.deleteShoppingItem(item.id); deleteTarget = null },
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
fun ShoppingItemCard(
    viewModel: MainViewModel,
    item: ShoppingItem,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (item.isPurchased) BDColors.Budget.copy(0.05f) else BDColors.Surface
        ),
        elevation = CardDefaults.cardElevation(if (item.isPurchased) 0.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Checkbox(
                checked = item.isPurchased,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(checkedColor = BDColors.Budget, uncheckedColor = BDColors.Divider)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    item.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (item.isPurchased) TextDecoration.LineThrough else null,
                    color = if (item.isPurchased) BDColors.Placeholder else BDColors.OnSurface
                )
                Text(
                    "${item.quantity} ${item.unit}" + if (item.store.isNotEmpty()) " · ${item.store}" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = BDColors.OnSurfaceVariant
                )
            }
            if (item.estimatedPrice > 0) {
                Text(
                    viewModel.formatCurrency(item.estimatedPrice * item.quantity),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (item.isPurchased) BDColors.Budget else BDColors.Primary
                )
            }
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

// ─── Add Shopping Item ────────────────────────────────────────────────────────
@Composable
fun AddShoppingItemScreen(
    viewModel: MainViewModel,
    projectId: String,
    itemId: String? = null,
    onSaved: () -> Unit,
    onBack: () -> Unit
) {
    val existing = itemId?.takeIf { it.isNotEmpty() }?.let { id -> viewModel.shopping.value.find { it.id == id } }
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var quantity by remember { mutableStateOf(if (existing != null) existing.quantity.toString() else "1") }
    var unit by remember { mutableStateOf(existing?.unit ?: "pcs") }
    var price by remember { mutableStateOf(if (existing != null) existing.estimatedPrice.toString() else "") }
    var store by remember { mutableStateOf(existing?.store ?: "") }
    var nameError by remember { mutableStateOf("") }

    Scaffold(
        topBar = { BDTopBar(if (existing != null) "Edit Item" else "Add Item", onBack = onBack) },
        containerColor = BDColors.Background
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = BDColors.Surface), elevation = CardDefaults.cardElevation(4.dp)) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    BDTextField(name, { name = it; nameError = "" }, "Item Name", leadingIcon = Icons.Default.ShoppingCart, isError = nameError.isNotEmpty(), errorMessage = nameError)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        BDTextField(quantity, { quantity = it }, "Quantity", keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal, modifier = Modifier.weight(1f))
                        BDTextField(unit, { unit = it }, "Unit", modifier = Modifier.weight(1f))
                    }
                    BDTextField(price, { price = it }, "Est. Price (per unit)", leadingIcon = Icons.Default.AttachMoney, keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal)
                    BDTextField(store, { store = it }, "Store (optional)", leadingIcon = Icons.Default.Store)
                }
            }
            Spacer(Modifier.weight(1f))
            BDButton(
                if (existing != null) "Save Changes" else "Add to List",
                onClick = {
                    if (name.isBlank()) { nameError = "Name is required" } else {
                        if (existing != null) {
                            viewModel.updateShoppingItem(existing.copy(name = name, quantity = quantity.toDoubleOrNull() ?: 1.0, unit = unit, estimatedPrice = price.toDoubleOrNull() ?: 0.0, store = store))
                        } else {
                            viewModel.addShoppingItem(projectId, "", name.trim(), quantity.toDoubleOrNull() ?: 1.0, unit, price.toDoubleOrNull() ?: 0.0)
                        }
                        onSaved()
                    }
                },
                modifier = Modifier.fillMaxWidth(), icon = Icons.Default.Check
            )
        }
    }
}
