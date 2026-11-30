package com.firas.carcareai.utils

import com.firas.carcareai.core.model.MaintenanceSortOrder

/**
 * Retourne le libellé français associé
 * à chaque mode de tri de l'historique.
 */
fun MaintenanceSortOrder.toFrenchLabel(): String {
    return when (this) {
        MaintenanceSortOrder.DATE_DESC -> "Plus récent"
        MaintenanceSortOrder.DATE_ASC -> "Plus ancien"
        MaintenanceSortOrder.COST_DESC -> "Plus cher"
        MaintenanceSortOrder.COST_ASC -> "Moins cher"
        MaintenanceSortOrder.MILEAGE_DESC -> "Kilométrage décroissant"
        MaintenanceSortOrder.MILEAGE_ASC -> "Kilométrage croissant"
    }
}