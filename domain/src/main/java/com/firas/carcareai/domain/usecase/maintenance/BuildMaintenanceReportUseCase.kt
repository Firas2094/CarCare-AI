package com.firas.carcareai.domain.usecase.maintenance

import com.firas.carcareai.core.model.Maintenance
import com.firas.carcareai.core.model.MaintenanceReport
import com.firas.carcareai.core.model.MaintenanceSchedule
import com.firas.carcareai.core.model.Vehicle
import com.firas.carcareai.domain.utils.calculateAverageCostCents

/**
 * Prépare les données nécessaires à la génération
 * d'un rapport d'entretien d'un véhicule.
 *
 * Calcule les statistiques à partir des entretiens
 * sélectionnés pour l'export.
 */
class BuildMaintenanceReportUseCase {

    /**
     * Construit le rapport d'entretien du véhicule.
     *
     * @param vehicle Véhicule concerné par le rapport.
     * @param maintenances Entretiens sélectionnés pour l'export.
     * @param schedules Échéances calculées à partir de
     * l'historique complet du véhicule.
     * @param generatedAt Date de génération du rapport.
     * @return Rapport contenant les données à exporter.
     */

    operator fun invoke(
        vehicle: Vehicle,
        maintenances: List<Maintenance>,
        schedules: List<MaintenanceSchedule>,
        generatedAt: Long = System.currentTimeMillis()
    ): MaintenanceReport {

        // Vérifie que les entretiens appartiennent au véhicule.
        require(maintenances.all { it.vehicleId == vehicle.id }) {
            "Les entretiens doivent appartenir au véhicule sélectionné."
        }

        // Récupère uniquement les coûts renseignés.
        val maintenanceCosts = maintenances.mapNotNull {
            it.costCents
        }

        // Calcule le coût total des entretiens.
        val totalCostCents = maintenanceCosts.fold(0L) { total, cost ->
            Math.addExact(total, cost)
        }

        // Calcule le coût moyen avec un arrondi au centime.
        val averageCostCents = calculateAverageCostCents(
            totalCostCents = totalCostCents,
            expenseCount = maintenanceCosts.size
        )

        return MaintenanceReport(
            vehicle = vehicle,
            maintenances = maintenances.toList(),
            schedules = schedules.toList(),
            totalMaintenanceCount = maintenances.size,
            totalCostCents = totalCostCents,
            averageCostCents = averageCostCents,
            generatedAt = generatedAt
        )
    }
}