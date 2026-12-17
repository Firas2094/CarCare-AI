package com.firas.carcareai.core.model

/**
 * Définit le périmètre des entretiens à inclure
 * dans le rapport PDF.
 */
enum class MaintenanceExportScope {

    /**
     * Exporte l'intégralité de l'historique du véhicule.
     */
    ALL,

    /**
     * Exporte uniquement les entretiens correspondant
     * aux filtres et à la recherche en cours.
     */
    FILTERED
}