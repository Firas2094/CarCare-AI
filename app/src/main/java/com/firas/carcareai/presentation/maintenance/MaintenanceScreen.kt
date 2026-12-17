package com.firas.carcareai.presentation.maintenance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.firas.carcareai.core.model.Maintenance
import com.firas.carcareai.core.model.MaintenanceSchedule
import com.firas.carcareai.core.model.MaintenanceStatus
import com.firas.carcareai.core.model.toFrenchLabel
import com.firas.carcareai.presentation.maintenance.components.MaintenanceFilterSection
import com.firas.carcareai.utils.formatCostFromCents
import com.firas.carcareai.utils.formatDate
import androidx.compose.material3.MaterialTheme
import com.firas.carcareai.presentation.maintenance.components.MaintenancePdfExportAction

@Composable
fun MaintenanceScreen(
    vehicleId: Long,
    viewModel: MaintenanceViewModel,
    onAddMaintenance: (Long) -> Unit,
    onMaintenanceClick: (Long) -> Unit
) {
    val maintenances by viewModel.maintenances.collectAsState()
    val schedules by viewModel.maintenanceSchedules.collectAsState()

    val filter by viewModel.maintenanceFilter.collectAsState()
    val sortOrder by viewModel.maintenanceSortOrder.collectAsState()
    val filteredMaintenances by viewModel.filteredMaintenances.collectAsState()

    LaunchedEffect(vehicleId) {
        viewModel.loadMaintenances(vehicleId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {

        Text(text = "Entretiens du véhicule")

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            item { Text("Échéances") }

            items(
                items = schedules, key = { schedule -> schedule.type.name }) { schedule ->

                MaintenanceScheduleItem(schedule = schedule)
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Historique")
            }

            // Section de recherche, de filtrage et de tri de l'historique.
            item(key = "maintenance_filters") {

                // Réinitialise les états locaux de la section lors d'un changement de véhicule.
                key(vehicleId) {

                    MaintenanceFilterSection(
                        filter = filter,
                        sortOrder = sortOrder,
                        totalCount = maintenances.size,
                        filteredCount = filteredMaintenances.size,
                        onSearchQueryChanged = viewModel::updateSearchQuery,
                        onTypeSelected = viewModel::updateMaintenanceType,
                        onDateRangeChanged = viewModel::updateDateRange,
                        onCostRangeChanged = viewModel::updateCostRange,
                        onSortOrderSelected = viewModel::updateSortOrder,
                        onResetFilters = viewModel::resetFilters
                    )
                }
            }

            // Affiche un message adapté lorsque l'historique est vide ou qu'aucun entretien ne correspond aux filtres.
            if (filteredMaintenances.isEmpty()) {

                item(key = "maintenance_empty_state") {

                    Text(
                        text = if (maintenances.isEmpty()) {
                            "Aucun entretien enregistré."
                        } else {
                            "Aucun entretien ne correspond aux critères sélectionnés."
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(
                items = filteredMaintenances,
                key = { maintenance -> maintenance.id }
            ) { maintenance ->

                MaintenanceItem(
                    maintenance = maintenance,
                    onClick = {
                        onMaintenanceClick(
                            maintenance.id
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        MaintenancePdfExportAction(
            vehicleId = vehicleId,
            viewModel = viewModel
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { onAddMaintenance(vehicleId) }, modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ajouter un entretien")
        }
    }
}

@Composable
fun MaintenanceItem(
    maintenance: Maintenance, onClick: () -> Unit
) {
    Card(
        onClick = onClick, modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            Text(
                text = maintenance.type.toFrenchLabel()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "${maintenance.mileage} km"
                )

                maintenance.costCents?.let { cents ->
                    Text(text = formatCostFromCents(cents))
                }
            }

            Text(
                text = formatDate(maintenance.date)
            )
        }
    }
}

@Composable
fun MaintenanceScheduleItem(
    schedule: MaintenanceSchedule
) {

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            Text(text = schedule.type.toFrenchLabel())

            Text(
                text = when (schedule.status) {
                    MaintenanceStatus.OK -> "🟢 OK"
                    MaintenanceStatus.SOON -> "🟠 Bientôt"
                    MaintenanceStatus.OVERDUE -> "🔴 En retard"
                    MaintenanceStatus.UNKNOWN -> "⚪ Historique inconnu"
                }
            )

            schedule.nextMaintenanceMileage?.let { mileage ->
                Text(text = "Prochaine échéance : $mileage km")
            }

            schedule.remainingKm?.let { remainingKm ->
                when {
                    remainingKm < 0 -> {
                        Text(text = "Dépassée d'environ ${-remainingKm} km")
                    }

                    remainingKm == 0 -> {
                        Text(text = "Échéance atteinte")
                    }

                    else -> {
                        Text(text = "Dans environ $remainingKm km")
                    }
                }
            }

            schedule.nextMaintenanceDate?.let { nextDate ->
                Text(text = "Prochaine échéance : ${formatDate(nextDate)}")
            }

            schedule.remainingDays?.let { remainingDays ->
                when {
                    remainingDays < 0 -> {
                        Text(text = "Dépassée de ${-remainingDays} jours")
                    }

                    remainingDays == 0L -> {
                        Text(text = "Échéance aujourd'hui")
                    }

                    else -> {
                        Text(text = "Dans $remainingDays jours")
                    }
                }
            }
        }
    }
}