package com.firas.carcareai.domain.usecase.maintenance

import com.firas.carcareai.core.model.Maintenance
import com.firas.carcareai.domain.repository.MaintenanceRepository
import com.firas.carcareai.domain.usecase.maintenanceattachment.CleanupOrphanAttachmentsUseCase

/**
 * Supprime un entretien et déclenche
 * le nettoyage des fichiers devenus orphelins.
 */
class DeleteMaintenanceUseCase(
    private val repository: MaintenanceRepository,
    private val cleanupOrphanAttachmentsUseCase:
    CleanupOrphanAttachmentsUseCase
) {

    suspend operator fun invoke(
        maintenance: Maintenance
    ) {

        // Supprime l'entretien et ses métadonnées associées.
        repository.deleteMaintenance(maintenance)

        // Nettoie les fichiers physiques devenus orphelins.
        cleanupOrphanAttachmentsUseCase.tryCleanup()
    }
}