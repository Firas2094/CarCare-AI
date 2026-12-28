package com.firas.carcareai.domain.usecase.maintenanceattachment

import com.firas.carcareai.core.model.MaintenanceAttachment
import com.firas.carcareai.domain.repository.MaintenanceAttachmentRepository
import kotlinx.coroutines.flow.Flow

/**
 * Observe les pièces jointes associées à un entretien.
 *
 * La liste est automatiquement actualisée
 * après chaque ajout ou suppression.
 */
class GetMaintenanceAttachmentsUseCase(
    private val repository: MaintenanceAttachmentRepository
) {
    operator fun invoke(
        maintenanceId: Long
    ): Flow<List<MaintenanceAttachment>> {

        return repository.getAttachmentsByMaintenance(
            maintenanceId
        )
    }
}