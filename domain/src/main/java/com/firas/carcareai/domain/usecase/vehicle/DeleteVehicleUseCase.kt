package com.firas.carcareai.domain.usecase.vehicle

import com.firas.carcareai.core.model.Vehicle
import com.firas.carcareai.domain.repository.VehicleRepository
import com.firas.carcareai.domain.usecase.maintenanceattachment.CleanupOrphanAttachmentsUseCase

/**
 * Supprime un véhicule et déclenche le nettoyage
 * des fichiers associés à ses anciens entretiens.
 */
class DeleteVehicleUseCase(
    private val repository: VehicleRepository,
    private val cleanupOrphanAttachmentsUseCase:
    CleanupOrphanAttachmentsUseCase
) {

    suspend operator fun invoke(
        vehicle: Vehicle
    ) {

        // Supprime le véhicule et ses données associées.
        repository.deleteVehicle(vehicle)

        // Nettoie les fichiers physiques devenus orphelins.
        cleanupOrphanAttachmentsUseCase.tryCleanup()
    }
}