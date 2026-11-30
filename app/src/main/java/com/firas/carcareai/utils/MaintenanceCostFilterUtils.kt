package com.firas.carcareai.utils

import java.math.BigDecimal

/**
 * Convertit un montant saisi en euros en centimes.
 *
 * Accepte le point et la virgule comme séparateurs décimaux.
 * Le montant doit être positif ou nul et ne doit pas
 * contenir plus de deux chiffres après le séparateur.
 *
 * Retourne null si le montant est vide, invalide
 * ou dépasse la capacité du type Long.
 */
fun eurosToCents(value: String): Long? {

    val normalizedValue = value.trim()
        .replace(',', '.')

    if (!normalizedValue.matches(
            Regex("\\d+(\\.\\d{1,2})?")
        )
    ) {
        return null
    }

    return try {
        BigDecimal(normalizedValue)
            .movePointRight(2)
            .longValueExact()
    } catch (_: ArithmeticException) {
        null
    } catch (_: NumberFormatException) {
        null
    }
}

/**
 * Convertit un montant exprimé en centimes
 * en texte représentant sa valeur en euros.
 *
 * Une valeur null retourne une chaîne vide.
 * Les zéros décimaux inutiles sont supprimés.
 */
fun centsToEurosInput(costCents: Long?): String {

    return costCents?.let {
        BigDecimal.valueOf(it, 2)
            .stripTrailingZeros()
            .toPlainString()
            .replace('.', ',')
    } ?: ""
}


/**
 * Valide la fourchette de coûts saisie avant
 * de transmettre les montants convertis en centimes.
 *
 * Les champs vides représentent une absence de limite.
 * Aucun événement n'est transmis si un montant
 * est invalide ou si la fourchette est incohérente.
 */
fun notifyCostRangeChanged(
    minCostInput: String,
    maxCostInput: String,
    onCostRangeChanged: (Long?, Long?) -> Unit
) {

    val minCost = eurosToCents(minCostInput)
    val maxCost = eurosToCents(maxCostInput)

    // Vérifie la validité du montant minimum.
    if (minCostInput.isNotBlank() && minCost == null) {
        return
    }

    // Vérifie la validité du montant maximum.
    if (maxCostInput.isNotBlank() && maxCost == null) {
        return
    }

    // Vérifie la cohérence des deux bornes.
    if (minCost != null &&
        maxCost != null &&
        minCost > maxCost
    ) {
        return
    }

    onCostRangeChanged(minCost, maxCost)
}