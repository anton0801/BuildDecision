package com.buildingdecc.BuildDecisions.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Welcome : Screen("welcome")
    object SignUp : Screen("signup")
    object Login : Screen("login")
    object Onboarding : Screen("onboarding")
    object Dashboard : Screen("dashboard")
    object Projects : Screen("projects")
    object AddProject : Screen("add_project?projectId={projectId}") {
        fun createRoute(projectId: String? = null) = if (projectId != null) "add_project?projectId=$projectId" else "add_project?projectId="
    }
    object Rooms : Screen("rooms/{projectId}") {
        fun createRoute(projectId: String) = "rooms/$projectId"
    }
    object AddRoom : Screen("add_room/{projectId}?roomId={roomId}") {
        fun createRoute(projectId: String, roomId: String? = null) =
            if (roomId != null) "add_room/$projectId?roomId=$roomId" else "add_room/$projectId?roomId="
    }
    object Scenarios : Screen("scenarios/{roomId}/{projectId}") {
        fun createRoute(roomId: String, projectId: String) = "scenarios/$roomId/$projectId"
    }
    object AddScenario : Screen("add_scenario/{roomId}/{projectId}?scenarioId={scenarioId}") {
        fun createRoute(roomId: String, projectId: String, scenarioId: String? = null) =
            if (scenarioId != null) "add_scenario/$roomId/$projectId?scenarioId=$scenarioId"
            else "add_scenario/$roomId/$projectId?scenarioId="
    }
    object ScenarioDetails : Screen("scenario_details/{scenarioId}") {
        fun createRoute(scenarioId: String) = "scenario_details/$scenarioId"
    }
    object Materials : Screen("materials/{scenarioId}") {
        fun createRoute(scenarioId: String) = "materials/$scenarioId"
    }
    object AddMaterial : Screen("add_material/{scenarioId}?materialId={materialId}") {
        fun createRoute(scenarioId: String, materialId: String? = null) =
            if (materialId != null) "add_material/$scenarioId?materialId=$materialId"
            else "add_material/$scenarioId?materialId="
    }
    object CostCalculator : Screen("cost_calculator/{scenarioId}") {
        fun createRoute(scenarioId: String) = "cost_calculator/$scenarioId"
    }
    object Comparison : Screen("comparison/{roomId}") {
        fun createRoute(roomId: String) = "comparison/$roomId"
    }
    object VisualCompare : Screen("visual_compare/{roomId}") {
        fun createRoute(roomId: String) = "visual_compare/$roomId"
    }
    object DecisionHelper : Screen("decision_helper/{roomId}") {
        fun createRoute(roomId: String) = "decision_helper/$roomId"
    }
    object Shopping : Screen("shopping/{projectId}") {
        fun createRoute(projectId: String) = "shopping/$projectId"
    }
    object AddShoppingItem : Screen("add_shopping/{projectId}?itemId={itemId}") {
        fun createRoute(projectId: String, itemId: String? = null) =
            if (itemId != null) "add_shopping/$projectId?itemId=$itemId"
            else "add_shopping/$projectId?itemId="
    }
    object Tasks : Screen("tasks/{scenarioId}") {
        fun createRoute(scenarioId: String) = "tasks/$scenarioId"
    }
    object AddTask : Screen("add_task/{scenarioId}?taskId={taskId}") {
        fun createRoute(scenarioId: String, taskId: String? = null) =
            if (taskId != null) "add_task/$scenarioId?taskId=$taskId"
            else "add_task/$scenarioId?taskId="
    }
    object Timeline : Screen("timeline/{projectId}") {
        fun createRoute(projectId: String) = "timeline/$projectId"
    }
    object Reports : Screen("reports/{projectId}") {
        fun createRoute(projectId: String) = "reports/$projectId"
    }
    object ActivityHistory : Screen("activity_history")
    object Notifications : Screen("notifications")
    object Profile : Screen("profile")
    object Settings : Screen("settings")
}
