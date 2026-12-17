package com.firas.carcareai.core.model

/**
 * Représente les données nécessaires à la génération
 * d'un rapport d'entretien d'un véhicule.
 *
 * @param vehicle Véhicule concerné par le rapport.
 * @param maintenances Liste des entretiens à exporter.
 * @param schedules Liste des échéances d'entretien.
 * @param totalMaintenanceCount Nombre d'entretiens exportés.
 * @param totalCostCents Coût total des entretiens en centimes.
 * @param averageCostCents Coût moyen des entretiens en centimes.
 * @param generatedAt Date de génération du rapport.
 */
data class MaintenanceReport(
    val vehicle: Vehicle,
    val maintenances: List<Maintenance>,
    val schedules: List<MaintenanceSchedule>,
    val totalMaintenanceCount: Int,
    val totalCostCents: Long,
    val averageCostCents: Long?,
    val generatedAt: Long
)