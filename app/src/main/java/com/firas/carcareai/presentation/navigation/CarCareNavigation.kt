package com.firas.carcareai.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.firas.carcareai.presentation.dashboard.DashboardScreen
import com.firas.carcareai.presentation.dashboard.DashboardViewModel
import com.firas.carcareai.presentation.maintenance.AddMaintenanceScreen
import com.firas.carcareai.presentation.maintenance.EditMaintenanceScreen
import com.firas.carcareai.presentation.maintenance.MaintenanceDetailScreen
import com.firas.carcareai.presentation.maintenance.MaintenanceScreen
import com.firas.carcareai.presentation.maintenance.MaintenanceViewModel
import com.firas.carcareai.presentation.maintenanceattachment.MaintenanceAttachmentViewModel
import com.firas.carcareai.presentation.maintenanceinterval.MaintenanceIntervalScreen
import com.firas.carcareai.presentation.maintenanceinterval.MaintenanceIntervalViewModel
import com.firas.carcareai.presentation.reminders.RemindersScreen
import com.firas.carcareai.presentation.reminders.RemindersViewModel
import com.firas.carcareai.presentation.vehicle.AddVehicleScreen
import com.firas.carcareai.presentation.vehicle.EditVehicleScreen
import com.firas.carcareai.presentation.vehicle.VehicleDetailScreen
import com.firas.carcareai.presentation.vehicle.VehicleScreen
import com.firas.carcareai.presentation.vehicle.VehicleViewModel

@Composable
fun CarCareNavigation(
    vehicleViewModel: VehicleViewModel,
    maintenanceViewModel: MaintenanceViewModel,
    notificationVehicleId: Long? = null,
    maintenanceIntervalViewModel: MaintenanceIntervalViewModel,
    dashboardViewModel: DashboardViewModel,
    remindersViewModel: RemindersViewModel,
    maintenanceAttachmentViewModel: MaintenanceAttachmentViewModel
) {
    val navController = rememberNavController()

    LaunchedEffect(notificationVehicleId) {
        notificationVehicleId?.let { vehicleId ->
            navController.navigate("maintenances/$vehicleId") {
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = "vehicles"
    ) {
        composable("vehicles") {
            val reminders by remindersViewModel.reminders.collectAsState()

            VehicleScreen(
                viewModel = vehicleViewModel,
                onAddVehicle = {
                    navController.navigate("add_vehicle")
                },
                onVehicleClick = { vehicleId ->
                    navController.navigate("vehicle_detail/$vehicleId")
                },
                remindersCount = reminders.size,
                onRemindersClick = {
                    navController.navigate("reminders")
                }
            )
        }

        composable("add_vehicle") {
            AddVehicleScreen(
                viewModel = vehicleViewModel,
                onVehicleAdded = { navController.popBackStack() }
            )
        }

        composable(
            route = "vehicle_detail/{vehicleId}",
            arguments = listOf(
                navArgument("vehicleId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->

            val vehicleId = backStackEntry.arguments
                ?.getLong("vehicleId")
                ?: return@composable

            VehicleDetailScreen(
                vehicleId = vehicleId,
                viewModel = vehicleViewModel,
                onVehicleDeleted = { navController.popBackStack() },
                onEditVehicle = { id -> navController.navigate("edit_vehicle/$id") },
                onMaintenancesClick = { id -> navController.navigate("maintenances/$id") },
                onMaintenanceIntervalsClick = { id -> navController.navigate("maintenance_intervals/$id") },
                onStatisticsClick = { id -> navController.navigate("dashboard/$id") }
            )
        }

        composable(
            route = "edit_vehicle/{vehicleId}",
            arguments = listOf(
                navArgument("vehicleId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->

            val vehicleId = backStackEntry.arguments
                ?.getLong("vehicleId")
                ?: return@composable

            EditVehicleScreen(
                vehicleId = vehicleId,
                viewModel = vehicleViewModel,
                onVehicleUpdated = { navController.popBackStack() }
            )
        }

        composable(
            route = "maintenances/{vehicleId}",
            arguments = listOf(
                navArgument("vehicleId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->

            val vehicleId =
                backStackEntry.arguments?.getLong("vehicleId")
                    ?: return@composable

            MaintenanceScreen(
                vehicleId = vehicleId,
                viewModel = maintenanceViewModel,
                onAddMaintenance = { id ->
                    navController.navigate("add_maintenance/$id")
                },
                onMaintenanceClick = { maintenanceId ->
                    navController.navigate(
                        "maintenance_detail/$maintenanceId"
                    )
                }
            )
        }


        composable(
            route = "add_maintenance/{vehicleId}",
            arguments = listOf(
                navArgument("vehicleId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->

            val vehicleId =
                backStackEntry.arguments?.getLong("vehicleId")
                    ?: return@composable

            AddMaintenanceScreen(
                vehicleId = vehicleId,
                viewModel = maintenanceViewModel,
                onMaintenanceAdded = {
                    navController.popBackStack()
                }
            )
        }



        composable(
            route = "maintenance_detail/{maintenanceId}",
            arguments = listOf(
                navArgument("maintenanceId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->

            val maintenanceId =
                backStackEntry.arguments?.getLong("maintenanceId")
                    ?: return@composable

            MaintenanceDetailScreen(
                maintenanceId = maintenanceId,
                viewModel = maintenanceViewModel,
                maintenanceAttachmentViewModel = maintenanceAttachmentViewModel,
                onEditMaintenance = { id ->
                    navController.navigate(
                        "edit_maintenance/$id"
                    )
                },

                onMaintenanceDeleted = {
                    navController.popBackStack()
                }
            )
        }



        composable(
            route = "edit_maintenance/{maintenanceId}",
            arguments = listOf(
                navArgument("maintenanceId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->

            val maintenanceId =
                backStackEntry.arguments?.getLong("maintenanceId")
                    ?: return@composable

            EditMaintenanceScreen(
                maintenanceId = maintenanceId,
                viewModel = maintenanceViewModel,
                onMaintenanceUpdated = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = "maintenance_intervals/{vehicleId}",
            arguments = listOf(
                navArgument("vehicleId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->

            val vehicleId = backStackEntry.arguments
                ?.getLong("vehicleId")
                ?: return@composable

            MaintenanceIntervalScreen(
                vehicleId = vehicleId,
                viewModel = maintenanceIntervalViewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }


        composable(
            route = "dashboard/{vehicleId}",
            arguments = listOf(
                navArgument("vehicleId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->

            val vehicleId =
                backStackEntry.arguments?.getLong("vehicleId")
                    ?: return@composable

            DashboardScreen(
                vehicleId = vehicleId,
                viewModel = dashboardViewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }


        composable("reminders") {
            RemindersScreen(
                viewModel = remindersViewModel,
                onReminderClick = { vehicleId ->
                    navController.navigate("maintenances/$vehicleId")
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}