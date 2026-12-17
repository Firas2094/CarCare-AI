package com.firas.carcareai.domain.utils

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Calcule le coût moyen des entretiens
 * avec un arrondi au centime le plus proche.
 *
 * @param totalCostCents Somme des dépenses en centimes.
 * @param expenseCount Nombre d'entretiens avec un coût renseigné.
 * @return Coût moyen en centimes ou null en l'absence de dépenses.
 */
internal fun calculateAverageCostCents(
    totalCostCents: Long,
    expenseCount: Int
): Long? {

    require(expenseCount >= 0) {
        "Le nombre de dépenses ne peut pas être négatif."
    }

    if (expenseCount == 0) {
        return null
    }

    return BigDecimal
        .valueOf(totalCostCents)
        .divide(
            BigDecimal.valueOf(expenseCount.toLong()),
            0,
            RoundingMode.HALF_UP
        )
        .longValueExact()
}