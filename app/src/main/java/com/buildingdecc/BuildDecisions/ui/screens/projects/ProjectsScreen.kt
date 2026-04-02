package com.buildingdecc.BuildDecisions.ui.screens.projects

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
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildingdecc.BuildDecisions.data.model.*
import com.buildingdecc.BuildDecisions.ui.screens.*
import com.buildingdecc.BuildDecisions.ui.theme.BDColors
import com.buildingdecc.BuildDecisions.viewmodel.MainViewModel

@Composable
fun ProjectsScreen(
    viewModel: MainViewModel,
    onAddProject: () -> Unit,
    onEditProject: (String) -> Unit,
    onOpenRooms: (String) -> Unit,
    onBack: () -> Unit
) {
    val projects by viewModel.projects.collectAsStateWithLifecycle()
    var deleteTarget by remember { mutableStateOf<Project?>(null) }

    Scaffold(
        topBar = { BDTopBar("Projects", "${projects.size} total", onBack = onBack) },
        floatingActionButton = { BDFAB(onAddProject) },
        containerColor = BDColors.Background
    ) { padding ->
        if (projects.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                EmptyState(
                    Icons.Default.FolderOpen,
                    "No Projects Yet",
                    "Create your first renovation project to get started.",
                    action = { BDButton("Create Project", onAddProject) }
                )
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(projects, key = { it.id }) { project ->
                    ProjectCard(
                        viewModel = viewModel,
                        project = project,
                        onOpen = { onOpenRooms(project.id) },
                        onEdit = { onEditProject(project.id) },
                        onDelete = { deleteTarget = project },
                        onSetActive = { viewModel.setActiveProject(project.id) }
                    )
                }
            }
        }
    }

    deleteTarget?.let { project ->
        DeleteConfirmDialog(
            title = "Delete Project",
            message = "Delete '${project.name}'? This will remove all rooms, scenarios and materials.",
            onConfirm = { viewModel.deleteProject(project.id); deleteTarget = null },
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
fun ProjectCard(
    viewModel: MainViewModel,
    project: Project,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onSetActive: () -> Unit
) {
    val rooms = viewModel.getRoomsForProject(project.id)
    val scenarios = viewModel.getScenariosForProject(project.id)
    var menuExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = BDColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = if (project.isActive) 6.dp else 2.dp),
        onClick = onOpen,
        border = if (project.isActive) BorderStroke(2.dp, BDColors.Primary) else null
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier.size(48.dp)
                            .background(BDColors.Primary.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            when (project.type) {
                                ProjectType.APARTMENT -> Icons.Default.Apartment
                                ProjectType.HOUSE -> Icons.Default.House
                                ProjectType.OFFICE -> Icons.Default.Business
                                ProjectType.COMMERCIAL -> Icons.Default.Store
                                ProjectType.OTHER -> Icons.Default.HomeWork
                            },
                            null, tint = BDColors.Primary, modifier = Modifier.size(26.dp)
                        )
                    }
                    Column {
                        Text(project.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            project.type.name.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.bodySmall, color = BDColors.OnSurfaceVariant
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (project.isActive) {
                        Box(
                            modifier = Modifier.background(BDColors.Budget.copy(0.15f), RoundedCornerShape(20.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text("Active", style = MaterialTheme.typography.labelSmall, color = BDColors.Budget, fontWeight = FontWeight.Bold)
                        }
                    }
                    Box {
                        IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.MoreVert, null, tint = BDColors.OnSurfaceVariant)
                        }
                        DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                            if (!project.isActive) {
                                DropdownMenuItem(text = { Text("Set as Active") }, onClick = { onSetActive(); menuExpanded = false },
                                    leadingIcon = { Icon(Icons.Default.CheckCircle, null, tint = BDColors.Budget) })
                            }
                            DropdownMenuItem(text = { Text("Edit") }, onClick = { onEdit(); menuExpanded = false },
                                leadingIcon = { Icon(Icons.Default.Edit, null) })
                            DropdownMenuItem(text = { Text("Delete", color = BDColors.Error) }, onClick = { onDelete(); menuExpanded = false },
                                leadingIcon = { Icon(Icons.Default.Delete, null, tint = BDColors.Error) })
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Divider(color = BDColors.Divider)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                ProjectInfoChip(Icons.Default.MeetingRoom, "${rooms.size} Rooms")
                ProjectInfoChip(Icons.Default.Layers, "${scenarios.size} Scenarios")
                val cost = scenarios.sumOf { viewModel.getTotalCostForScenario(it.id) }
                if (cost > 0) ProjectInfoChip(Icons.Default.AttachMoney, viewModel.formatCurrency(cost))
            }
        }
    }
}

@Composable
fun ProjectInfoChip(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, null, tint = BDColors.OnSurfaceVariant, modifier = Modifier.size(14.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = BDColors.OnSurfaceVariant)
    }
}

// ─── Add/Edit Project Screen ──────────────────────────────────────────────────
@Composable
fun AddProjectScreen(
    viewModel: MainViewModel,
    projectId: String? = null,
    onSaved: () -> Unit,
    onBack: () -> Unit
) {
    val existingProject = projectId?.takeIf { it.isNotEmpty() }?.let { viewModel.getProjectById(it) }
    var name by remember { mutableStateOf(existingProject?.name ?: "") }
    var selectedType by remember { mutableStateOf(existingProject?.type ?: ProjectType.APARTMENT) }
    var nameError by remember { mutableStateOf("") }

    Scaffold(
        topBar = { BDTopBar(if (existingProject != null) "Edit Project" else "New Project", onBack = onBack) },
        containerColor = BDColors.Background
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = BDColors.Surface),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    BDTextField(
                        name, { name = it; nameError = "" }, "Project Name",
                        leadingIcon = Icons.Default.FolderOpen,
                        isError = nameError.isNotEmpty(), errorMessage = nameError
                    )
                    Text("Project Type", style = MaterialTheme.typography.titleSmall, color = BDColors.OnSurfaceVariant)
                    ProjectTypeGrid(selectedType) { selectedType = it }
                }
            }

            Spacer(Modifier.weight(1f))

            BDButton(
                if (existingProject != null) "Save Changes" else "Create Project",
                onClick = {
                    if (name.isBlank()) { nameError = "Name is required" } else {
                        if (existingProject != null) {
                            viewModel.updateProject(existingProject.copy(name = name, type = selectedType))
                        } else {
                            viewModel.addProject(name.trim(), selectedType)
                        }
                        onSaved()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                icon = Icons.Default.Check
            )
        }
    }
}

@Composable
fun ProjectTypeGrid(selected: ProjectType, onSelect: (ProjectType) -> Unit) {
    val types = listOf(
        ProjectType.APARTMENT to Icons.Default.Apartment,
        ProjectType.HOUSE to Icons.Default.House,
        ProjectType.OFFICE to Icons.Default.Business,
        ProjectType.COMMERCIAL to Icons.Default.Store,
        ProjectType.OTHER to Icons.Default.HomeWork
    )
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        types.chunked(3).forEachIndexed { rowIdx, row ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                row.forEach { (type, icon) ->
                    val isSelected = selected == type
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) BDColors.Primary.copy(0.1f) else BDColors.SurfaceVariant
                        ),
                        border = if (isSelected) BorderStroke(1.5.dp, BDColors.Primary) else null,
                        onClick = { onSelect(type) }
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(icon, null, tint = if (isSelected) BDColors.Primary else BDColors.OnSurfaceVariant, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.height(4.dp))
                            Text(
                                type.name.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) BDColors.Primary else BDColors.OnSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
