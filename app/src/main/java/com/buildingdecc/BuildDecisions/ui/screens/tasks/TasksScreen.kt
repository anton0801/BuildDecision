package com.buildingdecc.BuildDecisions.ui.screens.tasks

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
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TasksScreen(
    viewModel: MainViewModel,
    scenarioId: String,
    onAddTask: () -> Unit,
    onBack: () -> Unit
) {
    val scenario = viewModel.getScenarioById(scenarioId)
    val allTasks by viewModel.tasks.collectAsStateWithLifecycle()
    val tasks = allTasks.filter { it.scenarioId == scenarioId }
    var deleteTarget by remember { mutableStateOf<Task?>(null) }
    var filterStatus by remember { mutableStateOf<TaskStatus?>(null) }

    val filtered = if (filterStatus != null) tasks.filter { it.status == filterStatus } else tasks

    Scaffold(
        topBar = { BDTopBar("Tasks", scenario?.name ?: "", onBack = onBack) },
        floatingActionButton = { BDFAB(onAddTask) },
        containerColor = BDColors.Background
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            // Status filter chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = filterStatus == null,
                        onClick = { filterStatus = null },
                        label = { Text("All (${tasks.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BDColors.Primary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
                items(TaskStatus.values().toList()) { status ->
                    val count = tasks.count { it.status == status }
                    FilterChip(
                        selected = filterStatus == status,
                        onClick = { filterStatus = if (filterStatus == status) null else status },
                        label = { Text("${status.name.replace("_"," ").lowercase().replaceFirstChar { it.uppercase() }} ($count)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = statusColor(status),
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            if (filtered.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyState(Icons.Default.Assignment, "No Tasks",
                        "Add tasks to track your renovation work.",
                        action = if (filterStatus == null) ({ BDButton("Add Task", onAddTask) }) else null)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered.sortedBy { it.startDate }, key = { it.id }) { task ->
                        TaskCard(task,
                            onStatusChange = { newStatus -> viewModel.updateTask(task.copy(status = newStatus)) },
                            onDelete = { deleteTarget = task }
                        )
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }

    deleteTarget?.let { t ->
        DeleteConfirmDialog("Delete Task", "Remove '${t.title}'?",
            onConfirm = { viewModel.deleteTask(t.id); deleteTarget = null },
            onDismiss = { deleteTarget = null })
    }
}

@Composable
fun TaskCard(task: Task, onStatusChange: (TaskStatus) -> Unit, onDelete: () -> Unit) {
    var menuExpanded by remember { mutableStateOf(false) }
    val color = statusColor(task.status)
    val priorityColor = when (task.priority) {
        TaskPriority.CRITICAL -> BDColors.Error
        TaskPriority.HIGH -> BDColors.Warning
        TaskPriority.MEDIUM -> BDColors.Standard
        TaskPriority.LOW -> BDColors.Budget
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = BDColors.Surface),
        elevation = CardDefaults.cardElevation(2.dp),
        border = BorderStroke(1.dp, color.copy(0.3f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            val next = when (task.status) {
                                TaskStatus.PENDING -> TaskStatus.IN_PROGRESS
                                TaskStatus.IN_PROGRESS -> TaskStatus.COMPLETED
                                TaskStatus.COMPLETED -> TaskStatus.PENDING
                                TaskStatus.DELAYED -> TaskStatus.IN_PROGRESS
                            }
                            onStatusChange(next)
                        },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            when (task.status) {
                                TaskStatus.COMPLETED -> Icons.Default.CheckCircle
                                TaskStatus.IN_PROGRESS -> Icons.Default.PlayCircle
                                TaskStatus.DELAYED -> Icons.Default.Error
                                TaskStatus.PENDING -> Icons.Default.RadioButtonUnchecked
                            },
                            null, tint = color, modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(task.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        if (task.description.isNotEmpty()) {
                            Text(task.description, style = MaterialTheme.typography.bodySmall, color = BDColors.OnSurfaceVariant, maxLines = 2)
                        }
                    }
                }
                Box {
                    IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.MoreVert, null, tint = BDColors.Placeholder, modifier = Modifier.size(16.dp))
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        TaskStatus.values().forEach { s ->
                            DropdownMenuItem(text = { Text(s.name.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }) },
                                onClick = { onStatusChange(s); menuExpanded = false },
                                leadingIcon = { Box(Modifier.size(8.dp).background(statusColor(s), CircleShape)) })
                        }
                        Divider()
                        DropdownMenuItem(text = { Text("Delete", color = BDColors.Error) }, onClick = { onDelete(); menuExpanded = false }, leadingIcon = { Icon(Icons.Default.Delete, null, tint = BDColors.Error) })
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                // Status chip
                Box(Modifier.background(color.copy(0.12f), RoundedCornerShape(20.dp)).padding(horizontal = 8.dp, vertical = 3.dp)) {
                    Text(task.status.name.replace("_"," ").lowercase().replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelSmall, color = color)
                }
                // Priority chip
                Box(Modifier.background(priorityColor.copy(0.12f), RoundedCornerShape(20.dp)).padding(horizontal = 8.dp, vertical = 3.dp)) {
                    Text(task.priority.name.lowercase().replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelSmall, color = priorityColor)
                }
                if (task.startDate > 0) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Default.CalendarToday, null, tint = BDColors.Placeholder, modifier = Modifier.size(12.dp))
                        Text(SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(task.startDate)),
                            style = MaterialTheme.typography.labelSmall, color = BDColors.Placeholder)
                    }
                }
            }
        }
    }
}

