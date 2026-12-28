package com.firas.carcareai

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModelProvider
import com.firas.carcareai.di.AppContainer
import com.firas.carcareai.presentation.dashboard.DashboardViewModel
import com.firas.carcareai.presentation.dashboard.DashboardViewModelFactory
import com.firas.carcareai.presentation.maintenance.MaintenanceViewModel
import com.firas.carcareai.presentation.maintenance.MaintenanceViewModelFactory
import com.firas.carcareai.presentation.maintenanceinterval.MaintenanceIntervalViewModel
import com.firas.carcareai.presentation.maintenanceinterval.MaintenanceIntervalViewModelFactory
import com.firas.carcareai.presentation.navigation.CarCareNavigation
import com.firas.carcareai.presentation.reminders.RemindersViewModel
import com.firas.carcareai.presentation.reminders.RemindersViewModelFactory
import com.firas.carcareai.presentation.vehicle.VehicleViewModel
import com.firas.carcareai.presentation.vehicle.VehicleViewModelFactory
import com.firas.carcareai.worker.MaintenanceReminderScheduler
import com.firas.carcareai.presentation.maintenanceattachment.MaintenanceAttachmentViewModel
import com.firas.carcareai.presentation.maintenanceattachment.MaintenanceAttachmentViewModelFactory
import android.util.Log
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch


class MainActivity : ComponentActivity() {

    private lateinit var appContainer: AppContainer
    private lateinit var vehicleViewModel: VehicleViewModel
    private lateinit var maintenanceViewModel: MaintenanceViewModel
    private lateinit var maintenanceIntervalViewModel: MaintenanceIntervalViewModel
    private lateinit var dashboardViewModel: DashboardViewModel
    private lateinit var remindersViewModel: RemindersViewModel
    private lateinit var maintenanceAttachmentViewModel: MaintenanceAttachmentViewModel

    private val notificationVehicleId = mutableStateOf<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        handleNotificationIntent(intent)
        appContainer = AppContainer(applicationContext)



        // Nettoie les fichiers orphelins laissés par une éventuelle interruption précédente.
        lifecycleScope.launch {

            appContainer.cleanupOrphanAttachmentsUseCase
                .tryCleanup()
                .onSuccess { deletedCount ->
                    Log.d("CarCareAttachments", "Fichiers orphelins traités : $deletedCount")
                }
                .onFailure { exception ->
                    Log.e("CarCareAttachments", "Erreur pendant le nettoyage des fichiers", exception)
                }
        }

        val vehicleViewModelfactory = VehicleViewModelFactory(
            getVehiclesUseCase = appContainer.getVehiclesUseCase,
            addVehicleUseCase = appContainer.addVehicleUseCase,
            getVehicleByIdUseCase = appContainer.getVehicleByIdUseCase,
            deleteVehicleUseCase = appContainer.deleteVehicleUseCase,
            updateVehicleUseCase = appContainer.updateVehicleUseCase
        )

        val maintenanceViewModelFactory = MaintenanceViewModelFactory(
            appContainer.getMaintenancesByVehicleUseCase,
            appContainer.getMaintenanceByIdUseCase,
            appContainer.addMaintenanceUseCase,
            appContainer.updateMaintenanceUseCase,
            appContainer.deleteMaintenanceUseCase,
            appContainer.calculateMaintenanceScheduleUseCase,
            appContainer.getVehicleByIdUseCase,
            appContainer.getMaintenanceIntervalsUseCase,
            appContainer.filterMaintenancesUseCase,
            appContainer.buildMaintenanceReportUseCase,
            appContainer.maintenancePdfExporter
        )

        val maintenanceIntervalViewModelFactory = MaintenanceIntervalViewModelFactory(
            getIntervalsUseCase = appContainer.getMaintenanceIntervalsUseCase,
            saveIntervalUseCase = appContainer.saveMaintenanceIntervalUseCase,
            deleteIntervalUseCase = appContainer.deleteMaintenanceIntervalUseCase
        )

        val dashboardViewModelFactory = DashboardViewModelFactory(
            getMaintenancesByVehicleUseCase = appContainer.getMaintenancesByVehicleUseCase,
            getMaintenanceStatisticsUseCase = appContainer.getMaintenanceStatisticsUseCase
        )

        val remindersViewModelFactory = RemindersViewModelFactory(
            getMaintenanceRemindersUseCase = appContainer.getMaintenanceRemindersUseCase
        )

        val maintenanceAttachmentViewModelFactory = MaintenanceAttachmentViewModelFactory(
                getMaintenanceAttachmentsUseCase = appContainer.getMaintenanceAttachmentsUseCase,
                addMaintenanceAttachmentUseCase = appContainer.addMaintenanceAttachmentUseCase,
                deleteMaintenanceAttachmentUseCase = appContainer.deleteMaintenanceAttachmentUseCase,
                getMaintenanceAttachmentByIdUseCase = appContainer.getMaintenanceAttachmentByIdUseCase,
                attachmentUriProvider = appContainer.maintenanceAttachmentUriProvider
            )




        vehicleViewModel = ViewModelProvider(
            this,
            vehicleViewModelfactory
        )[VehicleViewModel::class.java]

        maintenanceViewModel = ViewModelProvider(
            this,
            maintenanceViewModelFactory
        )[MaintenanceViewModel::class.java]

        maintenanceIntervalViewModel = ViewModelProvider(
            this,
            maintenanceIntervalViewModelFactory
        )[MaintenanceIntervalViewModel::class.java]

        dashboardViewModel = ViewModelProvider(
            this,
            dashboardViewModelFactory
        )[DashboardViewModel::class.java]

        remindersViewModel = ViewModelProvider(
            this,
            remindersViewModelFactory
        )[RemindersViewModel::class.java]

        maintenanceAttachmentViewModel = ViewModelProvider(
            this,
            maintenanceAttachmentViewModelFactory
        )[MaintenanceAttachmentViewModel::class.java]



        MaintenanceReminderScheduler.schedule(applicationContext)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )
        }

        setContent {
            CarCareNavigation(
                vehicleViewModel = vehicleViewModel,
                maintenanceViewModel = maintenanceViewModel,
                notificationVehicleId = notificationVehicleId.value,
                maintenanceIntervalViewModel = maintenanceIntervalViewModel,
                dashboardViewModel = dashboardViewModel,
                remindersViewModel = remindersViewModel,
                maintenanceAttachmentViewModel = maintenanceAttachmentViewModel
            )
        }
    }

    private val notificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            // L'autorisation a été acceptée ou refusée.
        }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        notificationVehicleId.value =
            intent?.getLongExtra("vehicleId", -1L)
                ?.takeIf { it > 0L }
    }
}
