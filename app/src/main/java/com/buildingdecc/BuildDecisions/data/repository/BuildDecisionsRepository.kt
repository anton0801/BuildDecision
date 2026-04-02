package com.buildingdecc.BuildDecisions.data.repository

import android.content.Context
import com.buildingdecc.BuildDecisions.data.model.*
import com.buildingdecc.BuildDecisions.data.preferences.PreferencesManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class BuildDecisionsRepository(context: Context) {

    private val prefs = PreferencesManager(context)

    // ── Reactive Flows ────────────────────────────────────────────────────────
    private val _projects = MutableStateFlow(prefs.getProjects())
    val projects: StateFlow<List<Project>> = _projects.asStateFlow()

    private val _rooms = MutableStateFlow(prefs.getRooms())
    val rooms: StateFlow<List<Room>> = _rooms.asStateFlow()

    private val _scenarios = MutableStateFlow(prefs.getScenarios())
    val scenarios: StateFlow<List<Scenario>> = _scenarios.asStateFlow()

    private val _materials = MutableStateFlow(prefs.getMaterials())
    val materials: StateFlow<List<Material>> = _materials.asStateFlow()

    private val _tasks = MutableStateFlow(prefs.getTasks())
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()

    private val _shopping = MutableStateFlow(prefs.getShoppingItems())
    val shopping: StateFlow<List<ShoppingItem>> = _shopping.asStateFlow()

    private val _activities = MutableStateFlow(prefs.getActivities())
    val activities: StateFlow<List<ActivityRecord>> = _activities.asStateFlow()

    private val _notifications = MutableStateFlow(prefs.getNotifications())
    val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

    private val _settings = MutableStateFlow(prefs.getSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    // ── Auth ─────────────────────────────────────────────────────────────────
    fun isLoggedIn() = prefs.isLoggedIn()
    fun getCurrentUser() = prefs.getCurrentUser()
    fun isOnboardingDone() = prefs.isOnboardingDone()
    fun setOnboardingDone() = prefs.setOnboardingDone()

    fun register(name: String, email: String, password: String): Result<User> {
        if (prefs.findUserByEmail(email) != null) return Result.failure(Exception("Email already exists"))
        val user = User(name = name, email = email, password = password)
        prefs.saveUser(user)
        prefs.saveCurrentUser(user)
        return Result.success(user)
    }

    fun login(email: String, password: String): Result<User> {
        val user = prefs.findUserByEmail(email) ?: return Result.failure(Exception("User not found"))
        if (user.password != password) return Result.failure(Exception("Incorrect password"))
        prefs.saveCurrentUser(user)
        return Result.success(user)
    }

    fun logout() = prefs.clearCurrentUser()

    // ── Projects ─────────────────────────────────────────────────────────────
    fun addProject(project: Project): Project {
        prefs.saveProject(project)
        _projects.value = prefs.getProjects()
        logActivity(ActivityType.PROJECT_CREATED, "Project '${project.name}' created", project.id)
        return project
    }

    fun updateProject(project: Project) {
        prefs.saveProject(project.copy(updatedAt = System.currentTimeMillis()))
        _projects.value = prefs.getProjects()
        logActivity(ActivityType.PROJECT_UPDATED, "Project '${project.name}' updated", project.id)
    }

    fun deleteProject(id: String) {
        prefs.deleteProject(id)
        _projects.value = prefs.getProjects()
    }

    fun setActiveProject(projectId: String) {
        val updated = prefs.getProjects().map { it.copy(isActive = it.id == projectId) }
        updated.forEach { prefs.saveProject(it) }
        _projects.value = prefs.getProjects()
    }

    fun getActiveProject() = _projects.value.firstOrNull { it.isActive }

    // ── Rooms ─────────────────────────────────────────────────────────────────
    fun addRoom(room: Room): Room {
        prefs.saveRoom(room)
        _rooms.value = prefs.getRooms()
        logActivity(ActivityType.ROOM_ADDED, "Room '${room.name}' added", room.id)
        return room
    }

    fun updateRoom(room: Room) {
        prefs.saveRoom(room)
        _rooms.value = prefs.getRooms()
    }

    fun deleteRoom(id: String) {
        prefs.deleteRoom(id)
        _rooms.value = prefs.getRooms()
    }

    fun getRoomsForProject(projectId: String) = _rooms.value.filter { it.projectId == projectId }

    // ── Scenarios ─────────────────────────────────────────────────────────────
    fun addScenario(scenario: Scenario): Scenario {
        prefs.saveScenario(scenario)
        _scenarios.value = prefs.getScenarios()
        logActivity(ActivityType.SCENARIO_CREATED, "Scenario '${scenario.name}' created", scenario.id)
        return scenario
    }

    fun updateScenario(scenario: Scenario) {
        prefs.saveScenario(scenario)
        _scenarios.value = prefs.getScenarios()
    }

    fun deleteScenario(id: String) {
        prefs.deleteScenario(id)
        _scenarios.value = prefs.getScenarios()
    }

    fun getScenariosForRoom(roomId: String) = _scenarios.value.filter { it.roomId == roomId }
    fun getScenariosForProject(projectId: String) = _scenarios.value.filter { it.projectId == projectId }

    // ── Materials ─────────────────────────────────────────────────────────────
    fun addMaterial(material: Material): Material {
        prefs.saveMaterial(material)
        _materials.value = prefs.getMaterials()
        logActivity(ActivityType.MATERIAL_ADDED, "Material '${material.name}' added", material.id)
        return material
    }

    fun updateMaterial(material: Material) {
        prefs.saveMaterial(material)
        _materials.value = prefs.getMaterials()
    }

    fun deleteMaterial(id: String) {
        prefs.deleteMaterial(id)
        _materials.value = prefs.getMaterials()
    }

    fun getMaterialsForScenario(scenarioId: String) = _materials.value.filter { it.scenarioId == scenarioId }

    fun getTotalCostForScenario(scenarioId: String): Double =
        getMaterialsForScenario(scenarioId).sumOf { it.computedTotal() }

    // ── Tasks ─────────────────────────────────────────────────────────────────
    fun addTask(task: Task): Task {
        prefs.saveTask(task)
        _tasks.value = prefs.getTasks()
        logActivity(ActivityType.TASK_CREATED, "Task '${task.title}' created", task.id)
        return task
    }

    fun updateTask(task: Task) {
        prefs.saveTask(task)
        _tasks.value = prefs.getTasks()
        if (task.status == TaskStatus.COMPLETED)
            logActivity(ActivityType.TASK_COMPLETED, "Task '${task.title}' completed", task.id)
    }

    fun deleteTask(id: String) {
        prefs.deleteTask(id)
        _tasks.value = prefs.getTasks()
    }

    fun getTasksForScenario(scenarioId: String) = _tasks.value.filter { it.scenarioId == scenarioId }
    fun getTasksForProject(projectId: String) = _tasks.value.filter { it.projectId == projectId }

    // ── Shopping ─────────────────────────────────────────────────────────────
    fun addShoppingItem(item: ShoppingItem): ShoppingItem {
        prefs.saveShoppingItem(item)
        _shopping.value = prefs.getShoppingItems()
        logActivity(ActivityType.SHOPPING_ITEM_ADDED, "'${item.name}' added to shopping", item.id)
        return item
    }

    fun updateShoppingItem(item: ShoppingItem) {
        prefs.saveShoppingItem(item)
        _shopping.value = prefs.getShoppingItems()
    }

    fun deleteShoppingItem(id: String) {
        prefs.deleteShoppingItem(id)
        _shopping.value = prefs.getShoppingItems()
    }

    fun getShoppingForProject(projectId: String) = _shopping.value.filter { it.projectId == projectId }

    // ── Settings ─────────────────────────────────────────────────────────────
    fun updateSettings(settings: AppSettings) {
        prefs.saveSettings(settings)
        _settings.value = settings
    }

    // ── Notifications ─────────────────────────────────────────────────────────
    fun addNotification(notification: AppNotification) {
        prefs.saveNotification(notification)
        _notifications.value = prefs.getNotifications()
    }

    fun markNotificationRead(id: String) {
        prefs.markNotificationRead(id)
        _notifications.value = prefs.getNotifications()
    }

    fun markAllNotificationsRead() {
        prefs.markAllNotificationsRead()
        _notifications.value = prefs.getNotifications()
    }

    fun getUnreadCount() = _notifications.value.count { !it.isRead }

    // ── Activity ─────────────────────────────────────────────────────────────
    private fun logActivity(type: ActivityType, description: String, entityId: String) {
        val record = ActivityRecord(type = type, description = description, entityId = entityId)
        prefs.addActivity(record)
        _activities.value = prefs.getActivities()
    }

    // ── Decision Helper ───────────────────────────────────────────────────────
    fun getBestScenario(roomId: String): Scenario? {
        val scenarioList = getScenariosForRoom(roomId)
        if (scenarioList.isEmpty()) return null
        return scenarioList.minByOrNull { scenario ->
            val cost = getTotalCostForScenario(scenario.id)
            val complexity = scenario.complexity.toDouble()
            val days = scenario.estimatedDays.toDouble()
            // Score: lower is better — weighted combination
            cost * 0.5 + complexity * 1000 + days * 50
        }
    }

    // ── Report Stats ─────────────────────────────────────────────────────────
    data class ProjectStats(
        val totalProjects: Int,
        val totalRooms: Int,
        val totalScenarios: Int,
        val totalMaterialCost: Double,
        val completedTasks: Int,
        val pendingTasks: Int,
        val shoppingItemsPurchased: Int,
        val shoppingItemsPending: Int
    )

    fun getProjectStats(projectId: String): ProjectStats {
        val rooms = getRoomsForProject(projectId)
        val scenarios = getScenariosForProject(projectId)
        val tasks = getTasksForProject(projectId)
        val shopping = getShoppingForProject(projectId)
        val allMaterials = scenarios.flatMap { getMaterialsForScenario(it.id) }
        return ProjectStats(
            totalProjects = _projects.value.size,
            totalRooms = rooms.size,
            totalScenarios = scenarios.size,
            totalMaterialCost = allMaterials.sumOf { it.computedTotal() },
            completedTasks = tasks.count { it.status == TaskStatus.COMPLETED },
            pendingTasks = tasks.count { it.status == TaskStatus.PENDING || it.status == TaskStatus.IN_PROGRESS },
            shoppingItemsPurchased = shopping.count { it.isPurchased },
            shoppingItemsPending = shopping.count { !it.isPurchased }
        )
    }
}
