package com.buildingdecc.BuildDecisions.data.model

import java.util.UUID

// ─── User ───────────────────────────────────────────────────────────────────
data class User(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

// ─── Project ─────────────────────────────────────────────────────────────────
enum class ProjectType { APARTMENT, HOUSE, OFFICE, COMMERCIAL, OTHER }

data class Project(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val type: ProjectType = ProjectType.APARTMENT,
    val address: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = true
)

// ─── Room ────────────────────────────────────────────────────────────────────
enum class RoomType { LIVING_ROOM, BEDROOM, KITCHEN, BATHROOM, HALLWAY, OFFICE, OTHER }

data class Room(
    val id: String = UUID.randomUUID().toString(),
    val projectId: String = "",
    val name: String = "",
    val type: RoomType = RoomType.LIVING_ROOM,
    val area: Double = 0.0,
    val ceilingHeight: Double = 2.7,
    val createdAt: Long = System.currentTimeMillis()
)

// ─── Scenario ────────────────────────────────────────────────────────────────
enum class ScenarioTier { BUDGET, STANDARD, PREMIUM, CUSTOM }

data class Scenario(
    val id: String = UUID.randomUUID().toString(),
    val roomId: String = "",
    val projectId: String = "",
    val name: String = "",
    val tier: ScenarioTier = ScenarioTier.STANDARD,
    val budget: Double = 0.0,
    val estimatedDays: Int = 0,
    val complexity: Int = 1, // 1-5
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

// ─── Material ────────────────────────────────────────────────────────────────
enum class MaterialCategory {
    FLOORING, WALL_COVERING, CEILING, PLUMBING, ELECTRICAL,
    FURNITURE, LIGHTING, DOORS_WINDOWS, PAINT, TILES, OTHER
}

data class Material(
    val id: String = UUID.randomUUID().toString(),
    val scenarioId: String = "",
    val name: String = "",
    val category: MaterialCategory = MaterialCategory.OTHER,
    val brand: String = "",
    val unit: String = "m²",
    val quantity: Double = 0.0,
    val pricePerUnit: Double = 0.0,
    val totalPrice: Double = quantity * pricePerUnit,
    val supplier: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    fun computedTotal(): Double = quantity * pricePerUnit
}

// ─── Task ─────────────────────────────────────────────────────────────────────
enum class TaskStatus { PENDING, IN_PROGRESS, COMPLETED, DELAYED }
enum class TaskPriority { LOW, MEDIUM, HIGH, CRITICAL }

data class Task(
    val id: String = UUID.randomUUID().toString(),
    val scenarioId: String = "",
    val projectId: String = "",
    val title: String = "",
    val description: String = "",
    val status: TaskStatus = TaskStatus.PENDING,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val startDate: Long = System.currentTimeMillis(),
    val endDate: Long = System.currentTimeMillis(),
    val assignee: String = "",
    val estimatedHours: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)

// ─── Shopping Item ────────────────────────────────────────────────────────────
data class ShoppingItem(
    val id: String = UUID.randomUUID().toString(),
    val projectId: String = "",
    val scenarioId: String = "",
    val name: String = "",
    val quantity: Double = 1.0,
    val unit: String = "pcs",
    val estimatedPrice: Double = 0.0,
    val actualPrice: Double = 0.0,
    val store: String = "",
    val isPurchased: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

// ─── Activity ─────────────────────────────────────────────────────────────────
enum class ActivityType {
    PROJECT_CREATED, PROJECT_UPDATED, ROOM_ADDED, SCENARIO_CREATED,
    MATERIAL_ADDED, TASK_CREATED, TASK_COMPLETED, SHOPPING_ITEM_ADDED,
    REPORT_GENERATED, COMPARISON_MADE
}

data class ActivityRecord(
    val id: String = UUID.randomUUID().toString(),
    val type: ActivityType = ActivityType.PROJECT_CREATED,
    val description: String = "",
    val entityId: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

// ─── Notification ─────────────────────────────────────────────────────────────
data class AppNotification(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val message: String = "",
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

// ─── Settings ─────────────────────────────────────────────────────────────────
enum class AreaUnit { SQUARE_METERS, SQUARE_FEET }
enum class CurrencyEnum { USD, EUR, RUB, GBP, UAH }

data class AppSettings(
    val areaUnit: AreaUnit = AreaUnit.SQUARE_METERS,
    val currencyEnum: CurrencyEnum = CurrencyEnum.USD,
    val darkMode: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val language: String = "en"
)
