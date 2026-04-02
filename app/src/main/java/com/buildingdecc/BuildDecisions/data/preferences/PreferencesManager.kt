package com.buildingdecc.BuildDecisions.data.preferences

import android.content.Context
import android.content.SharedPreferences
import com.buildingdecc.BuildDecisions.data.model.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class PreferencesManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("build_decisions_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val KEY_CURRENT_USER = "current_user"
        private const val KEY_USERS = "users"
        private const val KEY_PROJECTS = "projects"
        private const val KEY_ROOMS = "rooms"
        private const val KEY_SCENARIOS = "scenarios"
        private const val KEY_MATERIALS = "materials"
        private const val KEY_TASKS = "tasks"
        private const val KEY_SHOPPING_ITEMS = "shopping_items"
        private const val KEY_ACTIVITIES = "activities"
        private const val KEY_NOTIFICATIONS = "notifications"
        private const val KEY_SETTINGS = "settings"
        private const val KEY_ONBOARDING_DONE = "onboarding_done"
    }

    // ── Auth ─────────────────────────────────────────────────────────────────
    fun saveCurrentUser(user: User) = prefs.edit().putString(KEY_CURRENT_USER, gson.toJson(user)).apply()
    fun getCurrentUser(): User? = prefs.getString(KEY_CURRENT_USER, null)?.let { gson.fromJson(it, User::class.java) }
    fun clearCurrentUser() = prefs.edit().remove(KEY_CURRENT_USER).apply()
    fun isLoggedIn(): Boolean = getCurrentUser() != null

    fun getAllUsers(): MutableList<User> {
        val json = prefs.getString(KEY_USERS, null) ?: return mutableListOf()
        return gson.fromJson(json, object : TypeToken<MutableList<User>>() {}.type)
    }

    fun saveUser(user: User) {
        val users = getAllUsers()
        val idx = users.indexOfFirst { it.email == user.email }
        if (idx >= 0) users[idx] = user else users.add(user)
        prefs.edit().putString(KEY_USERS, gson.toJson(users)).apply()
    }

    fun findUserByEmail(email: String): User? = getAllUsers().find { it.email == email }

    // ── Projects ─────────────────────────────────────────────────────────────
    fun getProjects(): MutableList<Project> {
        val json = prefs.getString(KEY_PROJECTS, null) ?: return mutableListOf()
        return gson.fromJson(json, object : TypeToken<MutableList<Project>>() {}.type)
    }

    fun saveProject(project: Project) {
        val list = getProjects()
        val idx = list.indexOfFirst { it.id == project.id }
        if (idx >= 0) list[idx] = project else list.add(project)
        prefs.edit().putString(KEY_PROJECTS, gson.toJson(list)).apply()
    }

    fun deleteProject(id: String) {
        val list = getProjects().filter { it.id != id }
        prefs.edit().putString(KEY_PROJECTS, gson.toJson(list)).apply()
    }

    fun getActiveProject(): Project? = getProjects().firstOrNull { it.isActive }

    // ── Rooms ─────────────────────────────────────────────────────────────────
    fun getRooms(): MutableList<Room> {
        val json = prefs.getString(KEY_ROOMS, null) ?: return mutableListOf()
        return gson.fromJson(json, object : TypeToken<MutableList<Room>>() {}.type)
    }

    fun getRoomsByProject(projectId: String) = getRooms().filter { it.projectId == projectId }

    fun saveRoom(room: Room) {
        val list = getRooms()
        val idx = list.indexOfFirst { it.id == room.id }
        if (idx >= 0) list[idx] = room else list.add(room)
        prefs.edit().putString(KEY_ROOMS, gson.toJson(list)).apply()
    }

    fun deleteRoom(id: String) {
        val list = getRooms().filter { it.id != id }
        prefs.edit().putString(KEY_ROOMS, gson.toJson(list)).apply()
    }

    // ── Scenarios ─────────────────────────────────────────────────────────────
    fun getScenarios(): MutableList<Scenario> {
        val json = prefs.getString(KEY_SCENARIOS, null) ?: return mutableListOf()
        return gson.fromJson(json, object : TypeToken<MutableList<Scenario>>() {}.type)
    }

    fun getScenariosByRoom(roomId: String) = getScenarios().filter { it.roomId == roomId }
    fun getScenariosByProject(projectId: String) = getScenarios().filter { it.projectId == projectId }

    fun saveScenario(scenario: Scenario) {
        val list = getScenarios()
        val idx = list.indexOfFirst { it.id == scenario.id }
        if (idx >= 0) list[idx] = scenario else list.add(scenario)
        prefs.edit().putString(KEY_SCENARIOS, gson.toJson(list)).apply()
    }

    fun deleteScenario(id: String) {
        val list = getScenarios().filter { it.id != id }
        prefs.edit().putString(KEY_SCENARIOS, gson.toJson(list)).apply()
    }

    // ── Materials ─────────────────────────────────────────────────────────────
    fun getMaterials(): MutableList<Material> {
        val json = prefs.getString(KEY_MATERIALS, null) ?: return mutableListOf()
        return gson.fromJson(json, object : TypeToken<MutableList<Material>>() {}.type)
    }

    fun getMaterialsByScenario(scenarioId: String) = getMaterials().filter { it.scenarioId == scenarioId }

    fun saveMaterial(material: Material) {
        val list = getMaterials()
        val idx = list.indexOfFirst { it.id == material.id }
        if (idx >= 0) list[idx] = material else list.add(material)
        prefs.edit().putString(KEY_MATERIALS, gson.toJson(list)).apply()
    }

    fun deleteMaterial(id: String) {
        val list = getMaterials().filter { it.id != id }
        prefs.edit().putString(KEY_MATERIALS, gson.toJson(list)).apply()
    }

    // ── Tasks ─────────────────────────────────────────────────────────────────
    fun getTasks(): MutableList<Task> {
        val json = prefs.getString(KEY_TASKS, null) ?: return mutableListOf()
        return gson.fromJson(json, object : TypeToken<MutableList<Task>>() {}.type)
    }

    fun getTasksByScenario(scenarioId: String) = getTasks().filter { it.scenarioId == scenarioId }
    fun getTasksByProject(projectId: String) = getTasks().filter { it.projectId == projectId }

    fun saveTask(task: Task) {
        val list = getTasks()
        val idx = list.indexOfFirst { it.id == task.id }
        if (idx >= 0) list[idx] = task else list.add(task)
        prefs.edit().putString(KEY_TASKS, gson.toJson(list)).apply()
    }

    fun deleteTask(id: String) {
        val list = getTasks().filter { it.id != id }
        prefs.edit().putString(KEY_TASKS, gson.toJson(list)).apply()
    }

    // ── Shopping ─────────────────────────────────────────────────────────────
    fun getShoppingItems(): MutableList<ShoppingItem> {
        val json = prefs.getString(KEY_SHOPPING_ITEMS, null) ?: return mutableListOf()
        return gson.fromJson(json, object : TypeToken<MutableList<ShoppingItem>>() {}.type)
    }

    fun getShoppingByProject(projectId: String) = getShoppingItems().filter { it.projectId == projectId }

    fun saveShoppingItem(item: ShoppingItem) {
        val list = getShoppingItems()
        val idx = list.indexOfFirst { it.id == item.id }
        if (idx >= 0) list[idx] = item else list.add(item)
        prefs.edit().putString(KEY_SHOPPING_ITEMS, gson.toJson(list)).apply()
    }

    fun deleteShoppingItem(id: String) {
        val list = getShoppingItems().filter { it.id != id }
        prefs.edit().putString(KEY_SHOPPING_ITEMS, gson.toJson(list)).apply()
    }

    // ── Activity ─────────────────────────────────────────────────────────────
    fun getActivities(): MutableList<ActivityRecord> {
        val json = prefs.getString(KEY_ACTIVITIES, null) ?: return mutableListOf()
        return gson.fromJson(json, object : TypeToken<MutableList<ActivityRecord>>() {}.type)
    }

    fun addActivity(record: ActivityRecord) {
        val list = getActivities()
        list.add(0, record)
        if (list.size > 100) list.removeLastOrNull()
        prefs.edit().putString(KEY_ACTIVITIES, gson.toJson(list)).apply()
    }

    // ── Notifications ─────────────────────────────────────────────────────────
    fun getNotifications(): MutableList<AppNotification> {
        val json = prefs.getString(KEY_NOTIFICATIONS, null) ?: return mutableListOf()
        return gson.fromJson(json, object : TypeToken<MutableList<AppNotification>>() {}.type)
    }

    fun saveNotification(n: AppNotification) {
        val list = getNotifications()
        list.add(0, n)
        prefs.edit().putString(KEY_NOTIFICATIONS, gson.toJson(list)).apply()
    }

    fun markNotificationRead(id: String) {
        val list = getNotifications().map { if (it.id == id) it.copy(isRead = true) else it }.toMutableList()
        prefs.edit().putString(KEY_NOTIFICATIONS, gson.toJson(list)).apply()
    }

    fun markAllNotificationsRead() {
        val list = getNotifications().map { it.copy(isRead = true) }.toMutableList()
        prefs.edit().putString(KEY_NOTIFICATIONS, gson.toJson(list)).apply()
    }

    // ── Settings ─────────────────────────────────────────────────────────────
    fun getSettings(): AppSettings {
        val json = prefs.getString(KEY_SETTINGS, null) ?: return AppSettings()
        return gson.fromJson(json, AppSettings::class.java)
    }

    fun saveSettings(settings: AppSettings) =
        prefs.edit().putString(KEY_SETTINGS, gson.toJson(settings)).apply()

    // ── Onboarding ───────────────────────────────────────────────────────────
    fun isOnboardingDone(): Boolean = prefs.getBoolean(KEY_ONBOARDING_DONE, false)
    fun setOnboardingDone() = prefs.edit().putBoolean(KEY_ONBOARDING_DONE, true).apply()
}