fun statusColor(status: TaskStatus): Color = when (status) {
    TaskStatus.COMPLETED -> BDColors.Budget
    TaskStatus.IN_PROGRESS -> BDColors.Standard
    TaskStatus.DELAYED -> BDColors.Error
    TaskStatus.PENDING -> BDColors.OnSurfaceVariant
}

// ─── Add Task Screen ──────────────────────────────────────────────────────────
@Composable
fun AddTaskScreen(
    viewModel: MainViewModel,
    scenarioId: String,
    taskId: String? = null,
    onSaved: () -> Unit,
    onBack: () -> Unit
) {
    val scenario = viewModel.getScenarioById(scenarioId)
    val existing = taskId?.takeIf { it.isNotEmpty() }?.let { id -> viewModel.tasks.value.find { it.id == id } }
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var description by remember { mutableStateOf(existing?.description ?: "") }
    var priority by remember { mutableStateOf(existing?.priority ?: TaskPriority.MEDIUM) }
    var titleError by remember { mutableStateOf("") }

    Scaffold(
        topBar = { BDTopBar(if (existing != null) "Edit Task" else "Add Task", onBack = onBack) },
        containerColor = BDColors.Background
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = BDColors.Surface), elevation = CardDefaults.cardElevation(4.dp)) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    BDTextField(title, { title = it; titleError = "" }, "Task Title", leadingIcon = Icons.Default.Assignment, isError = titleError.isNotEmpty(), errorMessage = titleError)
                    BDTextField(description, { description = it }, "Description (optional)", leadingIcon = Icons.Default.Notes, singleLine = false)
                    Text("Priority", style = MaterialTheme.typography.titleSmall, color = BDColors.OnSurfaceVariant)
                    PrioritySelector(priority) { priority = it }
                }
            }
            Spacer(Modifier.weight(1f))
            BDButton(
                if (existing != null) "Save Changes" else "Add Task",
                onClick = {
                    if (title.isBlank()) { titleError = "Title is required" } else {
                        if (existing != null) {
                            viewModel.updateTask(existing.copy(title = title, description = description, priority = priority))
                        } else {
                            viewModel.addTask(scenarioId, scenario?.projectId ?: "", title.trim(), description, priority, System.currentTimeMillis(), System.currentTimeMillis())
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
fun PrioritySelector(selected: TaskPriority, onSelect: (TaskPriority) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TaskPriority.values().forEach { p ->
            val isSelected = selected == p
            val color = when (p) {
                TaskPriority.CRITICAL -> BDColors.Error
                TaskPriority.HIGH -> BDColors.Warning
                TaskPriority.MEDIUM -> BDColors.Standard
                TaskPriority.LOW -> BDColors.Budget
            }
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = if (isSelected) color.copy(0.15f) else BDColors.SurfaceVariant),
                border = if (isSelected) BorderStroke(1.5.dp, color) else null,
                onClick = { onSelect(p) }
            ) {
                Column(Modifier.padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(8.dp).background(color, CircleShape))
                    Spacer(Modifier.height(4.dp))
                    Text(p.name.lowercase().replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) color else BDColors.OnSurfaceVariant,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }
    }
}
