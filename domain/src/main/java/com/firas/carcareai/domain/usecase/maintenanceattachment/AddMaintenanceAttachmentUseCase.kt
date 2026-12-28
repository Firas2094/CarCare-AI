package com.firas.carcareai.domain.usecase.maintenanceattachment

import com.firas.carcareai.domain.repository.MaintenanceAttachmentRepository
import java.io.InputStream

/**
 * Ajoute une pièce jointe à un entretien.
 *
 * Vérifie les informations nécessaires avant
 * de transmettre le document au repository.
 *
 * Le flux source doit être fermé par l'appelant.
 */
class AddMaintenanceAttachmentUseCase(
    private val repository: MaintenanceAttachmentRepository
) {

    suspend operator fun invoke(
        maintenanceId: Long,
        fileName: String,
        mimeType: String,
        inputStream: InputStream
    ): Long {

        // Vérifie que l'identifiant est valide.
        require(maintenanceId > 0) {
            "Identifiant d'entretien invalide."
        }

        // Vérifie que le document possède un nom.
        require(fileName.isNotBlank()) {
            "Le nom du fichier est obligatoire."
        }

        return repository.addAttachment(
            maintenanceId = maintenanceId,
            fileName = fileName,
            mimeType = mimeType,
            inputStream = inputStream
        )
    }
}