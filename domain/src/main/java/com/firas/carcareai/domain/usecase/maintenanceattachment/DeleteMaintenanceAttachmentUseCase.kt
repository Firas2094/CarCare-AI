package com.firas.carcareai.domain.usecase.maintenanceattachment

import com.firas.carcareai.domain.repository.MaintenanceAttachmentRepository

/**
 * Supprime une pièce jointe d'entretien.
 *
 * Le repository assure la suppression des métadonnées
 * et tente de supprimer le fichier physique associé.
 */
class DeleteMaintenanceAttachmentUseCase(
    private val repository: MaintenanceAttachmentRepository
) {

    suspend operator fun invoke(id: Long) {

        repository.deleteAttachment(id)
    }
}