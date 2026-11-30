package com.firas.carcareai.core.model

/**
 * Définit les différents modes de tri
 * de l'historique des entretiens d'un véhicule.
 */
enum class MaintenanceSortOrder {
    DATE_DESC,
    DATE_ASC,
    COST_DESC,
    COST_ASC,
    MILEAGE_DESC,
    MILEAGE_ASC
}