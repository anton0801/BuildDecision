package com.buildingdecc.BuildDecisions.ui.screens.rooms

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
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildingdecc.BuildDecisions.data.model.*
import com.buildingdecc.BuildDecisions.ui.screens.*
import com.buildingdecc.BuildDecisions.ui.theme.BDColors
import com.buildingdecc.BuildDecisions.viewmodel.MainViewModel

@Composable
fun RoomsScreen(
    viewModel: MainViewModel,
    projectId: String,
    onAddRoom: () -> Unit,
    onEditRoom: (String) -> Unit,
    onOpenScenarios: (String) -> Unit,
    onBack: () -> Unit
) {
    val project = viewModel.getProjectById(projectId)
    val allRooms by viewModel.rooms.collectAsStateWithLifecycle()
    val rooms = allRooms.filter { it.projectId == projectId }
    var deleteTarget by remember { mutableStateOf<Room?>(null) }

    Scaffold(
        topBar = { BDTopBar(project?.name ?: "Rooms", "Rooms", onBack = onBack) },
        floatingActionButton = { BDFAB(onAddRoom) },
        containerColor = BDColors.Background
    ) { padding ->
        if (rooms.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                EmptyState(
                    Icons.Default.MeetingRoom, "No Rooms Yet",
                    "Add rooms to start comparing renovation scenarios.",
                    action = { BDButton("Add Room", onAddRoom) }
                )
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(rooms, key = { it.id }) { room ->
                    RoomCard(viewModel, room,
                        onOpen = { onOpenScenarios(room.id) },
                        onEdit = { onEditRoom(room.id) },
                        onDelete = { deleteTarget = room }
                    )
                }
            }
        }
    }

    deleteTarget?.let { room ->
        DeleteConfirmDialog(
            "Delete Room", "Delete '${room.name}'? All scenarios will be removed.",
            onConfirm = { viewModel.deleteRoom(room.id); deleteTarget = null },
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
fun RoomCard(
    viewModel: MainViewModel,
    room: Room,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val scenarios = viewModel.getScenariosForRoom(room.id)
    var menuExpanded by remember { mutableStateOf(false) }
    val roomIcon = when (room.type) {
        RoomType.LIVING_ROOM -> Icons.Default.Weekend
        RoomType.BEDROOM -> Icons.Default.Bed
        RoomType.KITCHEN -> Icons.Default.Kitchen
        RoomType.BATHROOM -> Icons.Default.Bathtub
        RoomType.HALLWAY -> Icons.Default.CallMissedOutgoing
        RoomType.OFFICE -> Icons.Default.Computer
        RoomType.OTHER -> Icons.Default.MeetingRoom
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BDColors.Surface),
        elevation = CardDefaults.cardElevation(2.dp),
        onClick = onOpen
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier.size(54.dp).background(BDColors.PrimaryLight.copy(0.12f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(roomIcon, null, tint = BDColors.PrimaryLight, modifier = Modifier.size(28.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(room.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    room.type.name.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.bodySmall, color = BDColors.OnSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.SquareFoot, null, Modifier.size(13.dp), tint = BDColors.Placeholder)
                        Text(viewModel.formatArea(room.area), style = MaterialTheme.typography.labelSmall, color = BDColors.OnSurfaceVariant)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.Layers, null, Modifier.size(13.dp), tint = BDColors.Placeholder)
                        Text("${scenarios.size} scenarios", style = MaterialTheme.typography.labelSmall, color = BDColors.OnSurfaceVariant)
                    }
                }
            }
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(Icons.Default.MoreVert, null, tint = BDColors.OnSurfaceVariant)
                }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    DropdownMenuItem(text = { Text("Edit") }, onClick = { onEdit(); menuExpanded = false },
                        leadingIcon = { Icon(Icons.Default.Edit, null) })
                    DropdownMenuItem(text = { Text("Delete", color = BDColors.Error) }, onClick = { onDelete(); menuExpanded = false },
                        leadingIcon = { Icon(Icons.Default.Delete, null, tint = BDColors.Error) })
                }
            }
        }
    }
}

