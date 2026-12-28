package com.firas.carcareai.presentation.maintenanceattachment

import com.firas.carcareai.core.model.MaintenanceAttachment

/**
 * Représente l'état de l'interface des pièces jointes.
 *
 * @param maintenanceId Identifiant de l'entretien chargé.
 * @param attachments Liste des pièces jointes.
 * @param isLoading Indique le chargement de la liste.
 * @param isProcessing Indique une opération en cours.
 * @param error Dernière erreur rencontrée.
 */
data class MaintenanceAttachmentUiState(
    val maintenanceId: Long? = null,
    val attachments: List<MaintenanceAttachment> = emptyList(),
    val isLoading: Boolean = true,
    val isProcessing: Boolean = false,
    val error: MaintenanceAttachmentError? = null
)

/**
 * Identifie les erreurs de gestion des pièces jointes.
 *
 * Les messages affichés seront définis dans strings.xml
 * afin de faciliter la future internationalisation.
 */
enum class MaintenanceAttachmentError {
    LOAD_FAILED,
    IMPORT_FAILED,
    DELETE_FAILED,
    OPEN_FAILED,
    SHARE_FAILED
}

