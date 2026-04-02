package com.buildingdecc.BuildDecisions.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.buildingdecc.BuildDecisions.data.model.*
import com.buildingdecc.BuildDecisions.data.repository.BuildDecisionsRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    val repo = BuildDecisionsRepository(application)

    // ── Exposed State Flows ────────────────────────────────────────────────────
    val projects = repo.projects
    val rooms = repo.rooms
    val scenarios = repo.scenarios
    val materials = repo.materials
    val tasks = repo.tasks
    val shopping = repo.shopping
    val activities = repo.activities
    val notifications = repo.notifications
    val settings = repo.settings

    // ── Auth ─────────────────────────────────────────────────────────────────
    fun isLoggedIn() = repo.isLoggedIn()
    fun getCurrentUser() = repo.getCurrentUser()
    fun isOnboardingDone() = repo.isOnboardingDone()
    fun setOnboardingDone() = repo.setOnboardingDone()
    fun logout() = repo.logout()

    private val _authResult = MutableStateFlow<Result<User>?>(null)
    val authResult: StateFlow<Result<User>?> = _authResult.asStateFlow()

    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            _authResult.value = repo.register(name, email, password)
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authResult.value = repo.login(email, password)
        }
    }

    fun clearAuthResult() { _authResult.value = null }

    // ── Projects ─────────────────────────────────────────────────────────────
    fun addProject(name: String, type: ProjectType): Project {
        val project = Project(name = name, type = type, isActive = projects.value.isEmpty())
        return repo.addProject(project)
    }

    fun updateProject(project: Project) = repo.updateProject(project)
    fun deleteProject(id: String) = repo.deleteProject(id)
    fun setActiveProject(id: String) = repo.setActiveProject(id)
    fun getActiveProject() = repo.getActiveProject()
    fun getProjectById(id: String) = projects.value.find { it.id == id }

    // ── Rooms ─────────────────────────────────────────────────────────────────
    fun addRoom(projectId: String, name: String, type: RoomType, area: Double, ceiling: Double): Room {
        val room = Room(projectId = projectId, name = name, type = type, area = area, ceilingHeight = ceiling)
        return repo.addRoom(room)
    }

    fun updateRoom(room: Room) = repo.updateRoom(room)
    fun deleteRoom(id: String) = repo.deleteRoom(id)
    fun getRoomsForProject(projectId: String) = repo.getRoomsForProject(projectId)
    fun getRoomById(id: String) = rooms.value.find { it.id == id }

    // ── Scenarios ─────────────────────────────────────────────────────────────
    fun addScenario(roomId: String, projectId: String, name: String, tier: ScenarioTier, budget: Double, days: Int, complexity: Int): Scenario {
        val scenario = Scenario(roomId = roomId, projectId = projectId, name = name, tier = tier, budget = budget, estimatedDays = days, complexity = complexity)
        return repo.addScenario(scenario)
    }

    fun updateScenario(scenario: Scenario) = repo.updateScenario(scenario)
    fun deleteScenario(id: String) = repo.deleteScenario(id)
    fun getScenariosForRoom(roomId: String) = repo.getScenariosForRoom(roomId)
    fun getScenariosForProject(projectId: String) = repo.getScenariosForProject(projectId)
    fun getScenarioById(id: String) = scenarios.value.find { it.id == id }

    // ── Materials ─────────────────────────────────────────────────────────────
    fun addMaterial(scenarioId: String, name: String, category: MaterialCategory, brand: String, unit: String, quantity: Double, price: Double, supplier: String): Material {
        val material = Material(scenarioId = scenarioId, name = name, category = category, brand = brand, unit = unit, quantity = quantity, pricePerUnit = price, supplier = supplier)
        return repo.addMaterial(material)
    }

    fun updateMaterial(material: Material) = repo.updateMaterial(material)
    fun deleteMaterial(id: String) = repo.deleteMaterial(id)
    fun getMaterialsForScenario(scenarioId: String) = repo.getMaterialsForScenario(scenarioId)
    fun getTotalCostForScenario(scenarioId: String) = repo.getTotalCostForScenario(scenarioId)

    // ── Tasks ─────────────────────────────────────────────────────────────────
    fun addTask(scenarioId: String, projectId: String, title: String, description: String, priority: TaskPriority, startDate: Long, endDate: Long): Task {
        val task = Task(scenarioId = scenarioId, projectId = projectId, title = title, description = description, priority = priority, startDate = startDate, endDate = endDate)
        return repo.addTask(task)
    }

    fun updateTask(task: Task) = repo.updateTask(task)
    fun deleteTask(id: String) = repo.deleteTask(id)
    fun getTasksForScenario(scenarioId: String) = repo.getTasksForScenario(scenarioId)
    fun getTasksForProject(projectId: String) = repo.getTasksForProject(projectId)

    // ── Shopping ─────────────────────────────────────────────────────────────
    fun addShoppingItem(projectId: String, scenarioId: String, name: String, quantity: Double, unit: String, price: Double): ShoppingItem {
        val item = ShoppingItem(projectId = projectId, scenarioId = scenarioId, name = name, quantity = quantity, unit = unit, estimatedPrice = price)
        return repo.addShoppingItem(item)
    }

    fun updateShoppingItem(item: ShoppingItem) = repo.updateShoppingItem(item)
    fun toggleShoppingItemPurchased(item: ShoppingItem) = repo.updateShoppingItem(item.copy(isPurchased = !item.isPurchased))
    fun deleteShoppingItem(id: String) = repo.deleteShoppingItem(id)
    fun getShoppingForProject(projectId: String) = repo.getShoppingForProject(projectId)

    // ── Notifications ─────────────────────────────────────────────────────────
    fun markNotificationRead(id: String) = repo.markNotificationRead(id)
    fun markAllNotificationsRead() = repo.markAllNotificationsRead()
    fun getUnreadCount() = repo.getUnreadCount()

    // ── Settings ─────────────────────────────────────────────────────────────
    fun updateSettings(s: AppSettings) = repo.updateSettings(s)

    // ── Decision / Reports ────────────────────────────────────────────────────
    fun getBestScenario(roomId: String) = repo.getBestScenario(roomId)
    fun getProjectStats(projectId: String) = repo.getProjectStats(projectId)

    // ── Formatting ────────────────────────────────────────────────────────────
    fun formatCurrency(amount: Double): String {
        val symbol = when (settings.value.currencyEnum) {
            CurrencyEnum.USD -> "$"
            CurrencyEnum.EUR -> "€"
            CurrencyEnum.RUB -> "₽"
            CurrencyEnum.GBP -> "£"
            CurrencyEnum.UAH -> "₴"
        }
        return "$symbol${String.format("%,.0f", amount)}"
    }

    fun formatArea(area: Double): String {
        return when (settings.value.areaUnit) {
            AreaUnit.SQUARE_METERS -> "${"%.1f".format(area)} m²"
            AreaUnit.SQUARE_FEET -> "${"%.1f".format(area * 10.764)} ft²"
        }
    }
}