// ─── Add/Edit Room Screen ─────────────────────────────────────────────────────
@Composable
fun AddRoomScreen(
    viewModel: MainViewModel,
    projectId: String,
    roomId: String? = null,
    onSaved: () -> Unit,
    onBack: () -> Unit
) {
    val existingRoom = roomId?.takeIf { it.isNotEmpty() }?.let { id -> viewModel.rooms.value.find { it.id == id } }
    var name by remember { mutableStateOf(existingRoom?.name ?: "") }
    var area by remember { mutableStateOf(if (existingRoom != null) existingRoom.area.toString() else "") }
    var ceiling by remember { mutableStateOf(if (existingRoom != null) existingRoom.ceilingHeight.toString() else "2.7") }
    var selectedType by remember { mutableStateOf(existingRoom?.type ?: RoomType.LIVING_ROOM) }
    var nameError by remember { mutableStateOf("") }
    var areaError by remember { mutableStateOf("") }

    Scaffold(
        topBar = { BDTopBar(if (existingRoom != null) "Edit Room" else "Add Room", onBack = onBack) },
        containerColor = BDColors.Background
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp)
                .verticalScroll(androidx.compose.foundation.rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = BDColors.Surface),
                elevation = CardDefaults.cardElevation(4.dp)) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    BDTextField(name, { name = it; nameError = "" }, "Room Name", leadingIcon = Icons.Default.MeetingRoom, isError = nameError.isNotEmpty(), errorMessage = nameError)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        BDTextField(area, { area = it; areaError = "" }, "Area (m²)", leadingIcon = Icons.Default.SquareFoot,
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal,
                            isError = areaError.isNotEmpty(), errorMessage = areaError, modifier = Modifier.weight(1f))
                        BDTextField(ceiling, { ceiling = it }, "Ceiling (m)", leadingIcon = Icons.Default.Height,
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal, modifier = Modifier.weight(1f))
                    }
                    Text("Room Type", style = MaterialTheme.typography.titleSmall, color = BDColors.OnSurfaceVariant)
                    RoomTypeSelector(selectedType) { selectedType = it }
                }
            }
            Spacer(Modifier.weight(1f))
            BDButton(
                if (existingRoom != null) "Save Changes" else "Add Room",
                onClick = {
                    var valid = true
                    if (name.isBlank()) { nameError = "Name is required"; valid = false }
                    val areaVal = area.toDoubleOrNull()
                    if (areaVal == null || areaVal <= 0) { areaError = "Enter valid area"; valid = false }
                    if (valid) {
                        if (existingRoom != null) {
                            viewModel.updateRoom(existingRoom.copy(name = name, type = selectedType, area = areaVal!!, ceilingHeight = ceiling.toDoubleOrNull() ?: 2.7))
                        } else {
                            viewModel.addRoom(projectId, name.trim(), selectedType, areaVal!!, ceiling.toDoubleOrNull() ?: 2.7)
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
fun RoomTypeSelector(selected: RoomType, onSelect: (RoomType) -> Unit) {
    val types = listOf(
        RoomType.LIVING_ROOM to (Icons.Default.Weekend to "Living Room"),
        RoomType.BEDROOM to (Icons.Default.Bed to "Bedroom"),
        RoomType.KITCHEN to (Icons.Default.Kitchen to "Kitchen"),
        RoomType.BATHROOM to (Icons.Default.Bathtub to "Bathroom"),
        RoomType.HALLWAY to (Icons.Default.CallMissedOutgoing to "Hallway"),
        RoomType.OFFICE to (Icons.Default.Computer to "Office"),
        RoomType.OTHER to (Icons.Default.MeetingRoom to "Other")
    )
    val chunked = types.chunked(4)
    chunked.forEach { row ->
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            row.forEach { (type, pair) ->
                val (icon, label) = pair
                val isSelected = selected == type
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = if (isSelected) BDColors.Primary.copy(0.1f) else BDColors.SurfaceVariant),
                    border = if (isSelected) BorderStroke(1.5.dp, BDColors.Primary) else null,
                    onClick = { onSelect(type) }
                ) {
                    Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(icon, null, tint = if (isSelected) BDColors.Primary else BDColors.OnSurfaceVariant, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.height(2.dp))
                        Text(label, style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) BDColors.Primary else BDColors.OnSurfaceVariant,
                            maxLines = 1, softWrap = false)
                    }
                }
            }
            // fill remaining
            repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
        }
        Spacer(Modifier.height(8.dp))
    }
}


