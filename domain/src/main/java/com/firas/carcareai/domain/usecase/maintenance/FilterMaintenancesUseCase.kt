package com.firas.carcareai.domain.usecase.maintenance

import com.firas.carcareai.core.model.Maintenance
import com.firas.carcareai.core.model.MaintenanceFilter
import com.firas.carcareai.core.model.MaintenanceSortOrder

/**
 * Filtre et trie l'historique des entretiens
 * selon les critères sélectionnés par l'utilisateur.
 *
 * Ne modifie pas la liste originale des entretiens.
 * Ne dépend ni de Room ni des repositories.
 */
class FilterMaintenancesUseCase {

    operator fun invoke(
        maintenances: List<Maintenance>,
        filter: MaintenanceFilter = MaintenanceFilter(),
        sortOrder: MaintenanceSortOrder = MaintenanceSortOrder.DATE_DESC
    ): List<Maintenance> {

        val filteredMaintenances = maintenances.filter { maintenance ->
            matchesType(maintenance, filter) &&
                    matchesDate(maintenance, filter) &&
                    matchesCost(maintenance, filter) &&
                    matchesSearchQuery(maintenance, filter.searchQuery)
        }

        return sortMaintenances(
            maintenances = filteredMaintenances,
            sortOrder = sortOrder
        )
    }

    /**
     * Vérifie le type d'entretien sélectionné.
     */
    private fun matchesType(
        maintenance: Maintenance,
        filter: MaintenanceFilter
    ): Boolean {
        return filter.type == null || maintenance.type == filter.type
    }

    /**
     * Vérifie que la date appartient à la période sélectionnée.
     * Les deux bornes sont inclusives.
     */
    private fun matchesDate(
        maintenance: Maintenance,
        filter: MaintenanceFilter
    ): Boolean {
        val startDate = filter.startDate
        val endDate = filter.endDate

        return (startDate == null || maintenance.date >= startDate) &&
                (endDate == null || maintenance.date <= endDate)
    }

    /**
     * Vérifie que le coût appartient à la fourchette sélectionnée.
     *
     * Les entretiens sans coût renseigné sont exclus
     * lorsqu'un filtre de coût est actif.
     */
    private fun matchesCost(
        maintenance: Maintenance,
        filter: MaintenanceFilter
    ): Boolean {
        val minCost = filter.minCostCents
        val maxCost = filter.maxCostCents

        if (minCost == null && maxCost == null) {
            return true
        }

        val cost = maintenance.costCents ?: return false

        return (minCost == null || cost >= minCost) &&
                (maxCost == null || cost <= maxCost)
    }

    /**
     * Recherche le texte saisi dans le nom du garage
     * ou dans les notes de l'entretien.
     *
     * La recherche est insensible à la casse.
     */
    private fun matchesSearchQuery(
        maintenance: Maintenance,
        searchQuery: String
    ): Boolean {
        val query = searchQuery.trim()

        if (query.isEmpty()) {
            return true
        }

        return maintenance.garageName
            ?.contains(query, ignoreCase = true) == true ||
                maintenance.notes
                    ?.contains(query, ignoreCase = true) == true
    }

    /**
     * Trie les entretiens selon le mode sélectionné.
     *
     * Les coûts non renseignés sont toujours placés
     * à la fin lors d'un tri financier.
     */
    private fun sortMaintenances(
        maintenances: List<Maintenance>,
        sortOrder: MaintenanceSortOrder
    ): List<Maintenance> {
        return when (sortOrder) {

            MaintenanceSortOrder.DATE_DESC ->
                maintenances.sortedByDescending { it.date }

            MaintenanceSortOrder.DATE_ASC ->
                maintenances.sortedBy { it.date }

            MaintenanceSortOrder.COST_DESC ->
                maintenances.sortedWith(
                    compareBy<Maintenance> { it.costCents == null }
                        .thenByDescending { it.costCents }
                )

            MaintenanceSortOrder.COST_ASC ->
                maintenances.sortedWith(
                    compareBy<Maintenance> { it.costCents == null }
                        .thenBy { it.costCents }
                )

            MaintenanceSortOrder.MILEAGE_DESC ->
                maintenances.sortedByDescending { it.mileage }

            MaintenanceSortOrder.MILEAGE_ASC ->
                maintenances.sortedBy { it.mileage }
        }
    }
}