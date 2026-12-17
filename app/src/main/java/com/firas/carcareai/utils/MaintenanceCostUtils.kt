package com.firas.carcareai.utils

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

/**
 * Convertit un montant en euros saisi par l'utilisateur
 * vers un montant en centimes.
 *
 * Exemples :
 * "125,50" -> 12550L
 * "25.99"  -> 2599L
 * ""       -> null
 * "-10"    -> null
 * "12,345" -> null
 */
fun parseCostToCents(input: String): Long? {
    val normalized = input.trim().replace(",", ".")

    if (normalized.isEmpty()) return null

    val amount = normalized.toBigDecimalOrNull()
        ?.takeIf { it.signum() >= 0 }
        ?: return null

    return runCatching {
        amount.movePointRight(2).longValueExact()
    }.getOrNull()
}

/**
 * Formate un montant exprimé en centimes
 * dans un format monétaire français.
 *
 * @param costCents Montant facultatif exprimé en centimes.
 * @return Montant formaté ou indication d'absence de coût.
 */
fun formatCostFromCents(costCents: Long?): String {

    if (costCents == null) {
        return "Non renseigné"
    }

    val amount = BigDecimal.valueOf(costCents, 2)

    val formatter = NumberFormat
        .getCurrencyInstance(Locale.FRANCE)
        .apply {
            currency = Currency.getInstance("EUR")
        }

    return formatter.format(amount)
}
