package com.firas.carcareai.utils

import com.firas.carcareai.core.model.MaintenanceFilter

/**
 * Retourne le nombre de catégories de filtres actifs.
 *
 * Une période ou une fourchette de coûts représente
 * un seul filtre, même si les deux bornes sont renseignées.
 *
 * L'ordre de tri n'est pas considéré comme un filtre.
 */
fun MaintenanceFilter.activeFilterCount(): Int {

    return listOf(
        type != null,
        startDate != null || endDate != null,
        minCostCents != null || maxCostCents != null,
        searchQuery.isNotBlank()
    ).count { it }
}