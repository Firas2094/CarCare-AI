package com.firas.carcareai.domain.usecase.maintenanceattachment

import com.firas.carcareai.core.model.MaintenanceAttachment
import com.firas.carcareai.domain.repository.MaintenanceAttachmentRepository

/**
 * Récupère une pièce jointe par son identifiant.
 *
 * Retourne null si le document n'est pas référencé en base.
 */
class GetMaintenanceAttachmentByIdUseCase(
    private val repository: MaintenanceAttachmentRepository
) {

    suspend operator fun invoke(
        id: Long
    ): MaintenanceAttachment? {

        return repository.getAttachmentById(id)
    }
}