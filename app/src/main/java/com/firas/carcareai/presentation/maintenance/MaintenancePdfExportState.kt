package com.firas.carcareai.presentation.maintenance

import java.io.File

/**
 * Représente les différents états de l'export
 * d'un rapport d'entretien au format PDF.
 */
sealed interface MaintenancePdfExportState {

    // Aucun export en cours.
    object Idle : MaintenancePdfExportState

    // Génération du rapport en cours.
    object Loading : MaintenancePdfExportState

    /**
     * Rapport PDF généré avec succès.
     *
     * @param file Fichier PDF disponible.
     */
    data class Success(
        val file: File
    ) : MaintenancePdfExportState

    // Une erreur est survenue pendant l'export.
    object Error : MaintenancePdfExportState
}