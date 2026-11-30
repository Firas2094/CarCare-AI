package com.firas.carcareai.core.model

/**
 * Représente les critères de filtrage
 * de l'historique des entretiens d'un véhicule.
 *
 * Une valeur null signifie que le critère
 * correspondant n'est pas appliqué.
 */
data class MaintenanceFilter(
    val type: MaintenanceType? = null,
    val startDate: Long? = null,
    val endDate: Long? = null,
    val minCostCents: Long? = null,
    val maxCostCents: Long? = null,
    val searchQuery: String = ""
)
