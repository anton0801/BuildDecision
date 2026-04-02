package com.buildingdecc.BuildDecisions.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.navigation.*
import androidx.navigation.compose.*
import com.buildingdecc.BuildDecisions.ui.screens.auth.*
import com.buildingdecc.BuildDecisions.ui.screens.calculator.CostCalculatorScreen
import com.buildingdecc.BuildDecisions.ui.screens.comparison.*
import com.buildingdecc.BuildDecisions.ui.screens.dashboard.DashboardScreen
import com.buildingdecc.BuildDecisions.ui.screens.materials.*
import com.buildingdecc.BuildDecisions.ui.screens.onboarding.OnboardingScreen
import com.buildingdecc.BuildDecisions.ui.screens.projects.*
import com.buildingdecc.BuildDecisions.ui.screens.reports.*
import com.buildingdecc.BuildDecisions.ui.screens.rooms.*
import com.buildingdecc.BuildDecisions.ui.screens.scenarios.*
import com.buildingdecc.BuildDecisions.ui.screens.shopping.*
import com.buildingdecc.BuildDecisions.ui.screens.splash.SplashScreen
import com.buildingdecc.BuildDecisions.ui.screens.tasks.*
import com.buildingdecc.BuildDecisions.ui.screens.welcome.WelcomeScreen
import com.buildingdecc.BuildDecisions.viewmodel.MainViewModel

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AppNavigation(viewModel: MainViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        enterTransition = { slideInHorizontally(tween(300)) { it / 3 } + fadeIn(tween(300)) },
        exitTransition = { slideOutHorizontally(tween(300)) { -it / 3 } + fadeOut(tween(300)) },
        popEnterTransition = { slideInHorizontally(tween(300)) { -it / 3 } + fadeIn(tween(300)) },
        popExitTransition = { slideOutHorizontally(tween(300)) { it / 3 } + fadeOut(tween(300)) }
    ) {
        // ── Splash ────────────────────────────────────────────────────────────
        composable(Screen.Splash.route) {
            SplashScreen {
                val dest = when {
                    !viewModel.isLoggedIn() -> Screen.Welcome.route
                    !viewModel.isOnboardingDone() -> Screen.Onboarding.route
                    else -> Screen.Dashboard.route
                }
                navController.navigate(dest) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            }
        }

        // ── Welcome ───────────────────────────────────────────────────────────
        composable(Screen.Welcome.route) {
            WelcomeScreen(
                onLogin = { navController.navigate(Screen.Login.route) },
                onSignUp = { navController.navigate(Screen.SignUp.route) }
            )
        }

        // ── Sign Up ───────────────────────────────────────────────────────────
        composable(Screen.SignUp.route) {
            SignUpScreen(viewModel,
                onSuccess = {
                    navController.navigate(Screen.Onboarding.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                },
                onLogin = { navController.navigateUp() }
            )
        }

        // ── Login ─────────────────────────────────────────────────────────────
        composable(Screen.Login.route) {
            LoginScreen(viewModel,
                onSuccess = {
                    val dest = if (!viewModel.isOnboardingDone()) Screen.Onboarding.route else Screen.Dashboard.route
                    navController.navigate(dest) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                },
                onSignUp = { navController.navigate(Screen.SignUp.route) }
            )
        }

        // ── Onboarding ────────────────────────────────────────────────────────
        composable(Screen.Onboarding.route) {
            OnboardingScreen {
                viewModel.setOnboardingDone()
                navController.navigate(Screen.Dashboard.route) {
                    popUpTo(Screen.Onboarding.route) { inclusive = true }
                }
            }
        }

        // ── Dashboard ─────────────────────────────────────────────────────────
        composable(Screen.Dashboard.route) {
            DashboardScreen(viewModel,
                onProjectsClick = { navController.navigate(Screen.Projects.route) },
                onRoomsClick = { pid -> navController.navigate(Screen.Rooms.createRoute(pid)) },
                onScenariosClick = { rid, pid -> navController.navigate(Screen.Scenarios.createRoute(rid, pid)) },
                onNotifications = { navController.navigate(Screen.Notifications.route) },
                onProfile = { navController.navigate(Screen.Profile.route) }
            )
        }

        // ── Projects ──────────────────────────────────────────────────────────
        composable(Screen.Projects.route) {
            ProjectsScreen(viewModel,
                onAddProject = { navController.navigate(Screen.AddProject.createRoute()) },
                onEditProject = { pid -> navController.navigate(Screen.AddProject.createRoute(pid)) },
                onOpenRooms = { pid -> navController.navigate(Screen.Rooms.createRoute(pid)) },
                onBack = { navController.navigateUp() }
            )
        }

        composable(
            "add_project?projectId={projectId}",
            arguments = listOf(navArgument("projectId") { defaultValue = "" })
        ) { backStack ->
            AddProjectScreen(viewModel,
                projectId = backStack.arguments?.getString("projectId"),
                onSaved = { navController.navigateUp() },
                onBack = { navController.navigateUp() }
            )
        }

        // ── Rooms ─────────────────────────────────────────────────────────────
        composable("rooms/{projectId}", arguments = listOf(navArgument("projectId") { type = NavType.StringType })) { bs ->
            val pid = bs.arguments!!.getString("projectId")!!
            RoomsScreen(viewModel, pid,
                onAddRoom = { navController.navigate(Screen.AddRoom.createRoute(pid)) },
                onEditRoom = { rid -> navController.navigate(Screen.AddRoom.createRoute(pid, rid)) },
                onOpenScenarios = { rid -> navController.navigate(Screen.Scenarios.createRoute(rid, pid)) },
                onBack = { navController.navigateUp() }
            )
        }

        composable(
            "add_room/{projectId}?roomId={roomId}",
            arguments = listOf(
                navArgument("projectId") { type = NavType.StringType },
                navArgument("roomId") { defaultValue = "" }
            )
        ) { bs ->
            AddRoomScreen(viewModel,
                projectId = bs.arguments!!.getString("projectId")!!,
                roomId = bs.arguments?.getString("roomId"),
                onSaved = { navController.navigateUp() },
                onBack = { navController.navigateUp() }
            )
        }

        // ── Scenarios ─────────────────────────────────────────────────────────
        composable(
            "scenarios/{roomId}/{projectId}",
            arguments = listOf(
                navArgument("roomId") { type = NavType.StringType },
                navArgument("projectId") { type = NavType.StringType }
            )
        ) { bs ->
            val rid = bs.arguments!!.getString("roomId")!!
            val pid = bs.arguments!!.getString("projectId")!!
            ScenariosScreen(viewModel, rid, pid,
                onAddScenario = { navController.navigate(Screen.AddScenario.createRoute(rid, pid)) },
                onOpenDetails = { sid -> navController.navigate(Screen.ScenarioDetails.createRoute(sid)) },
                onCompare = { navController.navigate(Screen.Comparison.createRoute(rid)) },
                onDecision = { navController.navigate(Screen.DecisionHelper.createRoute(rid)) },
                onBack = { navController.navigateUp() }
            )
        }

        composable(
            "add_scenario/{roomId}/{projectId}?scenarioId={scenarioId}",
            arguments = listOf(
                navArgument("roomId") { type = NavType.StringType },
                navArgument("projectId") { type = NavType.StringType },
                navArgument("scenarioId") { defaultValue = "" }
            )
        ) { bs ->
            AddScenarioScreen(viewModel,
                roomId = bs.arguments!!.getString("roomId")!!,
                projectId = bs.arguments!!.getString("projectId")!!,
                scenarioId = bs.arguments?.getString("scenarioId"),
                onSaved = { navController.navigateUp() },
                onBack = { navController.navigateUp() }
            )
        }

        composable("scenario_details/{scenarioId}", arguments = listOf(navArgument("scenarioId") { type = NavType.StringType })) { bs ->
            val sid = bs.arguments!!.getString("scenarioId")!!
            ScenarioDetailsScreen(viewModel, sid,
                onMaterials = { navController.navigate(Screen.Materials.createRoute(sid)) },
                onTasks = { navController.navigate(Screen.Tasks.createRoute(sid)) },
                onCalculator = { navController.navigate(Screen.CostCalculator.createRoute(sid)) },
                onBack = { navController.navigateUp() }
            )
        }

        // ── Materials ─────────────────────────────────────────────────────────
        composable("materials/{scenarioId}", arguments = listOf(navArgument("scenarioId") { type = NavType.StringType })) { bs ->
            val sid = bs.arguments!!.getString("scenarioId")!!
            MaterialsScreen(viewModel, sid,
                onAddMaterial = { navController.navigate(Screen.AddMaterial.createRoute(sid)) },
                onEditMaterial = { mid -> navController.navigate(Screen.AddMaterial.createRoute(sid, mid)) },
                onBack = { navController.navigateUp() }
            )
        }

        composable(
            "add_material/{scenarioId}?materialId={materialId}",
            arguments = listOf(
                navArgument("scenarioId") { type = NavType.StringType },
                navArgument("materialId") { defaultValue = "" }
            )
        ) { bs ->
            AddMaterialScreen(viewModel,
                scenarioId = bs.arguments!!.getString("scenarioId")!!,
                materialId = bs.arguments?.getString("materialId"),
                onSaved = { navController.navigateUp() },
                onBack = { navController.navigateUp() }
            )
        }

        // ── Calculator ────────────────────────────────────────────────────────
        composable("cost_calculator/{scenarioId}", arguments = listOf(navArgument("scenarioId") { type = NavType.StringType })) { bs ->
            CostCalculatorScreen(viewModel, bs.arguments!!.getString("scenarioId")!!, onBack = { navController.navigateUp() })
        }

        // ── Comparison ────────────────────────────────────────────────────────
        composable("comparison/{roomId}", arguments = listOf(navArgument("roomId") { type = NavType.StringType })) { bs ->
            val rid = bs.arguments!!.getString("roomId")!!
            ComparisonScreen(viewModel, rid,
                onVisualCompare = { navController.navigate(Screen.VisualCompare.createRoute(rid)) },
                onDecision = { navController.navigate(Screen.DecisionHelper.createRoute(rid)) },
                onBack = { navController.navigateUp() }
            )
        }

        composable("visual_compare/{roomId}", arguments = listOf(navArgument("roomId") { type = NavType.StringType })) { bs ->
            val rid = bs.arguments!!.getString("roomId")!!
            VisualCompareScreen(viewModel, rid,
                onDecision = { navController.navigate(Screen.DecisionHelper.createRoute(rid)) },
                onBack = { navController.navigateUp() }
            )
        }

        composable("decision_helper/{roomId}", arguments = listOf(navArgument("roomId") { type = NavType.StringType })) { bs ->
            DecisionHelperScreen(viewModel, bs.arguments!!.getString("roomId")!!, onBack = { navController.navigateUp() })
        }

        // ── Shopping ──────────────────────────────────────────────────────────
        composable("shopping/{projectId}", arguments = listOf(navArgument("projectId") { type = NavType.StringType })) { bs ->
            val pid = bs.arguments!!.getString("projectId")!!
            ShoppingScreen(viewModel, pid,
                onAddItem = { navController.navigate(Screen.AddShoppingItem.createRoute(pid)) },
                onEditItem = { iid -> navController.navigate(Screen.AddShoppingItem.createRoute(pid, iid)) },
                onBack = { navController.navigateUp() }
            )
        }

        composable(
            "add_shopping/{projectId}?itemId={itemId}",
            arguments = listOf(
                navArgument("projectId") { type = NavType.StringType },
                navArgument("itemId") { defaultValue = "" }
            )
        ) { bs ->
            AddShoppingItemScreen(viewModel,
                projectId = bs.arguments!!.getString("projectId")!!,
                itemId = bs.arguments?.getString("itemId"),
                onSaved = { navController.navigateUp() },
                onBack = { navController.navigateUp() }
            )
        }

        // ── Tasks ─────────────────────────────────────────────────────────────
        composable("tasks/{scenarioId}", arguments = listOf(navArgument("scenarioId") { type = NavType.StringType })) { bs ->
            val sid = bs.arguments!!.getString("scenarioId")!!
            TasksScreen(viewModel, sid,
                onAddTask = { navController.navigate(Screen.AddTask.createRoute(sid)) },
                onBack = { navController.navigateUp() }
            )
        }

        composable(
            "add_task/{scenarioId}?taskId={taskId}",
            arguments = listOf(
                navArgument("scenarioId") { type = NavType.StringType },
                navArgument("taskId") { defaultValue = "" }
            )
        ) { bs ->
            AddTaskScreen(viewModel,
                scenarioId = bs.arguments!!.getString("scenarioId")!!,
                taskId = bs.arguments?.getString("taskId"),
                onSaved = { navController.navigateUp() },
                onBack = { navController.navigateUp() }
            )
        }

        // ── Timeline ──────────────────────────────────────────────────────────
        composable("timeline/{projectId}", arguments = listOf(navArgument("projectId") { type = NavType.StringType })) { bs ->
            TimelineScreen(viewModel, bs.arguments!!.getString("projectId")!!, onBack = { navController.navigateUp() })
        }

        // ── Reports ───────────────────────────────────────────────────────────
        composable("reports/{projectId}", arguments = listOf(navArgument("projectId") { type = NavType.StringType })) { bs ->
            ReportsScreen(viewModel, bs.arguments!!.getString("projectId")!!,
                onActivityHistory = { navController.navigate(Screen.ActivityHistory.route) },
                onBack = { navController.navigateUp() })
        }

        composable(Screen.ActivityHistory.route) {
            ActivityHistoryScreen(viewModel, onBack = { navController.navigateUp() })
        }

        // ── Notifications / Profile / Settings ────────────────────────────────
        composable(Screen.Notifications.route) {
            NotificationsScreen(viewModel, onBack = { navController.navigateUp() })
        }

        composable(Screen.Profile.route) {
            ProfileScreen(viewModel,
                onLogout = {
                    navController.navigate(Screen.Welcome.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onSettings = { navController.navigate(Screen.Settings.route) },
                onBack = { navController.navigateUp() }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(viewModel, onBack = { navController.navigateUp() })
        }
    }
}
